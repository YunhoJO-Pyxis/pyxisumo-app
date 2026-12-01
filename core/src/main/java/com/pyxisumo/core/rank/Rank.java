package com.pyxisumo.core.rank;

/**
 * 지위 하나 — 예: 마쿠우치 · 마에가시라 · 3매목 · 서.
 * <br>地位ひとつ — 例: 幕内・前頭・3枚目・西。
 *
 * @param division 단 / 段
 * @param kind     지위 종류 / 地位の種類
 * @param num      매수 (마에가시라 3매목 → 3). 없으면 null / 枚数（前頭3枚目 → 3）。なければ null
 * @param side     동·서 / 東・西
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 Rank · rank_value
 */
public record Rank(Division division, RankKind kind, Integer num, Side side) implements Comparable<Rank> {

    public Rank {
        // 마쿠우치는 지위명만, 그 아래는 '번호' 만 쓴다 (DB 제약과 같다)
        // 幕内は地位名のみ、それより下は「番号」のみ使う（DB 制約と同じ）
        if (division == Division.Makuuchi && kind == RankKind.Numbered) {
            throw new RankParseException("Makuuchi 에는 'Numbered' 를 쓰지 않는다 (Yokozuna 와 충돌)");
        }
        if (division != Division.Makuuchi && kind != RankKind.Numbered) {
            throw new RankParseException(division + " 에는 'Numbered' 만 쓴다 (got " + kind + ")");
        }
    }

    /** 서열 숫자 — 낮을수록 위 / 序列番号 — 小さいほど上位 */
    public int value() {
        return value(division, kind, num, side);
    }

    /**
     * 전 서열을 정수 하나로. DB 의 rank_value() 와 반드시 같아야 한다.
     * <br>全序列を一つの整数に。DB の rank_value() と必ず一致させること。
     *
     * <pre>
     *   단 시작값 + 지위 종류 시작값 + (매수 - 1) × 2 + (동 0 / 서 1)
     *   段の開始値 + 地位種類の開始値 + (枚数 - 1) × 2 + (東 0 / 西 1)
     * </pre>
     */
    public static int value(Division division, RankKind kind, Integer num, Side side) {
        int n = Math.max(num == null ? 1 : num, 1);
        return division.base + kind.offset + (n - 1) * 2 + (side == Side.E ? 0 : 1);
    }

    /** 영어 표기 'Maegashira 3 West' / 英語表記 */
    public String labelEn() {
        String head = kind != RankKind.Numbered ? kind.name() : division.name();
        return head + " " + (num == null ? 1 : num) + " " + (side == Side.E ? "East" : "West");
    }

    @Override
    public int compareTo(Rank other) {
        return Integer.compare(value(), other.value());
    }
}
