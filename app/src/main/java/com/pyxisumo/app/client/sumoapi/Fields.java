package com.pyxisumo.app.client.sumoapi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Sumo-API 응답에서 값을 꺼내는 도구 — '논리 필드 → 후보 키' 방식.
 * <br>Sumo-API のレスポンスから値を取り出す道具 —「論理フィールド → 候補キー」方式。
 *
 * <p><b>왜 이렇게 하나?</b> Sumo-API 는 응답 모양(키 이름)을 문서로 알려 주지 않고, 주소마다
 * 키가 다르다 (선수 목록은 'id', 반즈케는 'rikishiID'). 그래서 키 이름을 하나로 박아 두지 않고
 * 후보 목록을 두어 그 응답에서 직접 찾는다. 못 찾으면 실제로 온 키를 보여 주며 멈춘다.
 * <br><b>なぜこうするのか？</b> Sumo-API はレスポンスの形（キー名）を文書化しておらず、URL ごとに
 * キーが違う（力士一覧は 'id'、番付は 'rikishiID'）。だからキー名を一つに決め打ちせず、
 * 候補リストを持ってそのレスポンスから直接探す。見つからなければ実際のキーを示して止まる。
 *
 * <p>파이썬 원본: pyxisumo/sumoapi.py 의 FIELD_ALIASES · pick · rows_of
 */
public final class Fields {

    private Fields() {}

    /** 논리 필드 → 후보 키 (앞쪽이 우선) / 論理フィールド → 候補キー（前が優先） */
    public static final Map<String, List<String>> ALIASES = Map.ofEntries(
        // 선수 / 力士
        Map.entry("rikishi_id", List.of("id", "rikishiId", "rikishi_id")),
        Map.entry("shikona_en", List.of("shikonaEn", "shikona_en", "shikonaEng", "nameEn")),
        Map.entry("shikona_ja", List.of("shikonaJp", "shikonaJa", "shikona_jp", "shikona", "nameJp")),
        Map.entry("heya", List.of("heya", "stable", "heyaEn")),
        Map.entry("birth_date", List.of("birthDate", "birthdate", "dob")),
        Map.entry("shusshin", List.of("shusshin", "birthPlace", "origin")),
        Map.entry("height", List.of("height", "heightCm", "height_cm")),
        Map.entry("weight", List.of("weight", "weightKg", "weight_kg")),
        Map.entry("debut", List.of("debut", "debutBasho", "firstBasho")),
        Map.entry("retired", List.of("intai", "retired", "retiredBasho", "lastBasho")),
        // 반즈케 / 番付
        Map.entry("rank", List.of("rank", "rankName", "rankLabel")),
        Map.entry("rank_value", List.of("rankValue", "rank_value")),
        Map.entry("wins", List.of("wins", "win", "w")),
        Map.entry("losses", List.of("losses", "loss", "l")),
        Map.entry("absences", List.of("absences", "absence", "kyujo", "a")),
        Map.entry("record", List.of("record", "results")),
        // 대전 / 取組
        Map.entry("day", List.of("day", "matchDay")),
        Map.entry("match_no", List.of("matchNo", "match_no", "matchNumber", "bout")),
        Map.entry("east_id", List.of("eastId", "east_id", "eastRikishiId", "eastRikishiID", "eastRikishi", "east")),
        Map.entry("west_id", List.of("westId", "west_id", "westRikishiId", "westRikishiID", "westRikishi", "west")),
        Map.entry("winner_id", List.of("winnerId", "winner_id")),
        Map.entry("kimarite", List.of("kimarite", "winningTechnique")),
        // 대회 / 場所
        Map.entry("basho_id", List.of("bashoId", "date", "id")),
        Map.entry("start_date", List.of("startDate", "start_date")),
        Map.entry("end_date", List.of("endDate", "end_date")));

