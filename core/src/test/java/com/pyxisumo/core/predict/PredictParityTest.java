package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 파이썬 예측 엔진과 결과가 한 자리까지 같은지 — 실제 반즈케(2000~2026)로 확인한다.
 * <br>Python の予想エンジンと結果が一桁まで同じか — 実際の番付（2000〜2026）で確認する。
 *
 * <p>기대값(expected_*.tsv)은 파이썬판 순수 함수(predict_banzuke · history · predict_lower · evaluate)로 만들었다.
 * 입력은 DB 의 banzuke_entry 와 같은 모양의 행(entries.tsv.gz)이다.
 * <br>期待値は Python 版の純粋関数で作った。入力は DB の banzuke_entry と同じ形の行。
 *
 * <p>각 줄: 선수, 단, 지위, 매수, 동서, 확신도, 근거, 칸 — 순서까지 같아야 한다.
 * <br>各行: 力士、段、地位、枚数、東西、確信度、根拠、マス — 順番まで同じであること。
 */
class PredictParityTest {

    private static List<EntryRow> entries;
    private static Map<Long, String> retired;
    private static Map<String, Set<Long>> yusho;

    private static BufferedReader open(String name) throws IOException {
        InputStream in = PredictParityTest.class.getResourceAsStream("/predict/" + name);
        assertNotNull(in, name);
        if (name.endsWith(".gz")) in = new GZIPInputStream(in);
        return new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
    }

    private static Integer intOrNull(String s) {
        return s.isEmpty() ? null : Integer.valueOf(s);
    }

