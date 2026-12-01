package com.pyxisumo.app.service.ingest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pyxisumo.app.client.sumoapi.Fields;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankParseException;
import com.pyxisumo.core.rank.RankParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 산단메~조노구치의 대전을 <b>반즈케 응답의 선수별 15일 기록</b>으로 만든다.
 * <br>三段目〜序ノ口の取組を<b>番付レスポンスの力士ごとの15日分の記録</b>から作る。
 *
 * <ul>
 *   <li>날짜별 대진표를 받으면 대회 하나에 45번 불러야 하지만, 반즈케 응답에는 이미 선수마다
 *       '며칠째 누구와 붙어 이겼나·기술' 이 있다. 그래서 3번이면 된다.
 *       <br>日別の取組表なら1場所に45回呼ぶ必要があるが、番付レスポンスには力士ごとに
 *       「何日目に誰と当たって勝ったか・決まり手」が既にある。だから3回で済む。</li>
 *   <li>같은 대전이 양쪽 선수의 기록에 한 번씩 나온다 — 한 번만 넣는다.
 *       <br>同じ取組が両者の記録に一回ずつ出る — 一回だけ入れる。</li>
 *   <li>한쪽이 마쿠시타 이상인 대전은 넣지 않는다 (위 단의 대진표에서 이미 받는다).
 *       <br>片方が幕下以上の取組は入れない（上の段の取組表で既に取得している）。</li>
 *   <li>동/서는 기록에 없다 — 지위가 높은 쪽을 동으로 둔다.
 *       <br>東西は記録にない — 地位が高い方を東とする。</li>
 * </ul>
 * 파이썬 원본: pyxisumo/ingest.py 의 bouts_from_records
 */
public final class LowerBouts {

    private LowerBouts() {}

    /** 기록의 result → (이겼나, 부전인가) / 記録の result → （勝ったか、不戦か） */
    private static final Map<String, boolean[]> RESULTS = Map.of(
        "win", new boolean[] {true, false}, "loss", new boolean[] {false, false},
        "fusen win", new boolean[] {true, true}, "fusen loss", new boolean[] {false, true});

    private record Where(int value, String division) {}

    private record Bout(int day, String division, long east, long west, long winner, String kimarite, boolean fusen) {}

    /**
     * @param rowsByDiv 단 → 반즈케 행 (순서 유지) / 段 → 番付の行（順序を保持）
     * @return UPSERT_TORIKUMI 에 넣을 줄 / UPSERT_TORIKUMI に入れる行
     */
    public static List<List<Object>> build(String bashoId, Map<String, List<ObjectNode>> rowsByDiv) {
        Map<Long, Where> where = new HashMap<>();
        rowsByDiv.forEach((div, rows) -> {
            for (ObjectNode r : rows) {
                Long rid = Values.asInt(Fields.pick(r, "rikishi_id", false), null);
                if (rid == null) continue;
                try {
                    JsonNode rk = Fields.pick(r, "rank", false);
                    Rank rank = RankParser.parse(rk == null || rk.isNull() ? null : rk.asText(), div);
                    where.put(rid, new Where(rank.value(), rank.division().name()));
                } catch (RankParseException e) {
                    // 지위를 모르면 그 선수의 대전은 만들지 않는다 / 地位不明ならその力士の取組は作らない
                }
            }
        });

        // (날, 작은 번호, 큰 번호) → 대전. 처음 나온 순서대로 / （日、小さい番号、大きい番号）→ 取組
        Map<List<Long>, Bout> bouts = new LinkedHashMap<>();
        rowsByDiv.forEach((div, rows) -> {
            for (ObjectNode r : rows) {
                Long me = Values.asInt(Fields.pick(r, "rikishi_id", false), null);
                JsonNode rec = r.get("record");
                if (me == null || !where.containsKey(me) || rec == null || !rec.isArray()) continue;
                for (int i = 1; i <= Math.min(15, rec.size()); i++) {
                    JsonNode x = rec.get(i - 1);
                    if (!x.isObject()) continue;
                    JsonNode resNode = x.get("result");
                    String resKey = resNode == null || resNode.isNull() ? "" : resNode.asText().strip().toLowerCase(Locale.ROOT);
                    boolean[] res = RESULTS.get(resKey);
                    Long opp = Values.asInt(x.get("opponentID"), null);
                    if (res == null || opp == null || !where.containsKey(opp) || opp.equals(me)) continue;
                    List<Long> key = Arrays.asList((long) i, Math.min(me, opp), Math.max(me, opp));
                    if (bouts.containsKey(key)) continue;
                    long east = where.get(me).value() <= where.get(opp).value() ? me : opp;
                    long west = east == me ? opp : me;
                    JsonNode kimNode = x.get("kimarite");
                    String kim = kimNode == null || kimNode.isNull() ? "" : kimNode.asText().strip().toLowerCase(Locale.ROOT);
                    boolean won = res[0];
                    boolean fusen = res[1];
                    bouts.put(key, new Bout(i, where.get(east).division(), east, west, won ? me : opp,
                        fusen || kim.isEmpty() || kim.startsWith("fusen") ? null : kim, fusen));
                }
            }
        });

        // 날·단마다 지위 순서로 번호를 매긴다 / 日・段ごとに地位順で番号を振る
        Map<String, List<Bout>> byDay = new TreeMap<>();
        for (Bout b : bouts.values()) {
            byDay.computeIfAbsent(String.format("%03d|%s", b.day(), b.division()), k -> new ArrayList<>()).add(b);
        }
        List<List<Object>> out = new ArrayList<>();
        for (List<Bout> items : byDay.values()) {
            items.sort(Comparator.comparingInt(b -> where.get(b.east()).value()));
            int no = 1;
            for (Bout b : items) {
                out.add(Arrays.asList(bashoId, b.day(), b.division(), no++, b.east(), b.west(), b.winner(),
                    b.kimarite(), b.fusen()));
            }
        }
        return out;
    }
}