    /** 비교용 이름 — 대소문자·구분자를 지운다. rikishiID ≡ rikishiId ≡ rikishi_id */
    public static String normalize(String key) {
        return key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    /**
     * 논리 필드를 응답에서 꺼낸다. 없으면 required 일 때 예외, 아니면 null.
     * <br>論理フィールドをレスポンスから取り出す。なければ required のとき例外、そうでなければ null。
     *
     * <p>후보가 여럿 맞으면 <b>더 구체적인(긴) 이름</b>을 고른다. 반즈케 행에 'id'(행 번호)와
     * 'rikishiID'(선수 번호)가 같이 있을 때 'id' 를 집으면 조용히 엉뚱한 선수가 들어가기 때문이다.
     * <br>候補が複数一致したら<b>より具体的な（長い）名前</b>を選ぶ。番付の行に 'id'（行番号）と
     * 'rikishiID'（力士番号）が両方あるとき 'id' を拾うと、黙って別の力士が入ってしまうため。
     */
    public static JsonNode pick(JsonNode obj, String logical, boolean required) {
        List<String> tried = ALIASES.getOrDefault(logical, List.of(logical));
        Set<String> wanted = new LinkedHashSet<>();
        for (String c : tried) wanted.add(normalize(c));

        List<String> matched = new ArrayList<>();
        Iterator<String> names = obj.fieldNames();
        while (names.hasNext()) {
            String k = names.next();
            if (tried.contains(k) || wanted.contains(normalize(k))) matched.add(k);
        }
        if (!matched.isEmpty()) return obj.get(choose(matched));
        if (required) {
            List<String> observed = new ArrayList<>();
            obj.fieldNames().forEachRemaining(observed::add);
            throw new FieldResolveException(logical, observed, tried);
        }
        return null;
    }

    /** 가장 짧은 이름보다 긴 것 중 첫째, 없으면 첫째 / 最短より長いものの先頭、なければ先頭 */
    private static String choose(List<String> present) {
        if (present.size() == 1) return present.get(0);
        int shortest = present.stream().mapToInt(String::length).min().orElse(0);
        for (String k : present) {
            if (k.length() > shortest) return k;
        }
        return present.get(0);
    }

    /**
     * 응답에서 '행 목록' 을 꺼낸다. 이 API 는 주소마다 감싸는 모양이 다르다.
     * <br>レスポンスから「行のリスト」を取り出す。この API は URL ごとに包み方が違う。
     * <pre>
     *   [ {...}, {...} ]                       리스트 그대로 / リストそのまま
     *   { "records": [ ... ] }                 이름 붙은 봉투 / 名前付きの封筒
     *   { "east": [...], "west": [...] }       반즈케의 동/서 / 番付の東西（"_side" を付ける）
     *   { "bashoId": .., "torikumi": [...] }   정보 + 목록 / 情報＋リスト
     * </pre>
     * 이름을 모르는 봉투라도 dict 리스트가 딱 하나면 그것을 내용물로 본다.
     * <br>名前の分からない封筒でも、オブジェクトのリストが一つだけならそれを中身とみなす。
     */
    public static List<ObjectNode> rowsOf(JsonNode data) {
        List<ObjectNode> out = new ArrayList<>();
        if (data == null || data.isNull()) return out;
        if (data.isArray()) {
            for (JsonNode r : data) if (r.isObject()) out.add((ObjectNode) r);
            return out;
        }
        if (!data.isObject()) return out;

        // 1) 동/서로 나눠 주는 반즈케 — 어느 쪽인지 '_side' 로 남긴다
        //    東西に分かれた番付 — どちら側か '_side' に残す
        if ((data.has("east") && data.get("east").isArray()) || (data.has("west") && data.get("west").isArray())) {
            for (String[] sk : new String[][] {{"east", "E"}, {"west", "W"}}) {
                JsonNode side = data.get(sk[0]);
                if (side == null || !side.isArray()) continue;
                for (JsonNode r : side) {
                    if (!r.isObject()) continue;
                    ObjectNode copy = ((ObjectNode) r).deepCopy();
                    copy.set("_side", TextNode.valueOf(sk[1]));
                    out.add(copy);
                }
            }
            if (!out.isEmpty()) return out;
        }

        // 2) 잘 알려진 봉투 이름 / よく知られた封筒の名前
        for (String key : List.of("records", "results", "data", "items", "rikishis",
                                  "torikumi", "banzuke", "matches", "bouts", "kimarite")) {
            JsonNode v = data.get(key);
            if (v != null && v.isArray()) {
                List<ObjectNode> objs = new ArrayList<>();
                for (JsonNode r : v) if (r.isObject()) objs.add((ObjectNode) r);
                if (!objs.isEmpty()) return objs;
            }
        }

        // 3) 이름을 모르는 봉투 — 객체 리스트가 딱 하나면 그것 / 名前不明の封筒 — オブジェクトのリストが一つならそれ
        List<JsonNode> candidates = new ArrayList<>();
        data.elements().forEachRemaining(v -> {
            if (v.isArray() && !v.isEmpty()) {
                boolean allObj = true;
                for (JsonNode r : v) if (!r.isObject()) { allObj = false; break; }
                if (allObj) candidates.add(v);
            }
        });
        if (candidates.size() == 1) {
            for (JsonNode r : candidates.get(0)) out.add((ObjectNode) r);
        }
        return out;
    }
}
