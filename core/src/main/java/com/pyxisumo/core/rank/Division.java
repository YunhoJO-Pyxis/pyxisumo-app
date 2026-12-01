package com.pyxisumo.core.rank;

import java.util.Locale;
import java.util.Map;

/**
 * 단(段, 디비전) — 마쿠우치부터 조노구치, 그리고 반즈케 밖(番付外).
 * <br>段（ディビジョン）— 幕内から序ノ口、そして番付外。
 *
 * <p>base 는 서열 숫자(rank value)의 시작값이다. 값이 작을수록 높은 지위.
 * DB 의 rank_value() 함수와 반드시 같아야 한다 (db/migration/V1__schema.sql).
 * <br>base は序列番号（rank value）の開始値。値が小さいほど上位。
 * DB の rank_value() 関数と必ず一致させること。
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 DIVISIONS · DIVISION_BASE · normalize_division
 */
public enum Division {
    Makuuchi(0, "幕内"),
    Juryo(10_000, "十両"),
    Makushita(20_000, "幕下"),
    Sandanme(40_000, "三段目"),
    Jonidan(60_000, "序二段"),
    Jonokuchi(80_000, "序ノ口"),
    Banzukegai(99_000, "番付外");

    /** 서열 숫자의 시작값 / 序列番号の開始値 */
    public final int base;
    /** 일본어 이름 / 日本語名 */
    public final String ja;

    Division(int base, String ja) {
        this.base = base;
        this.ja = ja;
    }

    /** 세키토리(관취: 마쿠우치·쥬료)인가 / 関取（幕内・十両）か */
    public boolean isSekitori() {
        return this == Makuuchi || this == Juryo;
    }

    /** 표기 흔들림을 흡수하는 별칭 / 表記ゆれを吸収する別名 */
    private static final Map<String, Division> ALIASES = Map.ofEntries(
        Map.entry("makuuchi", Makuuchi), Map.entry("makunouchi", Makuuchi), Map.entry("幕内", Makuuchi),
        Map.entry("juryo", Juryo), Map.entry("jūryō", Juryo), Map.entry("十両", Juryo),
        Map.entry("makushita", Makushita), Map.entry("幕下", Makushita),
        Map.entry("sandanme", Sandanme), Map.entry("三段目", Sandanme),
        Map.entry("jonidan", Jonidan), Map.entry("序二段", Jonidan),
        Map.entry("jonokuchi", Jonokuchi), Map.entry("序ノ口", Jonokuchi),
        Map.entry("banzukegai", Banzukegai), Map.entry("banzuke-gai", Banzukegai),
        Map.entry("番付外", Banzukegai));

    /**
     * 'makuuchi', '幕内', 'Juryo' 등을 Division 으로. 모르는 이름이면 예외.
     * <br>'makuuchi'、'幕内'、'Juryo' などを Division に。不明な名前なら例外。
     */
    public static Division normalize(String raw) {
        if (raw == null) throw new RankParseException("unknown division: null");
        for (Division d : values()) {
            if (d.name().equals(raw)) return d;
        }
        String key = raw.strip().toLowerCase(Locale.ROOT).replace(" ", "");
        Division hit = ALIASES.get(key);
        if (hit != null) return hit;
        String s = raw.strip();
        if (!s.isEmpty()) {
            // 파이썬의 str.capitalize() — 첫 글자만 대문자, 나머지는 소문자
            // Python の str.capitalize() — 先頭だけ大文字、残りは小文字
            String cap = s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1).toLowerCase(Locale.ROOT);
            for (Division d : values()) {
                if (d.name().equals(cap)) return d;
            }
        }
        throw new RankParseException("unknown division: '" + raw + "'");
    }
}
