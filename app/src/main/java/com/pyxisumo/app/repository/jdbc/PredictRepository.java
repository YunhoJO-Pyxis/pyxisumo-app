package com.pyxisumo.app.repository.jdbc;

import com.pyxisumo.core.predict.EntryRow;
import com.pyxisumo.core.predict.Prediction;
import com.pyxisumo.core.predict.RikishiResult;
import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * 예상 반즈케의 DB 읽기·쓰기 — 파이썬판 run_predict.py · tools/predict_plan.py 의 조회문을 옮겼다.
 * <br>予想番付の DB 読み書き — Python 版 run_predict.py・tools/predict_plan.py の SQL を移した。
 *
 * <p>날짜는 늘 일본 날짜를 넘긴다 (DB 의 CURRENT_DATE 는 UTC 라 아침에는 하루 어긋난다).
 * <br>日付は常に日本の日付を渡す（DB の CURRENT_DATE は UTC なので朝は一日ずれる）。
 */
@Repository
@RequiredArgsConstructor
public class PredictRepository {

    private final JdbcTemplate jdbc;

    private static final String SANYAKU = "('Yokozuna','Ozeki','Sekiwake','Komusubi')";

    private static Integer intOrNull(ResultSet rs, int col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }

    private static Rank rank(String div, String kind, Integer num, String side) {
        return new Rank(Division.valueOf(div), RankKind.valueOf(kind), num == null || num == 0 ? 1 : num,
            "W".equals(side) ? Side.W : Side.E);
    }

    // ── 예측 입력 / 予想の入力 ──────────────────────────────────────────

    /**
     * 근거 대회(b0)의 마쿠우치·쥬료·마쿠시타 + 직전 두 대회(b1, b2) — 오제키 상태와 '3대회 33승' 판단용.
     * retiredBy: 이 대회 번호 이하에 은퇴가 기록된 선수는 뺀다 (예측 때는 다음 대회 번호 — 대회 뒤 은퇴도 빠진다).
     * <br>根拠の場所（b0）の幕内・十両・幕下 + 直前二場所 — 大関の状態と「3場所33勝」の判断用。
     * retiredBy: この場所番号以下に引退が記録された力士は外す。
     * <p>파이썬 원본: FETCH_RESULTS_SQL + build_results
     */
    public List<RikishiResult> results(String b0, String b1, String b2, String retiredBy) {
        return jdbc.query("""
            WITH cur AS (
              SELECT be.rikishi_id, be.division, be.rank_kind, be.rank_num, be.side, be.wins, be.losses, be.absences
              FROM banzuke_entry be
              WHERE be.basho_id = ? AND be.division IN ('Makuuchi','Juryo','Makushita')
            ),
            p1 AS (SELECT rikishi_id, rank_kind, wins, losses, absences FROM banzuke_entry WHERE basho_id = ?),
            p2 AS (SELECT rikishi_id, rank_kind, wins, losses, absences FROM banzuke_entry WHERE basho_id = ?),
            yusho AS (
              SELECT rikishi_id FROM basho_award
              WHERE basho_id = ? AND award = 'yusho' AND division = 'Makuuchi'
            )
            SELECT cur.rikishi_id,
                   CAST(cur.division AS text), CAST(cur.rank_kind AS text), cur.rank_num, CAST(cur.side AS text),
                   cur.wins, cur.losses, cur.absences,
                   CAST(p1.rank_kind AS text) AS p1_kind,
                   (p1.wins - p1.losses - p1.absences) AS p1_net,
                   (cur.wins + COALESCE(p1.wins,0) + COALESCE(p2.wins,0)) AS wins_3basho,
                   COALESCE(cur.rank_kind IN %1$s AND p1.rank_kind IN %1$s AND p2.rank_kind IN %1$s, false) AS sanyaku_3,
                   (yusho.rikishi_id IS NOT NULL) AS yusho,
                   (r.retired_basho IS NOT NULL AND r.retired_basho <= ?) AS retired
            FROM cur
            JOIN rikishi r ON r.id = cur.rikishi_id
            LEFT JOIN p1 ON p1.rikishi_id = cur.rikishi_id
            LEFT JOIN p2 ON p2.rikishi_id = cur.rikishi_id
            LEFT JOIN yusho ON yusho.rikishi_id = cur.rikishi_id
            ORDER BY cur.rikishi_id
            """.formatted(SANYAKU), (rs, i) -> {
            String kind = rs.getString(3);
            String p1Kind = rs.getString(9);
            Integer p1Net = intOrNull(rs, 10);
            // [확정] 番付編成要領 8조 상태 / [確定] 番付編成要領第8条の状態
            RikishiResult.OzekiState st = RikishiResult.OzekiState.NORMAL;
            if ("Ozeki".equals(kind) && "Ozeki".equals(p1Kind) && (p1Net == null ? 0 : p1Net) < 0) {
                st = RikishiResult.OzekiState.KADOBAN;           // 직전에도 마케코시 / 前場所も負け越し
            } else if ("Sekiwake".equals(kind) && "Ozeki".equals(p1Kind)) {
                st = RikishiResult.OzekiState.RETURNING;         // 직전에 내려온 전 오제키 / 前場所に陥落した元大関
            }
            return new RikishiResult(rs.getLong(1), rank(rs.getString(2), kind, intOrNull(rs, 4), rs.getString(5)),
                rs.getInt(6), rs.getInt(7), rs.getInt(8), st, intOrNull(rs, 11), rs.getBoolean(12), rs.getBoolean(13),
                rs.getBoolean(14));
        }, b0, b1, b2, b0, retiredBy);
    }

