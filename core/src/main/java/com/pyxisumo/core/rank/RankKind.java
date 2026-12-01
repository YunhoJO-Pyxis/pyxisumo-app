package com.pyxisumo.core.rank;

/**
 * 지위 종류 — 요코즈나·오제키·세키와케·코무스비·마에가시라, 그리고 마쿠우치 아래의 '번호' 지위.
 * <br>地位の種類 — 横綱・大関・関脇・小結・前頭、そして幕内より下の「番号」地位。
 *
 * <p>offset 은 마쿠우치 안에서의 서열 숫자 시작값 (요코즈나 0, 오제키 100 …).
 * <br>offset は幕内の中での序列番号の開始値（横綱 0、大関 100 …）。
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 RANK_KINDS · RANK_KIND_OFFSET
 */
public enum RankKind {
    Yokozuna(0, "横綱"),
    Ozeki(100, "大関"),
    Sekiwake(200, "関脇"),
    Komusubi(300, "小結"),
    Maegashira(400, "前頭"),
    /** 쥬료 이하 — '쥬료 3' 처럼 단 이름 + 번호 / 十両以下 — 「十両3」のように段名＋番号 */
    Numbered(0, "");

    public final int offset;
    public final String ja;

    RankKind(int offset, String ja) {
        this.offset = offset;
        this.ja = ja;
    }

    /** 산야쿠(코무스비 이상)인가 / 三役（小結以上）か */
    public boolean isSanyaku() {
        return this == Yokozuna || this == Ozeki || this == Sekiwake || this == Komusubi;
    }
}
