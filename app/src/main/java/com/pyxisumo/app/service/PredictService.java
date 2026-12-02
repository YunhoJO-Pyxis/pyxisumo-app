package com.pyxisumo.app.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pyxisumo.app.repository.jdbc.PredictRepository;
import com.pyxisumo.core.predict.BashoIds;
import com.pyxisumo.core.predict.History;
import com.pyxisumo.core.predict.LowerPredictor;
import com.pyxisumo.core.predict.LowerTable;
import com.pyxisumo.core.predict.MoveTable;
import com.pyxisumo.core.predict.PredictEngine;
import com.pyxisumo.core.predict.PredictParams;
import com.pyxisumo.core.predict.PredictPlan;
import com.pyxisumo.core.predict.Prediction;
import com.pyxisumo.core.predict.RikishiResult;
import com.pyxisumo.core.rank.Rank;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 예상 반즈케 만들기·채점·'지금 만들까' 판단.
 * <br>予想番付の作成・採点・「今作るか」の判断。
 *
 * <p>계산은 core 의 PredictEngine · LowerPredictor (파이썬판과 결과가 같다 — PredictParityTest),
 * 여기서는 DB 읽기·쓰기만 한다. 파이썬 원본: pyxisumo/run_predict.py, tools/predict_plan.py
 * <br>計算は core の PredictEngine・LowerPredictor（Python 版と結果が同じ）、ここでは DB の読み書きだけ。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PredictService {

    private final PredictRepository repo;
    private final ObjectMapper json = new ObjectMapper();

    /** 저장된 계수 → 없으면 기본값 / 保存された係数 → なければ既定値 */
    PredictParams params() {
        Optional<String> saved = repo.savedParams();
        if (saved.isEmpty()) return PredictParams.defaults();
        try {
            Map<String, Object> m = json.readValue(saved.get(), new TypeReference<>() {});
            log.info("저장된 계수를 사용합니다 / 保存された係数を使います (coef {})", m.get("coef_makuuchi"));
            return PredictParams.fromSaved(m);
        } catch (JsonProcessingException e) {
            log.warn("저장된 계수를 읽지 못해 기본값을 씁니다 / 保存された係数を読めないため既定値を使います: {}", e.getMessage());
            return PredictParams.defaults();
        }
    }

    /**
     * source 대회의 성적으로 target 반즈케를 예측해 prediction_run/entry 에 저장한다.
     * 대회 뒤 은퇴가 기록된 선수(은퇴 대회 ≤ target)는 넣지 않는다.
     * <br>source の成績で target の番付を予想し保存する。場所後に引退が記録された力士（引退場所 ≤ target）は入れない。
     *
     * @return 저장한 실행 번호 (입력이 없으면 비어 있다) / 保存した実行番号（入力がなければ空）
     */
    @Transactional
    public Optional<Long> predict(String source, String target) {
        PredictParams p = params();
        List<RikishiResult> results = repo.results(source, BashoIds.prev(source, 1), BashoIds.prev(source, 2), target);
        if (results.isEmpty()) {
            log.error("{} 의 반즈케가 DB 에 없습니다 / {} の番付が DB にありません", source, source);
            return Optional.empty();
        }
        // 지난 N년 표 — 자료가 모자라면 목안(v1.1)으로 / 過去N年の表 — 足りなければ目安（v1.1）で
        MoveTable table = null;
        String lo = BashoIds.yearsBefore(source, p.historyYears());
        if (p.historyYears() > 0) {
            table = History.buildFromRows(repo.history(lo, source, true), p.historyBlend());
            if (table != null) {
                log.info("지난 반즈케 학습 / 過去の番付の学習: {} ~ {} · 대회 쌍 {} · 움직임 {}건",
                    table.spanFrom(), table.spanTo(), table.nPairs(), table.nMoves());
                p = p.withModelVersion("v2.1-history" + p.historyYears() + "y");
            } else {
                log.warn("지난 반즈케로 배울 자료가 모자랍니다 — 목안(v1.1)으로 예측합니다 / 資料不足のため目安で予想します");
            }
        }
        List<Prediction> preds = new ArrayList<>(PredictEngine.predictBanzuke(results, p, table));
        if (preds.isEmpty()) {
            // 입력이 있는데 0명 — 조용히 넘기지 않는다 (예전에 전원이 은퇴로 잘못 판정된 적이 있다)
            // 入力があるのに0人 — 黙って流さない（以前全員が引退と誤判定されたことがある）
            long nRetired = results.stream().filter(RikishiResult::retired).count();
            throw new IllegalStateException("입력 " + results.size() + "명인데 예측이 0명입니다 (은퇴 판정 " + nRetired
                + "명) / 入力があるのに予想が0人です");
        }
        // 마쿠시타 ~ 조노구치 / 幕下〜序ノ口
        LowerTable lower = p.historyYears() > 0 ? LowerPredictor.buildFromRows(repo.history(lo, source, false)) : null;
        if (lower == null) {
            log.warn("하위 단 자료가 없어 세키토리만 예측합니다 / 下位の段の資料がないため関取だけ予想します");
        } else {
            Set<Long> up = new HashSet<>();
            for (Prediction x : preds) up.add(x.rikishiId());
            List<Prediction> low = LowerPredictor.predictLower(repo.allResults(source, target), up, lower, null);
            log.info("하위 단 학습 / 下位の段の学習: {} ~ {} · 대회 쌍 {} · 움직임 {}건 → 예측 {}명",
                lower.spanFrom(), lower.spanTo(), lower.nPairs(), lower.nMoves(), low.size());
            preds.addAll(low);
        }
        Map<String, Object> pj = p.toJson();
        if (table != null) pj.put("history", table.toJson());
        if (lower != null) pj.put("lower", lower.toJson());
        String pjs;
        try {
            pjs = json.writeValueAsString(pj);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        long id = repo.saveRun(target, source, p.modelVersion(), pjs, preds);
        log.info("prediction_run #{} 저장 / 保存 (source={}, target={}, {}명)", id, source, target, preds.size());
        return Optional.of(id);
    }

    /**
     * 실제 반즈케가 들어온 뒤 최신 예측을 채점한다 (관취만 — 예전 기록과 같은 잣대).
     * <br>実際の番付が入った後、最新の予想を採点する（関取のみ — 以前の記録と同じ物差し）。
     */
    @Transactional
    public boolean evaluate(String target) {
        Optional<Map.Entry<Long, List<Prediction>>> run = repo.latestSekitoriRun(target);
        if (run.isEmpty()) {
            log.error("target={} 의 예측이 없습니다 / の予想がありません", target);
            return false;
        }
        Map<Long, Rank> actual = repo.actualSekitori(target);
        if (actual.isEmpty()) {
            log.error("{} 의 실제 반즈케가 아직 없습니다 / の実際の番付がまだありません", target);
            return false;
        }
        PredictEngine.Accuracy a = PredictEngine.evaluate(run.get().getValue(), actual);
        repo.saveAccuracy(run.get().getKey(), a.nRikishi(), a.exactRate(), a.within1Rate(), a.maeRanks(), a.divisionCorrect());
        log.info("=== {} 적중률 / 的中率 (run #{}, n={}) — 완전 일치 {}% · ±1매 {}% · 평균오차 {}매 · 단 일치 {}%",
            target, run.get().getKey(), a.nRikishi(), pct(a.exactRate()), pct(a.within1Rate()), a.maeRanks(),
            pct(a.divisionCorrect()));
        return true;
    }

    private static String pct(double v) {
        return String.format("%.1f", v * 100);
    }

    /**
     * 센슈라쿠 저녁 — 마지막 판까지 끝나고 성적·우승자가 다 들어왔으면 지금 만든다.
     * <br>千秋楽の夜 — 最後の一番まで終わり、成績・優勝者が揃ったら今作る。
     */
    public PredictPlan.Decision planEvening(String basho) {
        int[] bouts = repo.lastDayBouts(basho);
        return PredictPlan.evening(repo.hasPredictionFrom(basho), bouts[0], bouts[1], repo.sekitoriBehind(basho),
            repo.hasYusho(basho), repo.lowerBehind(basho));
    }

    /**
     * 대회 뒤 — 저녁에 놓쳤을 때의 안전망. 하위 단이 덜 됐으면 기다리되 끝나고 이틀째에는 그래도 만든다.
     * 다음 반즈케가 벌써 나왔으면 예상할 것이 없다.
     * <br>場所後 — 夜に逃したときの安全網。下位の段が未完なら待つが、終了2日目にはそれでも作る。
     */
    public PredictPlan.Decision planAfter(String basho, LocalDate end, LocalDate today) {
        if (repo.hasBanzuke(BashoIds.next(basho))) return new PredictPlan.Decision("none", "다음 반즈케가 이미 나왔습니다");
        int since = (int) ChronoUnit.DAYS.between(end, today);
        return PredictPlan.morning(repo.hasPredictionFrom(basho), repo.lowerBehind(basho), since);
    }

    /** 최신 예측에 그 뒤 은퇴한 선수가 들어 있나 / 最新予想にその後引退した力士が入っているか */
    public int retiredInLatest(String target) {
        return repo.retiredInLatest(target);
    }

    public boolean needsEvaluation(String target) {
        return repo.needsEvaluation(target);
    }
}