    /** 하위 단 예측의 입력 — 근거 대회 전원 (마쿠우치 ~ 조노구치) / 下位の段の入力 — 根拠の場所の全員 */
    public List<RikishiResult> allResults(String b0, String retiredBy) {
        return jdbc.query("""
            SELECT be.rikishi_id, CAST(be.division AS text), CAST(be.rank_kind AS text), be.rank_num,
                   CAST(be.side AS text), be.wins, be.losses, be.absences,
                   (r.retired_basho IS NOT NULL AND r.retired_basho <= ?) AS retired
            FROM banzuke_entry be
            JOIN rikishi r ON r.id = be.rikishi_id
            WHERE be.basho_id = ?
              AND be.division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            """, (rs, i) -> RikishiResult.simple(rs.getLong(1),
                rank(rs.getString(2), rs.getString(3), intOrNull(rs, 4), rs.getString(5)),
                rs.getInt(6), rs.getInt(7), rs.getInt(8), rs.getBoolean(9)), retiredBy, b0);
    }

    /**
     * 지난 N년 반즈케 행 (표 학습용). upperOnly 면 마쿠우치 ~ 산단메만 (history.py), 아니면 전 단 (predict_lower.py).
     * <br>過去N年の番付の行（表の学習用）。upperOnly なら幕内〜三段目のみ、そうでなければ全段。
     */
    public List<EntryRow> history(String lo, String hi, boolean upperOnly) {
        String filter = upperOnly ? "AND division IN ('Makuuchi','Juryo','Makushita','Sandanme')" : "";
        return jdbc.query("""
            SELECT CAST(basho_id AS text), rikishi_id, CAST(division AS text), CAST(rank_kind AS text), rank_num,
                   CAST(side AS text), COALESCE(wins,0), COALESCE(losses,0), COALESCE(absences,0)
            FROM banzuke_entry
            WHERE basho_id BETWEEN ? AND ? %s
            ORDER BY basho_id, rikishi_id
            """.formatted(filter), (rs, i) -> new EntryRow(rs.getString(1).strip(), rs.getLong(2), rs.getString(3),
                rs.getString(4), intOrNull(rs, 5), rs.getString(6), rs.getInt(7), rs.getInt(8), rs.getInt(9)), lo, hi);
    }

    /** tune 이 저장해 둔 계수 (JSON 글자 그대로, 없으면 빈 값) / tune が保存した係数（JSON 文字列のまま） */
    public Optional<String> savedParams() {
        List<String> got = jdbc.queryForList("SELECT CAST(value AS text) FROM app_setting WHERE key = 'predict_params'", String.class);
        return got.isEmpty() || got.get(0) == null ? Optional.empty() : Optional.of(got.get(0));
    }

    // ── 저장 / 保存 ─────────────────────────────────────────────────────

    /** 실행 하나 + 줄들을 저장하고 실행 번호를 돌려준다 / 実行一つ＋行を保存し、実行番号を返す */
    public long saveRun(String target, String source, String modelVersion, String paramsJson, List<Prediction> preds) {
        Long id = jdbc.queryForObject("""
            INSERT INTO prediction_run (target_basho_id, source_basho_id, model_version, params)
            VALUES (?, ?, ?, CAST(? AS jsonb)) RETURNING id
            """, Long.class, target, source, modelVersion, paramsJson);
        List<Object[]> rows = new ArrayList<>();
        for (Prediction p : preds) {
            rows.add(new Object[]{id, p.rikishiId(), p.rank().division().name(), p.rank().kind().name(), p.rank().num(),
                p.rank().side().name(), BigDecimal.valueOf(p.confidence()).setScale(2, RoundingMode.HALF_EVEN), p.basis()});
        }
        jdbc.batchUpdate("""
            INSERT INTO prediction_entry (run_id, rikishi_id, division, rank_kind, rank_num, side, confidence, basis)
            VALUES (?, ?, CAST(? AS division_t), CAST(? AS rank_kind_t), ?, CAST(? AS side_t), ?, ?)
            ON CONFLICT (run_id, rikishi_id) DO UPDATE SET
              division = EXCLUDED.division, rank_kind = EXCLUDED.rank_kind, rank_num = EXCLUDED.rank_num,
              side = EXCLUDED.side, confidence = EXCLUDED.confidence, basis = EXCLUDED.basis
            """, rows);
        return id;
    }

