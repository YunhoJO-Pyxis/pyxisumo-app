package com.pyxisumo.core.rank;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 지위 문자열 → {@link Rank}. 'Maegashira 5 West', 'Juryo 3 East', '東前頭1' 등.
 * <br>地位の文字列 → {@link Rank}。'Maegashira 5 West'、'Juryo 3 East'、'東前頭1' など。
 *
 * <p>해석하지 못하면 예외를 던진다 — 조용히 기본값을 넣으면 반즈케가 통째로 망가진다.
 * <br>解釈できなければ例外を投げる — 黙って既定値を入れると番付全体が壊れる。
 *
 * <p>파이썬 원본: pyxisumo/ranks.py 의 parse_rank (규칙을 한 줄씩 그대로 옮겼다)
 * <br>Python 原本: pyxisumo/ranks.py の parse_rank（ルールを一行ずつそのまま移した）
 */
public final class RankParser {

    private RankParser() {}

    /** 지위명 별칭 / 地位名の別名 */
    private static final Map<String, RankKind> KIND_ALIASES = Map.ofEntries(
        Map.entry("yokozuna", RankKind.Yokozuna), Map.entry("横綱", RankKind.Yokozuna),
        // 横綱大関(요코즈나가 오제키를 겸임)은 요코즈나로 / 横綱大関は横綱として扱う
        Map.entry("yokozuna-ozeki", RankKind.Yokozuna), Map.entry("yokozunaozeki", RankKind.Yokozuna),
        Map.entry("横綱大関", RankKind.Yokozuna),
        Map.entry("ozeki", RankKind.Ozeki), Map.entry("大関", RankKind.Ozeki),
        Map.entry("sekiwake", RankKind.Sekiwake), Map.entry("関脇", RankKind.Sekiwake),
        Map.entry("komusubi", RankKind.Komusubi), Map.entry("小結", RankKind.Komusubi),
        Map.entry("maegashira", RankKind.Maegashira), Map.entry("前頭", RankKind.Maegashira));

    private static final int FLAGS = Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
        | Pattern.UNICODE_CHARACTER_CLASS;

    /** '지위명 매수 동서' / 「地位名 枚数 東西」 */
    private static final Pattern RANK_RE = Pattern.compile(
        "^\\s*(?<kind>[A-Za-z\\u3040-\\u30FF\\u4E00-\\u9FFF\\-]+?)\\s*"
            + "(?<num>\\d+)?\\s*"
            + "(?<side>East|West|E|W|東|西)?\\s*$", FLAGS);

    /** 앞에 붙은 'East ' / 'West ' / 先頭の 'East ' / 'West ' */
    private static final Pattern LEAD_SIDE = Pattern.compile("^(east|west)\\b\\s*", FLAGS);

    /** 지위명 없이 매수만 ('3 East') / 地位名なしで枚数のみ */
    private static final Pattern BARE = Pattern.compile("^(?<num>\\d+)\\s*(?<side>East|West|E|W|東|西)?$", FLAGS);

    /**
     * @param raw          지위 문자열 / 地位の文字列
     * @param divisionHint 반즈케 주소처럼 단을 이미 알면 넘긴다 (모르면 null)
     *                     番付の URL のように段が分かっていれば渡す（不明なら null）
     */
    public static Rank parse(String raw, String divisionHint) {
        if (raw == null) throw new RankParseException("rank string is None");
        String s = raw.strip();
        if (s.isEmpty()) throw new RankParseException("rank string is empty");

        // 앞에 붙은 동/서 ('東前頭1', 'East Maegashira 1') / 先頭の東西
        Side leadSide = null;
        if (s.startsWith("東")) { leadSide = Side.E; s = s.substring(1).strip(); }
        if (s.startsWith("西")) { leadSide = Side.W; s = s.substring(1).strip(); }
        Matcher lead = LEAD_SIDE.matcher(s);
        if (lead.find()) {
            leadSide = Side.normalize(lead.group(1));
            s = s.substring(lead.end());
        }

        s = s.replace("枚目", "").strip();

        // 매수만 온 경우 — 단 힌트가 있어야 해석할 수 있다 / 枚数のみ — 段のヒントが必要
        Matcher bare = BARE.matcher(s);
        if (bare.matches()) {
            if (divisionHint == null) throw new RankParseException("디비전을 알 수 없어 해석 불가: '" + raw + "'");
            Side sideB = bare.group("side") != null ? Side.normalize(bare.group("side")) : leadSide;
            if (sideB == null) throw new RankParseException("rank has no side (East/West): '" + raw + "'");
            Division divB = Division.normalize(divisionHint);
            RankKind kindB = divB == Division.Makuuchi ? RankKind.Maegashira : RankKind.Numbered;
            return new Rank(divB, kindB, Integer.parseInt(bare.group("num")), sideB);
        }

        Matcher m = RANK_RE.matcher(s);
        if (!m.matches()) throw new RankParseException("cannot parse rank: '" + raw + "'");

        String kindRaw = m.group("kind") == null ? "" : m.group("kind").strip();
        Integer num = m.group("num") != null ? Integer.valueOf(Integer.parseInt(m.group("num"))) : null;
        Side side = m.group("side") != null ? Side.normalize(m.group("side")) : leadSide;
        if (side == null) throw new RankParseException("rank has no side (East/West): '" + raw + "'");

        String key = kindRaw.toLowerCase(Locale.ROOT).replace(" ", "").replace("-", "");
        Division division;
        RankKind kind;
        if (KIND_ALIASES.containsKey(key) || KIND_ALIASES.containsKey(kindRaw)) {
            kind = KIND_ALIASES.containsKey(key) ? KIND_ALIASES.get(key) : KIND_ALIASES.get(kindRaw);
            division = Division.Makuuchi;
        } else {
            // 지위명이 아니라 단 이름이 온 경우 ('Juryo 3 East') / 段名が来た場合
            division = Division.normalize(kindRaw);
            kind = RankKind.Numbered;
        }

        if (divisionHint != null) {
            Division hint = Division.normalize(divisionHint);
            // 힌트를 믿되, 마쿠우치 지위명이 왔다면 그쪽이 더 구체적이다
            // ヒントを信じるが、幕内の地位名が来たならそちらがより具体的
            if (hint != division && division != Division.Makuuchi) {
                division = hint;
                kind = RankKind.Numbered;
            }
        }
        if (division == Division.Makuuchi && kind == RankKind.Numbered) {
            throw new RankParseException("Makuuchi 지위명을 찾지 못했다: '" + raw + "'");
        }
        return new Rank(division, kind, num, side);
    }
}
