package com.pyxisumo.app.service;

import com.pyxisumo.app.batch.DayRange;
import com.pyxisumo.app.repository.jdbc.PredictRepository;
import com.pyxisumo.app.service.ingest.IngestService;
import com.pyxisumo.core.predict.BashoCalendar;
import com.pyxisumo.core.predict.BashoIds;
import com.pyxisumo.core.predict.PredictPlan;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 10분마다 부르는 자동 갱신 한 바퀴 — 오늘이 대회 달력의 어디인지 보고 할 일을 고른다.
 * <br>10分ごとに呼ぶ自動更新の一巡 — 今日が場所の暦のどこかを見て、やることを選ぶ。
 *
 * <pre>
 *  ① 반즈케 발표 기다림  다음 대회 발표일(1월은 20일 전, 그 밖은 13일 전)부터
 *                        05:30~10:00 은 10분마다, 그 밖은 1시간마다 Sumo-API 에 물어본다.
 *                        나오면 전 단 반즈케를 받고 → 예상 반즈케를 채점(적중률) → 공개.
 *     番付発表待ち       次の場所の発表日（1月は20日前、それ以外は13日前）から、
 *                        05:30〜10:00 は10分ごと、それ以外は1時間ごとに問い合わせる。出たら全段を取得 → 採点 → 公開。
 *  ② 대회 중            초일 전날 ~ 센슈라쿠: 대진·성적 (기존 장중 갱신). 센슈라쿠에는 마지막 판까지 끝나고
 *                        성적·우승자가 다 들어오는 즉시 예상 반즈케를 만든다.
 *     場所中             初日前日〜千秋楽: 取組・成績。千秋楽は最後の一番まで終わり成績・優勝者が揃い次第、予想番付を作る。
 *  ③ 대회 뒤 3일         성적(하위 단)·우승·선수 목록(은퇴)을 다시 받는다. 예상이 아직 없으면 10분마다 확인해
 *                        되는 대로 만들고, 있으면 1시간마다. 예상에 넣은 선수가 은퇴하면 그 선수를 빼고 다시 만든다.
 *     場所後3日          成績・優勝・力士一覧（引退）を取り直す。予想がまだなら10分ごとに確認して作り、あれば1時間ごと。
 *                        予想に入れた力士が引退したら、その力士を外して作り直す。
 *  그 밖               아무것도 하지 않는다 (매일 05:40 의 daily 만 돈다).
 *     それ以外           何もしない（毎日 05:40 の daily だけ動く）。
 * </pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AutoCycleService {

    /** 대회 뒤 며칠까지 다시 받나 / 場所後何日まで取り直すか */
    public static final int AFTER_DAYS = 3;

    private final IngestService ingest;
    private final PredictService predict;
    private final PredictRepository repo;
    private final NameService names;

    /** 한 바퀴의 결과 / 一巡の結果 */
    public record Result(boolean changed, String what) {}

    public Result run(LocalDateTime nowJst) {
        LocalDate today = nowJst.toLocalDate();
        String cur = repo.latestWithBanzuke().orElse(null);
        if (cur == null) return new Result(false, "반즈케가 하나도 없습니다 / 番付が一つもありません");
        String next = BashoIds.next(cur);
        boolean changed = false;

        // 채점이 밀려 있으면 먼저 (DB 만 쓴다) / 採点が残っていれば先に（DB だけ）
        if (predict.needsEvaluation(cur) && predict.evaluate(cur)) changed = true;

        PredictRepository.BashoDates d = repo.dates(cur).orElse(new PredictRepository.BashoDates(cur, null, null, null));
        LocalDate start = d.start() != null ? d.start() : BashoCalendar.estimateStart(cur);
        LocalDate end = d.end() != null ? d.end() : start.plusDays(14);

        // ② 대회 중 / 場所中
        if (!today.isBefore(start.minusDays(1)) && !today.isAfter(end)) {
            int day = (int) Math.max(1, Math.min(15, ChronoUnit.DAYS.between(start, today) + 1));
            log.info("[대회 중 / 場所中] {} {}일째 / 日目", cur, day);
            ingest.live(cur, DayRange.todayAndTomorrow(day));
            if (today.equals(end)) {
                PredictPlan.Decision dec = predict.planEvening(cur);
                log.info("예상 반즈케 (센슈라쿠 저녁) / 予想番付（千秋楽の夜）: {} — {}", dec.action(), dec.why());
                if (dec.action().equals("predict")) predict.predict(cur, next);
            }
            return new Result(true, "대회 중 갱신 / 場所中の更新");
        }

        // ③ 대회 뒤 3일 / 場所後3日
        long since = ChronoUnit.DAYS.between(end, today);
        if (since > 0 && since <= AFTER_DAYS) {
            boolean noPred = !repo.hasPredictionFrom(cur);
            if (!noPred && nowJst.getMinute() >= 10) {
                return new Result(changed, "대회 뒤 — 이번 시각은 건너뜁니다 (1시간마다) / 場所後 — この時刻はスキップ（1時間ごと）");
            }
            log.info("[대회 뒤 / 場所後] {} — {}일째 / 日目", cur, since);
            ingest.basho(cur);                                // 성적·우승 / 成績・優勝
            ingest.rikishis();                                // 은퇴 / 引退
            if (noPred) {
                PredictPlan.Decision dec = predict.planAfter(cur, end, today);
                log.info("예상 반즈케 / 予想番付: {} — {}", dec.action(), dec.why());
                if (dec.action().equals("predict")) predict.predict(cur, next);
            } else {
                int gone = predict.retiredInLatest(next);
                if (gone > 0) {
                    log.info("예상에 넣은 선수 중 은퇴 {}명 — 빼고 다시 만듭니다 / 予想に入れた力士のうち引退 {}人 — 外して作り直します", gone, gone);
                    predict.predict(cur, next);
                }
            }
            return new Result(true, "대회 뒤 갱신 / 場所後の更新");
        }

        if (since > AFTER_DAYS) {
            // 안전망: 대회가 끝났는데 예상이 없다 (그동안 PC 가 꺼져 있었다 등) / 安全網: 終わったのに予想がない
            if (!repo.hasPredictionFrom(cur) && !repo.hasBanzuke(next)) {
                log.info("예상 반즈케가 없어 지금 만듭니다 / 予想番付がないため今作ります ({} → {})", cur, next);
                predict.predict(cur, next);
                changed = true;
            }
            // ① 반즈케 발표 기다림 / 番付発表待ち
            PredictRepository.BashoDates nd = repo.dates(next).orElse(new PredictRepository.BashoDates(next, null, null, null));
            LocalDate from = nd.releasedOn() != null ? nd.releasedOn() : BashoCalendar.watchFrom(next, nd.start());
            if (today.isBefore(from)) {
                return new Result(changed, next + " 반즈케 발표(" + from + ") 전 / 番付発表前");
            }
            LocalTime t = nowJst.toLocalTime();
            boolean busy = !t.isBefore(LocalTime.of(5, 30)) && t.isBefore(LocalTime.of(10, 0));
            if (!busy && nowJst.getMinute() >= 10) {
                return new Result(changed, next + " 반즈케 기다림 — 이번 시각은 건너뜁니다 / 番付待ち — この時刻はスキップ");
            }
            boolean out;
            try {
                out = ingest.banzukeReleased(next);
            } catch (RuntimeException e) {
                log.warn("{} 반즈케 확인 실패 — 다음에 다시 / 番付の確認に失敗 — 次回に再試行: {}", next, e.toString());
                return new Result(changed, "반즈케 확인 실패 / 番付の確認に失敗");
            }
            if (!out) return new Result(changed, next + " 반즈케가 아직 없습니다 / 番付はまだありません");
            log.info("[반즈케 발표 / 番付発表] {} — 전 단을 받습니다 / 全段を取得します", next);
            ingest.basho(next);
            repo.markReleased(next, today);
            names.fill();                                     // 새로 들어온 이름 / 新しく入った名前
            if (predict.needsEvaluation(next)) predict.evaluate(next);
            return new Result(true, next + " 반즈케 발표 반영 / 番付発表を反映");
        }

        // 대회 전 (반즈케는 이미 있다) — daily 가 매일 다시 받는다 / 場所前（番付は既にある）— daily が毎日取り直す
        return new Result(changed, cur + " 대회 전 / 場所前");
    }
}
