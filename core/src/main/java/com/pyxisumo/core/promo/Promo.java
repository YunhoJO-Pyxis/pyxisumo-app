package com.pyxisumo.core.promo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 마쿠시타 상위가 다음 대회에서 몇 승을 하면 쥬료에 오르는가 — 지난 10년 실제 비율.
 * <br>幕下上位が次の場所で何勝すれば十両に上がるか — 過去10年の実際の割合。
 * 파이썬 원본: pyxisumo/promo.py
 *
 * <p>읽기용 자바판이다. 사이트는 파이썬 코드로 돈다. {@code ParityWithPythonTest} 가 파이썬이 낸 정답
 * (testdata/promo_expected.tsv)과 같은지 확인한다.
 *
 * <ul>
 *   <li>같은 매수 · 같은 승수(휴장 없이 7번)로 끝난 사람이 다음 대회에 실제로 쥬료(또는
 *       마쿠우치)에 있었던 비율을 센다. 은퇴 등으로 다음 대회에 없는 사람은 세지 않는다.
 *       (이 '세기' 는 DB 조회문이 한다: site/queries.py 의 PROMO_RATES)</li>
 *   <li>50% 이상이면 '유력', 90% 이상이면 '확실'.</li>
 *   <li>칸마다 표본이 적으므로 '더 좋은 자리에서 더 많이 이겼으면 비율이 낮을 수 없다' 를 지킨다.
 *       표본이 3명 미만인 칸은 비율을 직접 쓰지 않는다.</li>
 * </ul>
 *
 * <p>파이썬 → 자바 대응
 * <pre>
 *   tuple[int, int]          →  key(num, wins)  (정수 하나로 묶은 키)
 *   dict[tuple, float]       →  Map&lt;Integer, Double&gt;
 *   PromoTable.condition()   →  condition(num) → List&lt;Cond&gt;
 *   from_rows(rows)          →  fromRows(rows)   rows = {매수, 승수, 오른 수, 전체 수}
 * </pre>
 */
public final class Promo {

    /** 마쿠시타 15매목까지만 — 그 아래는 7전 전승이어도 한 번에 오르지 못한다 */
    public static final int TOP = 15;
    public static final int[] WINS = {4, 5, 6, 7};
    public static final double LIKELY = 0.5;
    public static final double SURE = 0.9;
    public static final int MIN_N = 3;

    /** 조건 하나: '5승이면 유력 81%' = Cond(5, 0.81, "likely") */
    public record Cond(int wins, double rate, String level) {}

    /** (매수, 승수) → {오른 수, 전체 수} */
    final Map<Integer, int[]> cells = new HashMap<>();
    /** (매수, 승수) → 다듬은 비율 */
    final Map<Integer, Double> rate = new HashMap<>();

    private static int key(int num, int wins) {
        return num * 100 + wins;
    }

    private int[] cell(int num, int wins) {
        return cells.getOrDefault(key(num, wins), new int[] {0, 0});
    }

    public Double rate(int num, int wins) {
        return rate.get(key(num, wins));
    }

    /**
     * 그 매수의 조건 — 최대 두 개 ('유력', '확실').
     * '유력' 과 '확실' 이 같은 승수면 '확실' 하나만. 자료가 없으면 빈 목록.
     */
    public List<Cond> condition(Integer num) {
        List<Cond> out = new ArrayList<>();
        if (num == null || num <= 0 || num > TOP) return out;
        Cond likely = null, sure = null;
        for (int w : WINS) {
            Double r = rate(num, w);
            if (r == null) continue;
            if (likely == null && r >= LIKELY) likely = new Cond(w, r, "likely");
            if (sure == null && r >= SURE) sure = new Cond(w, r, "sure");
        }
        if (sure != null && likely != null && likely.wins() < sure.wins()) {
            out.add(likely);
            out.add(sure);
        } else if (sure != null) {
            out.add(sure);
        } else if (likely != null) {
            out.add(likely);
        }
        return out;
    }