    /** 최신 실행의 관취 예측 — (실행 번호, 줄들) / 最新の実行の関取予想 — （実行番号, 行） */
    public Optional<Map.Entry<Long, List<Prediction>>> latestSekitoriRun(String target) {
        List<Object[]> rows = jdbc.query("""
            SELECT pr.id, pe.rikishi_id, CAST(pe.division AS text), CAST(pe.rank_kind AS text), pe.rank_num,
                   CAST(pe.side AS text), COALESCE(pe.confidence, 0), COALESCE(pe.basis, '')
            FROM prediction_run pr JOIN prediction_entry pe ON pe.run_id = pr.id
            WHERE pr.id = (SELECT MAX(id) FROM prediction_run WHERE target_basho_id = ?)
              AND pe.division IN ('Makuuchi','Juryo')
            """, (rs, i) -> new Object[]{rs.getLong(1), new Prediction(rs.getLong(2),
                rank(rs.getString(3), rs.getString(4), intOrNull(rs, 5), rs.getString(6)),
                rs.getDouble(7), rs.getString(8), null, null, null)}, target);
        if (rows.isEmpty()) return Optional.empty();
        List<Prediction> preds = new ArrayList<>();
        for (Object[] r : rows) preds.add((Prediction) r[1]);
        return Optional.of(Map.entry((Long) rows.get(0)[0], preds));
    }

    /** 실제 반즈케 (마쿠우치·쥬료) / 実際の番付（幕内・十両） */
    public Map<Long, Rank> actualSekitori(String basho) {
        Map<Long, Rank> out = new HashMap<>();
        jdbc.query("""
            SELECT rikishi_id, CAST(division AS text), CAST(rank_kind AS text), rank_num, CAST(side AS text)
            FROM banzuke_entry WHERE basho_id = ? AND division IN ('Makuuchi','Juryo')
            """, rs -> {
            out.put(rs.getLong(1), rank(rs.getString(2), rs.getString(3), intOrNull(rs, 4), rs.getString(5)));
        }, basho);
        return out;
    }

    public void saveAccuracy(long runId, int n, double exact, double within1, double mae, double divOk) {
        jdbc.update("""
            INSERT INTO prediction_accuracy (run_id, n_rikishi, exact_rate, within1_rate, mae_ranks, division_correct)
            VALUES (?, ?, ?, ?, ?, ?)
            ON CONFLICT (run_id) DO UPDATE SET
              evaluated_at = now(), n_rikishi = EXCLUDED.n_rikishi, exact_rate = EXCLUDED.exact_rate,
              within1_rate = EXCLUDED.within1_rate, mae_ranks = EXCLUDED.mae_ranks,
              division_correct = EXCLUDED.division_correct
            """, runId, n, exact, within1, mae, divOk);
    }

    // ── 시점 판단 / タイミングの判断 (tools/predict_plan.py) ──────────────────

    /** 대회 날짜 (없으면 빈 값) / 場所の日付 */
    public record BashoDates(String id, LocalDate releasedOn, LocalDate start, LocalDate end) {}

    public Optional<BashoDates> dates(String basho) {
        List<BashoDates> got = jdbc.query("""
            SELECT CAST(id AS text), banzuke_released_on, start_date, end_date FROM basho WHERE id = ?
            """, (rs, i) -> new BashoDates(rs.getString(1).strip(), date(rs.getDate(2)), date(rs.getDate(3)),
                date(rs.getDate(4))), basho);
        return got.stream().findFirst();
    }

    private static LocalDate date(Date d) {
        return d == null ? null : d.toLocalDate();
    }

    /** 반즈케(관취)가 들어 있는 가장 최근 대회 / 番付（関取）が入っている最新の場所 */
    public Optional<String> latestWithBanzuke() {
        List<String> got = jdbc.queryForList("""
            SELECT CAST(max(basho_id) AS text) FROM banzuke_entry WHERE division IN ('Makuuchi','Juryo')
            """, String.class);
        return got.isEmpty() || got.get(0) == null ? Optional.empty() : Optional.of(got.get(0).strip());
    }