    private static synchronized void load() throws IOException {
        if (entries != null) return;
        List<EntryRow> rows = new ArrayList<>();
        try (BufferedReader r = open("entries.tsv.gz")) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] f = line.split("\t", -1);
                rows.add(new EntryRow(f[0], Long.parseLong(f[1]), f[2], f[3], intOrNull(f[4]), f[5],
                    Integer.parseInt(f[6]), Integer.parseInt(f[7]), Integer.parseInt(f[8])));
            }
        }
        Map<Long, String> ret = new HashMap<>();
        try (BufferedReader r = open("retired.tsv")) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] f = line.split("\t");
                ret.put(Long.parseLong(f[0]), f[1]);
            }
        }
        Map<String, Set<Long>> ys = new HashMap<>();
        try (BufferedReader r = open("yusho.tsv")) {
            for (String line; (line = r.readLine()) != null; ) {
                String[] f = line.split("\t");
                ys.computeIfAbsent(f[0], k -> new HashSet<>()).add(Long.parseLong(f[1]));
            }
        }
        entries = rows;
        retired = ret;
        yusho = ys;
    }

    private static boolean isRetired(long id, String b0) {
        String rb = retired.get(id);
        return rb != null && rb.compareTo(b0) <= 0;
    }

    private static Rank rank(EntryRow e) {
        return new Rank(Division.valueOf(e.division()), RankKind.valueOf(e.kind()),
            e.num() == null || e.num() == 0 ? 1 : e.num(), "W".equals(e.side()) ? Side.W : Side.E);
    }

    /** run_predict 의 FETCH_RESULTS_SQL + build_results 와 같은 입력 / 同じ入力 */
    static List<RikishiResult> results(String b0) {
        String b1 = BashoIds.prev(b0, 1), b2 = BashoIds.prev(b0, 2);
        Map<Long, EntryRow> p1 = new HashMap<>(), p2 = new HashMap<>();
        List<EntryRow> cur = new ArrayList<>();
        for (EntryRow e : entries) {
            if (e.bashoId().equals(b1)) p1.put(e.rikishiId(), e);
            else if (e.bashoId().equals(b2)) p2.put(e.rikishiId(), e);
            else if (e.bashoId().equals(b0) && Set.of("Makuuchi", "Juryo", "Makushita").contains(e.division())) cur.add(e);
        }
        cur.sort((a, b) -> Long.compare(a.rikishiId(), b.rikishiId()));
        Set<String> sanyaku = Set.of("Yokozuna", "Ozeki", "Sekiwake", "Komusubi");
        List<RikishiResult> out = new ArrayList<>();
        for (EntryRow e : cur) {
            EntryRow a1 = p1.get(e.rikishiId()), a2 = p2.get(e.rikishiId());
            RikishiResult.OzekiState st = RikishiResult.OzekiState.NORMAL;
            if (e.kind().equals("Ozeki") && a1 != null && a1.kind().equals("Ozeki") && a1.wins() - a1.losses() - a1.absences() < 0) {
                st = RikishiResult.OzekiState.KADOBAN;
            } else if (e.kind().equals("Sekiwake") && a1 != null && a1.kind().equals("Ozeki")) {
                st = RikishiResult.OzekiState.RETURNING;
            }
            int wins3 = e.wins() + (a1 == null ? 0 : a1.wins()) + (a2 == null ? 0 : a2.wins());
            boolean s3 = sanyaku.contains(e.kind()) && a1 != null && sanyaku.contains(a1.kind()) && a2 != null && sanyaku.contains(a2.kind());
            boolean ys = yusho.getOrDefault(b0, Set.of()).contains(e.rikishiId());
            out.add(new RikishiResult(e.rikishiId(), rank(e), e.wins(), e.losses(), e.absences(), st, wins3, s3, ys,
                isRetired(e.rikishiId(), b0)));
        }
        return out;
    }

    @ParameterizedTest
    @ValueSource(strings = {"202611", "202609", "202407", "202101", "201807", "201203"})
    void sameAsPython(String src) throws IOException {
        load();
        PredictParams params = PredictParams.defaults();
        String lo = (Integer.parseInt(src.substring(0, 4)) - params.historyYears()) + src.substring(4);
        List<EntryRow> window = new ArrayList<>(), hist = new ArrayList<>();
        for (EntryRow e : entries) {
            if (e.bashoId().compareTo(lo) < 0 || e.bashoId().compareTo(src) > 0) continue;
            window.add(e);
            if (Set.of("Makuuchi", "Juryo", "Makushita", "Sandanme").contains(e.division())) hist.add(e);
        }
        MoveTable table = History.buildFromRows(hist, params.historyBlend());
        if (table != null) params = params.withModelVersion("v2.1-history" + params.historyYears() + "y");
        List<Prediction> preds = PredictEngine.predictBanzuke(results(src), params, table);

        LowerTable lt = LowerPredictor.buildFromRows(window);
        List<Prediction> low = List.of();
        if (lt != null) {
            List<RikishiResult> every = new ArrayList<>();
            for (EntryRow e : entries) {
                if (!e.bashoId().equals(src) || e.division().equals("Banzukegai")) continue;
                every.add(RikishiResult.simple(e.rikishiId(), rank(e), e.wins(), e.losses(), e.absences(), isRetired(e.rikishiId(), src)));
            }
            Set<Long> up = new HashSet<>();
            for (Prediction p : preds) up.add(p.rikishiId());
            low = LowerPredictor.predictLower(every, up, lt, null);
        }

        // 기대값 읽기 / 期待値を読む
        List<String> expected = new ArrayList<>();
        Map<String, String> meta = new LinkedHashMap<>();
        List<String> tables = new ArrayList<>(), calibs = new ArrayList<>();
        try (BufferedReader r = open("expected_" + src + ".tsv")) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("#table\t")) tables.add(line.substring(7));
                else if (line.startsWith("#calib\t")) calibs.add(line.substring(7));
                else if (line.startsWith("#")) meta.put(line.substring(1, line.indexOf('\t')), line.substring(line.indexOf('\t') + 1));
                else expected.add(line);
            }
        }
        assertEquals(meta.get("model"), params.modelVersion());

        // 지난 10년 표 / 過去10年の表
        if (table != null) {
            List<String> got = new ArrayList<>();
            for (String g : table.groups().stream().sorted().toList()) {
                StringBuilder sb = new StringBuilder(g).append('\t');
                List<String> cells = new ArrayList<>();
                table.row(g).forEach((k, v) -> cells.add(k + ":" + pyFloat(v)));
                got.add(sb.append(String.join(" ", cells)).toString());
            }
            assertEquals(tables, got, "history table");
            assertTrue(meta.get("history").contains("\"n_moves\": " + table.nMoves() + ","), "n_moves " + table.nMoves());
        }
        if (lt != null) {
            List<String> got = new ArrayList<>();
            for (String d : lt.calibration().keySet().stream().sorted().toList()) {
                List<String> cells = new ArrayList<>();
                for (double[] s : lt.calibration().get(d)) cells.add(pyFloat(s[0]) + ":" + pyFloat(s[1]));
                got.add(d + "\t" + String.join(" ", cells));
            }
            assertEquals(calibs, got, "lower calibration");
            assertTrue(meta.get("lower").contains("\"n_moves\": " + lt.nMoves() + ","), "lower n_moves " + lt.nMoves());
        }

        List<String> actual = new ArrayList<>();
        for (Prediction p : preds) actual.add(line(p));
        for (Prediction p : low) actual.add(line(p));
        assertEquals(expected.size(), actual.size(), "count");
        for (int i = 0; i < expected.size(); i++) assertEquals(expected.get(i), actual.get(i), "line " + i);

        // 적중률 (실제 반즈케가 있을 때) / 的中率（実際の番付があるとき）
        String acc = meta.get("accuracy");
        if (acc != null) {
            String tgt = BashoIds.next(src);
            Map<Long, Rank> real = new HashMap<>();
            for (EntryRow e : entries) {
                if (e.bashoId().equals(tgt) && (e.division().equals("Makuuchi") || e.division().equals("Juryo"))) real.put(e.rikishiId(), rank(e));
            }
            List<Prediction> sek = preds.stream().filter(p -> p.rank().division().isSekitori()).toList();
            PredictEngine.Accuracy a = PredictEngine.evaluate(sek, real);
            assertEquals(acc, a.nRikishi() + "\t" + pyFloat(a.exactRate()) + "\t" + pyFloat(a.within1Rate()) + "\t"
                + pyFloat(a.maeRanks()) + "\t" + pyFloat(a.divisionCorrect()));
        }
    }

    private static String line(Prediction p) {
        return p.rikishiId() + "\t" + p.rank().division() + "\t" + p.rank().kind() + "\t" + p.rank().num() + "\t"
            + p.rank().side() + "\t" + pyFloat(p.confidence()) + "\t" + p.basis() + "\t"
            + (p.newIndex() == null ? "" : p.newIndex());
    }

    /** 파이썬 repr(float) 과 같은 글자 (짧은 표기) / Python の repr(float) と同じ文字 */
    static String pyFloat(double v) {
        String s = Double.toString(v);
        if (s.contains("E")) return s;     // 이 검사에서는 나오지 않는다 / この検査では出ない
        return s;
    }
}
