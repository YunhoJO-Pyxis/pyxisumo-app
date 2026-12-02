package com.pyxisumo.core.predict;

/**
 * 대회 번호 'YYYYMM' 계산 — 본대회는 홀수 달이라 한 대회 = 2개월.
 * <br>場所番号 'YYYYMM' の計算 — 本場所は奇数月なので一場所 = 2か月。
 *
 * <p>파이썬 원본: pyxisumo/run_predict.py 의 prev_basho · next_basho
 */
public final class BashoIds {

    private BashoIds() {}

    /** back 대회 전 / back 場所前 */
    public static String prev(String bashoId, int back) {
        int y = Integer.parseInt(bashoId.substring(0, 4)), m = Integer.parseInt(bashoId.substring(4));
        for (int i = 0; i < back; i++) {
            m -= 2;
            if (m < 1) {
                y -= 1;
                m += 12;
            }
        }
        return String.format("%04d%02d", y, m);
    }

    /** 다음 대회 / 次の場所 */
    public static String next(String bashoId) {
        int y = Integer.parseInt(bashoId.substring(0, 4)), m = Integer.parseInt(bashoId.substring(4)) + 2;
        if (m > 12) {
            y += 1;
            m -= 12;
        }
        return String.format("%04d%02d", y, m);
    }

    /** N년 전 같은 달 (지난 N년 표의 시작) / N年前の同じ月（過去N年の表の始まり） */
    public static String yearsBefore(String bashoId, int years) {
        return (Integer.parseInt(bashoId.substring(0, 4)) - years) + bashoId.substring(4);
    }
}
