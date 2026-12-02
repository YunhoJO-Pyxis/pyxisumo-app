package com.pyxisumo.core.predict;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 자리 무리 × 勝ち越し点 → 예상 움직임(칸). 지난 10년 반즈케에서 배운 표 (History.learn 이 만든다).
 * <br>地位グループ × 勝ち越し点 → 予想の動き（マス）。過去10年の番付から学んだ表。
 *
 * <p>파이썬 원본: pyxisumo/history.py 의 MoveTable
 */
public final class MoveTable {

    /** 무리 → (점수 → 칸) / グループ → （点 → マス） */
    final Map<String, TreeMap<Integer, Double>> table = new HashMap<>();
    /** 무리마다 표본 수 / グループごとの標本数 */
    final Map<String, Integer> counts = new HashMap<>();
    /** 승강 비율: 'Makushita|매수|승' 또는 'Juryo|매수|승|패+휴' → [위 단, 전체] / 昇降の割合 */
    final Map<String, int[]> rates = new HashMap<>();
    /** 산야쿠 승진 비율: '지위|매수|승' → [세키와케 이상, 코무스비 이상, 전체] / 三役昇進の割合 */
    final Map<String, int[]> sanyaku = new LinkedHashMap<>();

    int nMoves;
    int nPairs;
    String spanFrom = "", spanTo = "";
    /** 표와 목안을 섞는 비율 (엔진이 읽는다) / 表と目安を混ぜる割合 */
    double blend = 1.0;
    /** 단 가르기는 목안 점수로 / 段の振り分けは目安の点で */
    boolean splitLinear = false;

    public int nMoves() { return nMoves; }
    public int nPairs() { return nPairs; }
    public String spanFrom() { return spanFrom; }
    public String spanTo() { return spanTo; }

    /**
     * 이 자리·이 승수에서 target(Sekiwake | Komusubi) 이상으로 오른 비율.
     * (매수 ≥ num, 승 ≤ wins) 인 칸 중 가장 높은 비율 — '더 아래에서 더 적게 이기고도 오른 예' 까지 본다.
     * 표가 없으면 null.
     * <br>この地位・勝ち数で target 以上に上がった割合。（枚数 ≥ num, 勝 ≤ wins）のマスの最大値。表がなければ null。
     */
    Double sanyakuRate(String kind, int num, int wins, String target) {
        if (sanyaku.isEmpty()) return null;
        int col = "Sekiwake".equals(target) ? 0 : 1;
        double best = 0.0;
        for (Map.Entry<String, int[]> e : sanyaku.entrySet()) {
            String[] k = e.getKey().split("\\|");
            int[] cell = e.getValue();
            if (!k[0].equals(kind) || Integer.parseInt(k[2]) > wins || cell[2] == 0) continue;
            if ("Maegashira".equals(kind) && Integer.parseInt(k[1]) < num) continue;
            best = Math.max(best, (double) cell[col] / cell[2]);
        }
        return best;
    }

    /** 승강 비율 [위 단에 있었던 수, 전체] (없으면 null) / 昇降の割合（なければ null） */
    int[] rate(String key) {
        return rates.get(key);
    }

    /**
     * 표의 예상 움직임 (칸). 표 바깥은 가장자리에서 1점당 2칸(1매)씩, 사이는 직선으로 잇는다.
     * <br>表の予想の動き。表の外は端から1点あたり2マス（1枚）ずつ、間は直線で補う。
     */
    Double delta(String group, int net) {
        TreeMap<Integer, Double> row = table.get(group);
        if (row == null || row.isEmpty()) return null;
        Double hit = row.get(net);
        if (hit != null) return hit;
        int first = row.firstKey(), last = row.lastKey();
        if (net < first) return row.get(first) - 2.0 * (first - net);
        if (net > last) return row.get(last) + 2.0 * (net - last);
        int lo = row.lowerKey(net), hi = row.higherKey(net);
        double t = (double) (net - lo) / (hi - lo);
        return row.get(lo) + t * (row.get(hi) - row.get(lo));
    }

    /** prediction_run.params 의 "history" / prediction_run.params の "history" */
    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("n_moves", nMoves);
        m.put("n_pairs", nPairs);
        m.put("span", List.of(spanFrom, spanTo));
        m.put("blend", blend);
        Map<String, Integer> groups = new TreeMap<>();
        table.forEach((g, v) -> groups.put(g, v.size()));
        m.put("groups", groups);
        return m;
    }

    /** 검증용 — 무리 하나의 표 / 検証用 — グループ一つの表 */
    public Map<Integer, Double> row(String group) {
        return table.get(group);
    }

    /** 검증용 — 표가 있는 무리들 / 検証用 — 表があるグループ */
    public java.util.Set<String> groups() {
        return table.keySet();
    }
}
