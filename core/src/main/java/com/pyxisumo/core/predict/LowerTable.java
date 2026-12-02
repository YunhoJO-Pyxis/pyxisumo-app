package com.pyxisumo.core.predict;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 하위 단(마쿠시타 ~ 조노쿠치) 표 — 자리 띠 × 성적 → 움직임(칸)과 확신도.
 * <br>下位の段（幕下〜序ノ口）の表 — 地位の帯 × 成績 → 動き（マス）と確信度。
 *
 * <p>파이썬 원본: pyxisumo/predict_lower.py 의 LowerTable
 */
public final class LowerTable {

    /** 띠 → (성적 → 칸) / 帯 → （成績 → マス） */
    final Map<String, TreeMap<Integer, Double>> table = new HashMap<>();
    /** 띠 → (성적 → 가운데값에서 ±1매 안이었던 비율) / 帯 → （成績 → 中央値から±1枚以内の割合） */
    final Map<String, TreeMap<Integer, Double>> spread = new HashMap<>();
    /** 확신도 보정: 단 → [(날 확신도 하한, 실제 ±1매 적중률) …] / 確信度の補正: 段 → [(生の確信度の下限, 実際の的中率) …] */
    final Map<String, List<double[]>> calib = new HashMap<>();
    int nMoves;
    int nPairs;
    String spanFrom = "", spanTo = "";

    public int nMoves() { return nMoves; }
    public int nPairs() { return nPairs; }
    public String spanFrom() { return spanFrom; }
    public String spanTo() { return spanTo; }

    private static double interp(Map<String, TreeMap<Integer, Double>> rows, String g, int k, double def) {
        TreeMap<Integer, Double> row = rows.get(g);
        if (row == null || row.isEmpty()) return def;
        Double hit = row.get(k);
        if (hit != null) return hit;
        if (k < row.firstKey()) return row.firstEntry().getValue();
        if (k > row.lastKey()) return row.lastEntry().getValue();
        int lo = row.lowerKey(k), hi = row.higherKey(k);
        return row.get(lo) + (double) (k - lo) / (hi - lo) * (row.get(hi) - row.get(lo));
    }

    double delta(String g, int k) {
        return interp(table, g, k, 0.0);
    }

    double rawConfidence(String g, int k) {
        return interp(spread, g, k, 0.5);
    }

    double confidence(String g, int k, String division) {
        double raw = rawConfidence(g, k);
        List<double[]> steps = calib.get(division);
        if (steps == null || steps.isEmpty()) return raw;
        double got = steps.get(0)[1];
        for (double[] s : steps) if (raw >= s[0]) got = s[1];
        return got;
    }

    /** prediction_run.params 의 "lower" / prediction_run.params の "lower" */
    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("n_moves", nMoves);
        m.put("n_pairs", nPairs);
        m.put("span", List.of(spanFrom, spanTo));
        Map<String, Integer> groups = new TreeMap<>();
        table.forEach((g, v) -> groups.put(g, v.size()));
        m.put("groups", groups);
        m.put("calibrated_on", calib.keySet().stream().sorted().toList());
        return m;
    }

    /** 검증용 / 検証用 */
    public Map<String, List<double[]>> calibration() {
        return calib;
    }
}
