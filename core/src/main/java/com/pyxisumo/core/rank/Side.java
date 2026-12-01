package com.pyxisumo.core.rank;

import java.util.Locale;
import java.util.Map;

/**
 * 동(東) / 서(西). 같은 지위라면 동이 서보다 반 칸 위다.
 * <br>東／西。同じ地位なら東が西より半枚上。
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 normalize_side
 */
public enum Side {
    E("東"), W("西");

    public final String ja;

    Side(String ja) {
        this.ja = ja;
    }

    private static final Map<String, Side> ALIASES = Map.of(
        "e", E, "east", E, "東", E, "higashi", E,
        "w", W, "west", W, "西", W, "nishi", W);

    /** 'East', 'w', '東' 등을 Side 로 / 'East'、'w'、'東' などを Side に */
    public static Side normalize(String raw) {
        if (raw != null) {
            Side s = ALIASES.get(raw.strip().toLowerCase(Locale.ROOT));
            if (s != null) return s;
        }
        throw new RankParseException("unknown side: '" + raw + "'");
    }
}
