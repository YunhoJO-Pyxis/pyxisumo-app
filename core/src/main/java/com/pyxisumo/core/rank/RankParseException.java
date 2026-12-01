package com.pyxisumo.core.rank;

/**
 * 지위 문자열을 해석하지 못했을 때. 조용히 기본값을 넣지 않고 반드시 알린다
 * — 지위 하나가 틀리면 반즈케가 통째로 틀어지기 때문이다.
 * <br>番付の文字列を解釈できなかったとき。黙って既定値を入れず必ず知らせる
 * — 地位が一つ違うと番付全体がずれるため。
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 RankParseError
 */
public class RankParseException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public RankParseException(String message) {
        super(message);
    }
}
