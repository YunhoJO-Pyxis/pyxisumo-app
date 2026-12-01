package com.pyxisumo.core.site;

/**
 * 선수 페이지 '대회별 지위 변화' 그래프의 세로 위치.
 * <br>力士ページ「場所ごとの地位の変化」グラフの縦位置。
 * 파이썬 원본: pyxisumo/site/build.py 의 CHART_BANDS · chart_y
 *
 * <p>세로축은 '반즈케에서 몇 번째 자리인가' 를 단마다 다른 비율로 줄여 잇는다.
 * 마쿠시타 아래는 매수가 60~120 까지 가므로 같은 비율로 그리면 마쿠우치가 납작해진다 —
 * 아래 단일수록 1매의 높이를 줄인다. 값이 작을수록 위(높은 지위)다.
 *
 * <pre>
 *   마쿠우치   0 ~ 21   요코즈나 0 · 오제키 1 · 세키와케 2 · 코무스비 3 · 마에가시라 n → 3+n
 *   쥬료      21.5 부터  1매 = 1.0
 *   마쿠시타   35.5 부터  1매 = 0.4
 *   산단메     59.5 부터  1매 = 0.2
 *   조니단     79.5 부터  1매 = 0.15
 *   조노구치   97.5 부터  1매 = 0.3      (바닥 108)
 * </pre>
 * 서(W)는 동(E)보다 반 칸쯤 아래 (마쿠우치 0.3, 그 아래는 0.3 × 1매 높이).
 * 다음 단의 시작을 넘지 않게 자른다.
 */
public final class RankChart {

    static final String[] DIVS = {"Juryo", "Makushita", "Sandanme", "Jonidan", "Jonokuchi"};
    static final double[] TOP = {21.5, 35.5, 59.5, 79.5, 97.5};
    static final double[] STEP = {1.0, 0.4, 0.2, 0.15, 0.3};
    public static final double BOTTOM = 108.0;

    /** 그래프의 세로 위치. 반즈케 밖(Banzukegai 등)이면 null */
    public static Double y(String division, String kind, int num, String side) {
        int n = Math.max(1, num);                    // 파이썬: max(1, i(num, 1))
        double w = "W".equals(side) ? 0.3 : 0.0;
        if ("Makuuchi".equals(division)) {
            switch (kind) {
                case "Yokozuna": return 0.0 + 0.2 + w;
                case "Ozeki": return 1.0 + 0.2 + w;
                case "Sekiwake": return 2.0 + 0.2 + w;
                case "Komusubi": return 3.0 + 0.2 + w;
                default: return Math.min(3.0 + n, 21.0) + w;
            }
        }
        for (int k = 0; k < DIVS.length; k++) {
            if (DIVS[k].equals(division)) {
                double next = k + 1 < TOP.length ? TOP[k + 1] : BOTTOM;
                return Math.min(TOP[k] + (n - 0.5) * STEP[k] + w * STEP[k], next - 0.1);
            }
        }
        return null;
    }
}