    public int count(String sql, Object... args) {
        Integer n = jdbc.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    /** 이 대회를 근거로 한 예측이 있나 / この場所を根拠にした予想があるか */
    public boolean hasPredictionFrom(String source) {
        return count("SELECT count(*) FROM prediction_run WHERE source_basho_id = ?", source) > 0;
    }

    /** 마지막 날 관취 대전 수와 승자가 난 수 / 最終日の関取の取組数と勝負がついた数 */
    public int[] lastDayBouts(String basho) {
        List<int[]> got = jdbc.query("""
            SELECT count(t.*), count(t.winner_id)
            FROM basho b
            LEFT JOIN torikumi t ON t.basho_id = b.id AND t.day = b.end_date - b.start_date + 1
                                AND t.division IN ('Makuuchi','Juryo')
            WHERE b.id = ? AND b.start_date IS NOT NULL AND b.end_date IS NOT NULL
            GROUP BY b.start_date, b.end_date
            """, (rs, i) -> new int[]{rs.getInt(1), rs.getInt(2)}, basho);
        return got.isEmpty() ? new int[]{0, 0} : got.get(0);
    }

    /** 마지막 날 씨름한 관취 중 성적이 덜 들어온 사람 / 最終日に取った関取のうち成績が未反映の人 */
    public int sekitoriBehind(String basho) {
        return count("""
            WITH last AS (SELECT id, end_date - start_date + 1 AS d FROM basho WHERE id = ?),
            fought AS (
              SELECT t.east_id AS rid FROM torikumi t, last
               WHERE t.basho_id = last.id AND t.day = last.d AND t.division IN ('Makuuchi','Juryo')
              UNION
              SELECT t.west_id FROM torikumi t, last
               WHERE t.basho_id = last.id AND t.day = last.d AND t.division IN ('Makuuchi','Juryo')
            )
            SELECT count(*) FROM fought f
            JOIN banzuke_entry be ON be.rikishi_id = f.rid AND be.basho_id = ?, last
            WHERE be.wins + be.losses + be.absences < last.d AND be.division IN ('Makuuchi','Juryo')
            """, basho, basho);
    }

    public boolean hasYusho(String basho) {
        return count("""
            SELECT count(*) FROM basho_award WHERE basho_id = ? AND award = 'yusho' AND division = 'Makuuchi'
            """, basho) > 0;
    }

    /** 마쿠시타 ~ 조노구치 중 성적이 7판이 안 된 사람 (이 대회 은퇴자는 빼고) / 7番に満たない下位の力士 */
    public int lowerBehind(String basho) {
        return count("""
            SELECT count(*) FROM banzuke_entry be JOIN rikishi r ON r.id = be.rikishi_id
            WHERE be.basho_id = ? AND be.division IN ('Makushita','Sandanme','Jonidan','Jonokuchi')
              AND be.wins + be.losses + be.absences < 7
              AND r.retired_basho IS DISTINCT FROM ?
            """, basho, basho);
    }

    public boolean hasBanzuke(String basho) {
        return count("SELECT count(*) FROM banzuke_entry WHERE basho_id = ? AND division IN ('Makuuchi','Juryo')", basho) > 0;
    }

    /** 최신 예측에서 관취로 올린 선수 중, 그 뒤 은퇴가 기록된 사람 수 / 最新予想の関取のうち、その後引退が記録された人数 */
    public int retiredInLatest(String target) {
        return count("""
            SELECT count(*) FROM prediction_entry pe JOIN rikishi r ON r.id = pe.rikishi_id
            WHERE pe.run_id = (SELECT MAX(id) FROM prediction_run WHERE target_basho_id = ?)
              AND r.retired_basho IS NOT NULL AND r.retired_basho <= ?
            """, target, target);
    }

    /** 채점이 아직 안 된 최신 예측 (실제 반즈케는 들어와 있는 것) / 未採点の最新予想（実際の番付はあるもの） */
    public boolean needsEvaluation(String target) {
        return count("""
            SELECT count(*) FROM prediction_run pr
            WHERE pr.id = (SELECT MAX(id) FROM prediction_run WHERE target_basho_id = ?)
              AND NOT EXISTS (SELECT 1 FROM prediction_accuracy a WHERE a.run_id = pr.id)
            """, target) > 0 && hasBanzuke(target);
    }

    /** 반즈케 발표일을 처음 확인한 날로 적는다 (이미 있으면 그대로) / 番付発表日を初めて確認した日で記録する */
    public void markReleased(String basho, LocalDate today) {
        jdbc.update("""
            INSERT INTO basho (id, banzuke_released_on) VALUES (?, ?)
            ON CONFLICT (id) DO UPDATE SET
              banzuke_released_on = COALESCE(basho.banzuke_released_on, EXCLUDED.banzuke_released_on),
              updated_at = now()
            """, basho, Date.valueOf(today));
    }
}
