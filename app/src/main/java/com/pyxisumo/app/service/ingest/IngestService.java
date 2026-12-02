package com.pyxisumo.app.service.ingest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pyxisumo.app.client.sumoapi.Fields;
import com.pyxisumo.app.client.sumoapi.SumoApi;
import com.pyxisumo.app.repository.jdbc.IngestSql;
import com.pyxisumo.app.repository.jdbc.IngestWriter;
import com.pyxisumo.core.name.Romaji;
import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankParseException;
import com.pyxisumo.core.rank.RankParser;
import com.pyxisumo.core.rank.Side;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Sumo-API → DB 수집. 장중 갱신(live), 대회 반즈케(basho), 선수·결정수 목록(daily).
 * <br>Sumo-API → DB 収集。場所中の更新（live）、場所の番付（basho）、力士・決まり手の一覧（daily）。
 *
 * <p><b>모든 쓰기는 여러 번 해도 결과가 같다</b> — 배치가 겹치거나 다시 돌아도 안전하다.
 * <br><b>すべての書き込みは何度行っても結果が同じ</b> — バッチが重なっても再実行しても安全。
 *
 * <p>파이썬 원본: pyxisumo/ingest.py. 함수 이름·순서·예외 처리를 그대로 옮겼고,
 * {@code IngestParityTest} 가 같은 API 응답에서 파이썬과 <b>같은 SQL·같은 값</b>을 쓰는지 확인한다.
 * <br>Python 原本: pyxisumo/ingest.py。関数名・順序・例外処理をそのまま移し、
 * {@code IngestParityTest} が同じ API レスポンスで Python と<b>同じ SQL・同じ値</b>を書くか確認する。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IngestService {

    public static final List<String> SEKITORI = List.of("Makuuchi", "Juryo");
    /** 대진표를 날짜별로 받는 단 / 取組表を日別に取得する段 */
    public static final List<String> FULL = List.of("Makuuchi", "Juryo", "Makushita");
    /** 반즈케 응답의 15일 기록으로 대전을 만드는 단 / 番付の15日分の記録から取組を作る段 */
    public static final List<String> LOWER = List.of("Sandanme", "Jonidan", "Jonokuchi");
    public static final List<String> ALL = List.of("Makuuchi", "Juryo", "Makushita", "Sandanme", "Jonidan", "Jonokuchi");

    /** Sumo-API 에서 읽는다 / Sumo-API から読む */
    private final SumoApi api;
    /** DB 에 쓴다 (시험·비교 때는 CapturingWriter) / DB に書く（テスト・比較時は CapturingWriter） */
    private final IngestWriter db;

    // ------------------------------------------------------------------
    //  명령 단위 / コマンド単位
    // ------------------------------------------------------------------

    /**
     * 장중 갱신 — 대회 정보 + 반즈케(성적) + 대진표(마쿠시타까지) + 하위 단.
     * <br>場所中の更新 — 場所情報＋番付（成績）＋取組表（幕下まで）＋下位の段。
     *
     * <p>대회 정보(초일)도 매번 받는다 — 며칠째인지가 초일에서 나오므로, 한 번 잘못 들어가도 스스로 낫는다.
     * 하위 단이 실패해도 위의 관취·마쿠시타 갱신은 살린다.
     * <br>場所情報（初日）も毎回取得する — 何日目かは初日から決まるので、一度間違って入っても自然に直る。
     * 下位の段が失敗しても、上の関取・幕下の更新は生かす。
     */
    public void live(String bashoId, List<Integer> days) {
        bashoMeta(bashoId);
        banzuke(bashoId, FULL, null);
        torikumi(bashoId, days, FULL);
        try {
            db.inTransaction(() -> lower(bashoId));
        } catch (RuntimeException e) {
            log.warn("하위 단 갱신 실패 (관취·마쿠시타는 정상) / 下位の段の更新に失敗（関取・幕下は正常）: {}", e.toString());
        }
    }

    /** 대회 반즈케 — 대회 정보 + 조노구치까지의 반즈케 / 場所の番付 — 場所情報＋序ノ口までの番付 */
    public void basho(String bashoId) {
        bashoMeta(bashoId);
        banzuke(bashoId, ALL, null);
    }

    /**
     * 이 대회 반즈케가 발표됐나 — 마쿠우치 한 단만 물어본다 (DB 에 쓰지 않는다). 발표 전에는 빈 응답이 온다.
     * <br>この場所の番付が発表されたか — 幕内だけ問い合わせる（DB に書かない）。発表前は空の応答が来る。
     */
    public boolean banzukeReleased(String bashoId) {
        return !Fields.rowsOf(api.banzuke(bashoId, "Makuuchi")).isEmpty();
    }

    // ------------------------------------------------------------------
    //  단계 / 段階
    // ------------------------------------------------------------------

    /** 결정수 용어집 / 決まり手の用語集 */
    public int kimarite() {
        List<List<Object>> payload = new ArrayList<>();
        for (ObjectNode r : Fields.rowsOf(api.kimarite())) {
            Object code = or(raw(r, "kimarite"), raw(r, "code"), raw(r, "name"));
            if (!truthy(code)) continue;
            payload.add(Arrays.asList(String.valueOf(code).strip().toLowerCase(Locale.ROOT),
                or(raw(r, "nameJp"), raw(r, "name_ja"), raw(r, "kanji")),
                or(raw(r, "nameEn"), raw(r, "name_en"), String.valueOf(code)),
                or(raw(r, "category"), raw(r, "type"))));
        }
        int n = db.batch(IngestSql.UPSERT_KIMARITE, payload);
        log.info("kimarite: {}건", n);
        return n;
    }

    /**
     * 선수 목록 전부 (은퇴 포함) — 헤야·생일·키·몸무게·데뷔·은퇴와 시코나.
     * <br>力士一覧すべて（引退を含む）— 部屋・生年月日・身長・体重・初土俵・引退と四股名。
     */
    public int rikishis() {
        Map<String, List<Object>> heya = new LinkedHashMap<>();
        List<List<Object>> rikishi = new ArrayList<>();
        List<List<Object>> shikona = new ArrayList<>();
        final int page = 1000;
        for (int skip = 0; ; skip += page) {
            List<ObjectNode> rows = Fields.rowsOf(api.rikishis(page, skip, true));
            for (ObjectNode r : rows) {
                Long rid = Values.asInt(Fields.pick(r, "rikishi_id", true), null);
                if (rid == null) continue;
                Object heyaEn = Values.raw(Fields.pick(r, "heya", false));
                String slug = truthy(heyaEn) ? Values.slugify(String.valueOf(heyaEn)) : null;
                if (slug != null && !heya.containsKey(slug)) {
                    heya.put(slug, Arrays.asList(slug, null, String.valueOf(heyaEn), null));
                }
                String debut = Values.asBashoId(Fields.pick(r, "debut", false));
                String retired = Values.asBashoId(Fields.pick(r, "retired", false));
                rikishi.add(Arrays.asList(rid,
                    Values.asDate(Fields.pick(r, "birth_date", false)),
                    Values.raw(Fields.pick(r, "shusshin", false)),
                    Values.asNum(Fields.pick(r, "height", false)),
                    Values.asNum(Fields.pick(r, "weight", false)),
                    slug, debut, retired));
                // '旭富士(あさひふじ)' 처럼 읽는 법이 붙어 오면 떼어 가나 칸으로
                // '旭富士(あさひふじ)' のように読みが付いていれば外して仮名の欄へ
                String[] split = Romaji.splitReading(pyStrOrEmpty(Values.raw(Fields.pick(r, "shikona_ja", false))));
                String nameJa = split[0].isEmpty() ? null : split[0];
                Object nameEn = Values.raw(Fields.pick(r, "shikona_en", false));
                if (nameJa != null || truthy(nameEn)) {
                    Object kana = or(raw(r, "shikonaKana"), raw(r, "shikona_kana"), split[1]);
                    shikona.add(Arrays.asList(rid, debut != null ? debut : "000000", retired, nameJa, kana, nameEn));
                } else {
                    log.warn("리키시 {}: 시코나가 없어 건너뜁니다 / 四股名がないためスキップ", rid);
                }
            }
            if (rows.size() < page) break;
        }
        db.batch(IngestSql.UPSERT_HEYA, new ArrayList<>(heya.values()));
        db.batch(IngestSql.UPSERT_RIKISHI, rikishi);
        db.batch(IngestSql.UPSERT_SHIKONA, shikona);
        log.info("rikishi: {}명, heya: {}개", rikishi.size(), heya.size());
        return rikishi.size();
    }

    /** 대회 정보(이름·초일·센슈라쿠) + 우승·삼상 / 場所情報（名前・初日・千秋楽）＋優勝・三賞 */
    public void bashoMeta(String bashoId) {
        JsonNode data = api.basho(bashoId);
        if (data == null || !data.isObject()) {
            log.warn("basho {}: 메타 없음 / メタ情報なし", bashoId);
            return;
        }
        Object name = or(Values.raw(data.get("name")), Values.raw(data.get("nameJp")));
        db.batch(IngestSql.UPSERT_BASHO, List.of(Arrays.asList(bashoId, name,
            Values.asDate(Fields.pick(data, "start_date", false)),
            Values.asDate(Fields.pick(data, "end_date", false)))));
        awards(bashoId, data);
    }

    /**
     * 우승·삼상을 적는다. <b>발표된 게 없으면 손대지 않는다</b> — 대회 중에는 늘 비어 있고,
     * API 가 잠깐 빈 응답을 줄 때 지워 버리면 예측에서 우승이 사라진다.
     * <br>優勝・三賞を書く。<b>発表がなければ触らない</b> — 場所中は常に空で、
     * API が一時的に空を返したときに消すと予想から優勝が消える。
     */
    public int awards(String bashoId, JsonNode data) {
        List<Awards.Award> list = Awards.parse(data);
        if (list.isEmpty()) return 0;
        db.batch(IngestSql.CLEAR_AWARDS, List.of(Arrays.asList(bashoId)));
        List<List<Object>> rows = new ArrayList<>();
        for (Awards.Award a : list) rows.add(Arrays.asList(bashoId, a.award(), a.division(), a.rikishiApiId()));
        db.batch(IngestSql.INSERT_AWARD, rows);
        return list.size();
    }

    /**
     * 반즈케 행이 가리키는 선수 번호가 표에 있게 한다. 없으면 자리만 먼저 만들고, 이름을 알면 같이 넣는다.
     * <br>番付の行が指す力士番号が表にあるようにする。なければ枠だけ先に作り、名前が分かれば一緒に入れる。
     */
    void ensureRikishi(List<Long> apiIds, Map<Long, Object[]> names) {
        TreeSet<Long> ids = new TreeSet<>();
        for (Long i : apiIds) if (i != null && i != 0) ids.add(i);
        if (ids.isEmpty()) return;
        List<List<Object>> stub = new ArrayList<>();
        for (Long i : ids) stub.add(Arrays.asList(i));
        db.batch(IngestSql.UPSERT_RIKISHI_STUB, stub);
        if (names != null && !names.isEmpty()) {
            List<List<Object>> rows = new ArrayList<>();
            for (Long i : ids) {
                Object[] got = names.get(i);
                if (got == null) continue;
                String[] split = Romaji.splitReading(pyStrOrEmpty(got[0]));
                String ja = split[0].isEmpty() ? null : split[0];
                if (ja != null || truthy(got[1])) rows.add(Arrays.asList(i, "000000", null, ja, split[1], got[1]));
            }
            db.batch(IngestSql.UPSERT_SHIKONA, rows);
        }
    }

    /**
     * 반즈케(성적 포함). cache 를 주면 받은 응답을 단 이름으로 담아 둔다 (같은 것을 두 번 부르지 않게).
     * <br>番付（成績を含む）。cache を渡すと受け取ったレスポンスを段名で保存する（同じものを二度呼ばないように）。
     */
    public int banzuke(String bashoId, List<String> divisions, Map<String, JsonNode> cache) {
        int total = 0;
        for (String div : divisions) {
            JsonNode data = api.banzuke(bashoId, div);
            if (cache != null) cache.put(div, data);
            List<ObjectNode> rows = Fields.rowsOf(data);
            List<List<Object>> payload = new ArrayList<>();
            int skipped = 0;
            Map<Long, Object[]> names = new LinkedHashMap<>();
            for (ObjectNode r : rows) {
                Long rid = Values.asInt(Fields.pick(r, "rikishi_id", false), null);
                if (rid == null) {
                    skipped++;
                    continue;
                }
                JsonNode rankNode = Fields.pick(r, "rank", false);
                String rankRaw = rankNode == null || rankNode.isNull() ? null : rankNode.asText();
                Rank rank;
                try {
                    rank = RankParser.parse(rankRaw, div);
                } catch (RankParseException e) {
                    // 조용히 넘기지 않는다 — 반즈케가 통째로 틀어진다 / 黙って流さない — 番付全体がずれる
                    log.error("지위 해석 실패 / 地位の解釈に失敗 ({}, rikishi={}): {}", bashoId, rid, e.getMessage());
                    skipped++;
                    continue;
                }
                long[] wla = record(r);
                names.put(rid, new Object[] {
                    or(raw(r, "shikonaJp"), raw(r, "shikona_ja")),
                    or(raw(r, "shikonaEn"), raw(r, "shikona_en"))});
                payload.add(Arrays.asList(bashoId, rid, rank.division().name(), rank.kind().name(), rank.num(),
                    sideOf(r, rank).name(), rankRaw == null ? "None" : rankRaw, wla[0], wla[1], wla[2]));
            }

            // 표에 없는 선수 번호를 먼저 만든다 (이름은 그 선수의 행에서) / 表にない力士番号を先に作る
            List<Long> ids = new ArrayList<>();
            for (List<Object> p : payload) ids.add((Long) p.get(1));
            ensureRikishi(ids, names);

            // 같은 자리에 두 명이면 뒤엣것을 넣지 않는다 — 그대로 넣으면 그 대회 적재가 통째로 멈춘다
            // 同じ枠に二人いれば後の方を入れない — そのまま入れるとその場所の取り込み全体が止まる
            Map<List<Object>, List<Object>> seen = new LinkedHashMap<>();
            List<List<Object>> deduped = new ArrayList<>();
            for (List<Object> row : payload) {
                List<Object> slot = Arrays.asList(row.get(2), row.get(3), row.get(4), row.get(5));
                if (seen.containsKey(slot)) {
                    log.error("{}/{}: 같은 자리에 두 명 / 同じ枠に二人 — {} · rikishi {} 와 {}. 뒤엣것을 넣지 않습니다",
                        bashoId, div, slot, seen.get(slot).get(1), row.get(1));
                    skipped++;
                    continue;
                }
                seen.put(slot, row);
                deduped.add(row);
            }
            db.batch(IngestSql.UPSERT_BANZUKE, deduped);
            total += deduped.size();
            log.info("banzuke {}/{}: {}건 적재, {}건 건너뜀", bashoId, div, deduped.size(), skipped);

            // 행은 받았는데 한 건도 못 넣었다면 해석이 틀린 것 / 行は来たのに一件も入らない ＝ 解釈が間違っている
            if (!rows.isEmpty() && deduped.isEmpty()) {
                List<String> keys = new ArrayList<>();
                rows.get(0).fieldNames().forEachRemaining(keys::add);
                throw new IngestException(bashoId + "/" + div + ": " + rows.size()
                    + "행을 받았지만 한 건도 해석하지 못했습니다 / 一件も解釈できませんでした. 실제 키: "
                    + keys.stream().sorted().toList());
            }
        }
        return total;
    }

    /**
     * 날짜별 대진표·결과. <b>아직 없는 날을 물어보는 것은 정상</b> — 내일 대진표는 전날 오후에 나오므로
     * 일부러 하루 앞까지 받아 본다. 그날 받기에 실패해도 다른 날은 계속한다.
     * <br>日別の取組・結果。<b>まだない日を問い合わせるのは正常</b> — 翌日の取組は前日の午後に出るので
     * わざと一日先まで取得してみる。その日の取得に失敗しても他の日は続ける。
     */
    public int torikumi(String bashoId, List<Integer> days, List<String> divisions) {
        int total = 0;
        for (String div : divisions) {
            for (int day : days) {
                List<ObjectNode> rows;
                try {
                    rows = Fields.rowsOf(api.torikumi(bashoId, div, day));
                } catch (RuntimeException e) {
                    log.warn("torikumi {}/{} {}일차: {} — 건너뜁니다 / スキップ", bashoId, div, day, e.toString());
                    continue;
                }
                if (rows.isEmpty()) {
                    log.info("torikumi {}/{} {}일차: 아직 없습니다 / まだありません", bashoId, div, day);
                    continue;
                }
                List<List<Object>> payload = new ArrayList<>();
                int unmapped = 0;
                int i = 0;
                for (ObjectNode r : rows) {
                    i++;
                    Long east = Values.asId(Fields.pick(r, "east_id", false));
                    Long west = Values.asId(Fields.pick(r, "west_id", false));
                    if (east == null && west == null) {
                        unmapped++;
                        continue;
                    }
                    Long winner = Values.asId(Fields.pick(r, "winner_id", false));
                    // 승자가 대전자 둘 중 하나가 아니면 '미확정' 으로 / 勝者が対戦者でなければ「未確定」に
                    if (winner != null && !winner.equals(east) && !winner.equals(west)) {
                        log.warn("torikumi {} {}일차 {}: 승자 {} 가 대전자({}, {})가 아닙니다 — 미확정으로 둡니다",
                            bashoId, day, r.get("id"), winner, east, west);
                        winner = null;
                    }
                    JsonNode kimNode = Fields.pick(r, "kimarite", false);
                    String kim = truthy(Values.raw(kimNode)) ? String.valueOf(Values.raw(kimNode)).strip().toLowerCase(Locale.ROOT) : null;
                    if (kim != null && kim.isEmpty()) kim = null;
                    Long matchNo = Values.asInt(Fields.pick(r, "match_no", false), (long) i);
                    if (matchNo == null || matchNo == 0) matchNo = (long) i;
                    boolean isFusenWord = kim != null && Set.of("fusen", "fusensho", "fusenpai").contains(kim);
                    payload.add(Arrays.asList(bashoId, day, Division.normalize(div).name(), matchNo,
                        east, west, winner, kim != null && !isFusenWord ? kim : null,
                        kim != null && kim.startsWith("fusen")));
                }
                if (unmapped > 0 && payload.isEmpty()) {
                    List<String> keys = new ArrayList<>();
                    rows.get(0).fieldNames().forEachRemaining(keys::add);
                    log.warn("torikumi {}/{} {}일차: {}행을 받았지만 대전자 항목을 찾지 못했습니다. 실제 키: {}",
                        bashoId, div, day, unmapped, keys.stream().sorted().toList());
                }

                // 표에 없는 선수 번호를 먼저 만든다 — 없으면 대전이 화면에서 통째로 사라진다
                // 表にない力士番号を先に作る — なければ取組が画面から丸ごと消える
                Map<Long, Object[]> who = new LinkedHashMap<>();
                for (ObjectNode r : rows) {
                    for (String[] k : new String[][] {{"east_id", "eastShikona"}, {"west_id", "westShikona"}}) {
                        Long v = Values.asId(Fields.pick(r, k[0], false));
                        if (v != null) who.put(v, new Object[] {null, raw(r, k[1])});
                    }
                }
                List<Long> ids = new ArrayList<>();
                for (List<Object> p : payload) ids.add((Long) p.get(4));
                for (List<Object> p : payload) ids.add((Long) p.get(5));
                for (List<Object> p : payload) ids.add((Long) p.get(6));
                ensureRikishi(ids, who);
                kimariteStubs(payload);
                db.batch(IngestSql.UPSERT_TORIKUMI, payload);
                total += payload.size();
                log.info("torikumi {}/{} {}일차: {}건", bashoId, div, day, payload.size());
            }
        }
        log.info("torikumi {}: 합계 {}건", bashoId, total);
        return total;
    }

    /**
     * 산단메·조니단·조노구치 — 반즈케(성적)와, 그 응답의 15일 기록으로 만든 대전.
     * 날마다 기록이 늘고 번호를 지위 순서로 다시 매기므로 <b>지우고 다시 넣는다</b>.
     * <br>三段目・序二段・序ノ口 — 番付（成績）と、そのレスポンスの15日分の記録から作った取組。
     * 毎日記録が増え番号を地位順に振り直すので<b>消してから入れ直す</b>。
     */
    public int[] lower(String bashoId) {
        Map<String, JsonNode> cache = new LinkedHashMap<>();
        int nB = banzuke(bashoId, LOWER, cache);
        Map<String, List<ObjectNode>> rowsByDiv = new LinkedHashMap<>();
        for (String div : LOWER) {
            if (cache.containsKey(div)) rowsByDiv.put(div, Fields.rowsOf(cache.get(div)));
        }
        List<List<Object>> payload = LowerBouts.build(bashoId, rowsByDiv);
        db.execute(IngestSql.DELETE_TORIKUMI_LOWER, bashoId);
        if (!payload.isEmpty()) {
            List<Long> ids = new ArrayList<>();
            for (List<Object> p : payload) ids.add((Long) p.get(4));
            for (List<Object> p : payload) ids.add((Long) p.get(5));
            ensureRikishi(ids, Map.of());
            kimariteStubs(payload);
            db.batch(IngestSql.UPSERT_TORIKUMI, payload);
        }
        log.info("하위 단 {}: 반즈케 {}건 · 대전 {}건", bashoId, nB, payload.size());
        return new int[] {nB, payload.size()};
    }

    /** 용어집에 없는 결정수를 먼저 등록 (외래키 위반 방지) / 用語集にない決まり手を先に登録 */
    private void kimariteStubs(List<List<Object>> torikumiRows) {
        Set<String> codes = new TreeSet<>();
        for (List<Object> p : torikumiRows) if (p.get(7) != null) codes.add((String) p.get(7));
        List<List<Object>> rows = new ArrayList<>();
        for (String c : codes) rows.add(Arrays.asList(c, Values.title(c.replace("-", " "))));
        db.batch(IngestSql.UPSERT_KIMARITE_STUB, rows);
    }

    // ------------------------------------------------------------------
    //  작은 도구 / 小さな道具
    // ------------------------------------------------------------------

    /**
     * 승·패·휴. 따로 된 칸이 있으면 그것을, 없으면 record 를 읽는다.
     * <br>勝・敗・休。別々の欄があればそれを、なければ record を読む。
     */
    static long[] record(ObjectNode row) {
        Long w = Values.asInt(Fields.pick(row, "wins", false), null);
        Long l = Values.asInt(Fields.pick(row, "losses", false), null);
        Long a = Values.asInt(Fields.pick(row, "absences", false), 0L);
        if (w != null && l != null) return new long[] {w, l, a == null ? 0 : a};
        JsonNode rec = Fields.pick(row, "record", false);
        if (rec != null && rec.isObject()) {
            return new long[] {or0(Values.asInt(rec.get("wins"), 0L)), or0(Values.asInt(rec.get("losses"), 0L)),
                or0(Values.asInt(rec.get("absences"), 0L))};
        }
        if (rec != null && rec.isTextual()) {
            List<Long> nums = new ArrayList<>();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?U)\\d+").matcher(rec.asText());
            while (m.find()) nums.add(Long.parseLong(m.group()));
            if (nums.size() >= 2) return new long[] {nums.get(0), nums.get(1), nums.size() > 2 ? nums.get(2) : 0};
        }
        if (rec != null && rec.isArray()) {
            // 날별 결과 배열 ['win','loss','absent', …] / 日別の結果の配列
            long ww = 0, ll = 0, aa = 0;
            for (JsonNode x : rec) {
                String s = pyStr(x).toLowerCase(Locale.ROOT);
                if (s.startsWith("w") || s.startsWith("○") || s.startsWith("勝")) ww++;
                if (s.startsWith("l") || s.startsWith("●") || s.startsWith("負")) ll++;
                if (s.startsWith("a") || s.startsWith("k") || s.startsWith("休")) aa++;
            }
            return new long[] {ww, ll, aa};
        }
        return new long[] {0, 0, 0};
    }

    /**
     * 동인지 서인지. <b>반즈케에 적힌 지위를 가장 믿는다</b> — 응답의 east/west 배열 위치는 그보다 약한 근거다
     * (서쪽 선수가 east 배열에 담겨 온 대회가 실제로 있었다).
     * <br>東か西か。<b>番付に書かれた地位を最も信じる</b> — レスポンスの east/west 配列の位置はそれより弱い根拠
     * （西の力士が east 配列に入って来た場所が実際にあった）。
     */
    static Side sideOf(ObjectNode row, Rank rank) {
        String hint = textOrNull(row.get("_side"));
        if (hint != null && !hint.equals("E") && !hint.equals("W")) hint = null;
        if (hint != null && rank.side() != null && !hint.equals(rank.side().name())) {
            log.warn("동/서가 어긋남 / 東西が食い違い (rikishi={}, 지위={}): 배열은 {}, 지위는 {} — 지위를 따릅니다",
                or(raw(row, "rikishiID"), raw(row, "rikishi_id")), row.get("rank"), hint, rank.side());
        }
        return rank.side();
    }

    private static long or0(Long v) {
        return v == null ? 0 : v;
    }

    /** 파이썬 str(x) 흉내 (배열 안의 값) / Python の str(x) の真似 */
    private static String pyStr(JsonNode x) {
        if (x.isTextual()) return x.asText();
        if (x.isObject()) return "{" + x.toString();   // dict 는 '{' 로 시작 — 어느 것에도 안 걸린다 / どれにも当たらない
        if (x.isBoolean()) return x.asBoolean() ? "True" : "False";
        if (x.isNull()) return "None";
        return x.asText();
    }

    /**
     * 파이썬의 {@code a or b or c} — 처음으로 '참' 인 값, 없으면 마지막 값.
     * <br>Python の {@code a or b or c} — 最初に「真」の値、なければ最後の値。
     */
    static Object or(Object... vs) {
        for (Object v : vs) if (truthy(v)) return v;
        return vs.length == 0 ? null : vs[vs.length - 1];
    }

    /** 행의 키 하나를 Java 값으로 / 行のキー一つを Java の値に */
    private static Object raw(ObjectNode r, String key) {
        return Values.raw(r.get(key));
    }

    /** 파이썬의 참/거짓 (None·""·0·False 는 거짓) / Python の真偽（None・""・0・False は偽） */
    static boolean truthy(Object v) {
        if (v == null) return false;
        if (v instanceof String s) return !s.isEmpty();
        if (v instanceof Boolean b) return b;
        if (v instanceof Number n) return n.doubleValue() != 0;
        return true;
    }

    /** 파이썬의 str(name or "") / Python の str(name or "") */
    private static String pyStrOrEmpty(Object v) {
        return truthy(v) ? String.valueOf(v) : "";
    }

    private static String textOrNull(JsonNode v) {
        Object o = Values.raw(v);
        return o == null ? null : String.valueOf(o);
    }
}