    /** rows = {매수, 승수, 오른 수, 전체 수} 의 목록 → 표 */
    public static Promo fromRows(List<int[]> rows) {
        Promo tab = new Promo();
        for (int[] r : rows) {
            tab.cells.put(key(r[0], r[1]), new int[] {r[2], r[3]});
        }

        // 1) 칸 그대로의 비율 (표본 3명 이상만)
        Map<Integer, Double> raw = new HashMap<>();
        for (Map.Entry<Integer, int[]> e : tab.cells.entrySet()) {
            int up = e.getValue()[0], n = e.getValue()[1];
            if (n >= MIN_N) raw.put(e.getKey(), (double) up / n);
        }

        // 2) 같은 승수에서 '이 매수와 그 아래 전부' 를 합친 비율
        //    — 7전 전승처럼 매수마다 한두 명뿐인 칸을 위해서다.
        Map<Integer, Double> pooled = new HashMap<>();
        for (int w : WINS) {
            int upSum = 0, nSum = 0;
            for (int num = TOP; num >= 1; num--) {
                int[] c = tab.cell(num, w);
                upSum += c[0];
                nSum += c[1];
                if (nSum >= MIN_N) pooled.put(key(num, w), (double) upSum / nSum);
            }
        }

        // 3) 7전 전승은 '마쿠시타 15매목 안에서 전승하면 쥬료로 올린다' 는 내규(内規)가 있다.
        //    14·15매목 전승은 10년에 두세 명뿐이라, 1~15매목 전체를 합친 비율을 모든 매수에 쓴다.
        int up7 = 0, n7 = 0;
        for (int k = 1; k <= TOP; k++) {
            up7 += tab.cell(k, 7)[0];
            n7 += tab.cell(k, 7)[1];
        }
        if (n7 >= MIN_N) {
            for (int num = 1; num <= TOP; num++) {
                double prev = pooled.getOrDefault(key(num, 7), 0.0);
                pooled.put(key(num, 7), Math.max(prev, (double) up7 / n7));
            }
        }

        // 4) 어떤 칸의 비율 = 그보다 '나쁜 자리(매수가 크다)·적은 승수' 칸들 중 가장 높은 값.
        //    더 좋은 자리에서 더 많이 이겼는데 비율이 더 낮게 나오는 일이 없게.
        for (int num = 1; num <= TOP; num++) {
            for (int w : WINS) {
                Double best = null;
                for (Map<Integer, Double> src : List.of(raw, pooled)) {
                    for (int n2 = num; n2 <= TOP; n2++) {
                        for (int w2 : WINS) {
                            if (w2 > w) continue;
                            Double v = src.get(key(n2, w2));
                            if (v != null && (best == null || v > best)) best = v;
                        }
                    }
                }
                if (best != null) tab.rate.put(key(num, w), best);
            }
        }
        return tab;
    }

    /**
     * DB 에서 (매수, 승수, 오른 수, 전체 수) 를 세는 조회문. 파이썬: site/queries.py 의 PROMO_RATES.
     * 연이은 두 대회가 <b>둘 다 마쿠시타 명단을 갖고 있을 때만</b> 센다 — 다음 대회에 마쿠시타가
     * 없으면 못 오른 사람만 빠져 비율이 부풀기 때문이다. min_ms = '명단이 있다' 로 칠 인원 (60).
     * 파이썬의 %(lo)s 자리표시자를 JDBC 의 ? 로 바꿨다 (순서: lo, hi, min_ms).
     */
    public static final String PROMO_RATES_SQL = """
        WITH ms AS (
          SELECT basho_id FROM banzuke_entry
          WHERE basho_id BETWEEN ? AND ? AND division = 'Makushita'
          GROUP BY basho_id HAVING count(*) >= ?
        ),
        seq AS (
          SELECT basho_id, lead(basho_id) OVER (ORDER BY basho_id) AS nxt FROM ms
        )
        SELECT a.rank_num, a.wins,
               count(*) FILTER (WHERE n.division IN ('Makuuchi','Juryo')) AS up,
               count(*) AS n
        FROM seq
        JOIN banzuke_entry a ON a.basho_id = seq.basho_id
        JOIN banzuke_entry n ON n.basho_id = seq.nxt AND n.rikishi_id = a.rikishi_id
        WHERE seq.nxt IS NOT NULL
          -- 연이은 대회만 (2020년 5월처럼 취소된 대회 하나는 건너뛴다 → 4개월까지)
          AND (left(seq.nxt, 4)::int - left(seq.basho_id, 4)::int) * 12
              + right(seq.nxt, 2)::int - right(seq.basho_id, 2)::int <= 4
          AND a.division = 'Makushita' AND a.rank_num <= 15
          AND a.absences = 0 AND a.wins >= 4
        GROUP BY a.rank_num, a.wins
        ORDER BY a.rank_num, a.wins
        """;

    /**
     * 자바로 DB 에서 읽는다면 이렇게 (PostgreSQL JDBC 드라이버가 따로 필요하다 — 이 예제는 표준
     * java.sql 만 써서 드라이버 없이도 컴파일된다). source = 근거 대회 '202609', 지난 10년.
     */
    public static Promo fromDb(java.sql.Connection conn, String source) throws java.sql.SQLException {
        String lo = (Integer.parseInt(source.substring(0, 4)) - 10) + source.substring(4);
        List<int[]> rows = new ArrayList<>();
        try (java.sql.PreparedStatement ps = conn.prepareStatement(PROMO_RATES_SQL)) {
            ps.setString(1, lo);
            ps.setString(2, source);
            ps.setInt(3, 60);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new int[] {rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getInt(4)});
                }
            }
        }
        return fromRows(rows);
    }

    /** 화면 문구 — '5승이면 유력 81% · 6승이면 확실 100%'. 파이썬: site/build.py 의 promo_text */
    public static String text(List<Cond> cond) {
        List<String> parts = new ArrayList<>();
        for (Cond c : cond) {
            // 파이썬의 '{:.0%}' 와 같게: 먼저 실수로 ×100 을 하고, 그 값을 반올림한다
            // (정확히 .5 이면 짝수 쪽 — HALF_EVEN. 0.685 → 68%, 0.995 → 100%)
            String pct = new BigDecimal(c.rate() * 100)
                .setScale(0, RoundingMode.HALF_EVEN).toPlainString() + "%";
            String lv = c.level().equals("sure") ? "확실" : "유력";
            parts.add((c.wins() >= 7 ? "전승" : c.wins() + "승") + "이면 " + lv + " " + pct);
        }
        return String.join(" · ", parts);
    }
}
