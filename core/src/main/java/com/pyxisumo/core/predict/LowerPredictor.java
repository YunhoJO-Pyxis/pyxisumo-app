package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * 마쿠시타 ~ 조노쿠치 예상 반즈케.
 * <br>幕下〜序ノ口の予想番付。
 *
 * <p>마쿠우치·쥬료는 PredictEngine 이 정하고, 여기서는 그 아래 전부를 정한다:
 * 세키토리로 올라가지 않은 사람 전원을 지난 10년 표('이 자리·이 성적이면 몇 칸 움직였나')로 줄 세우고,
 * 관례(카치코시는 내려가지 않는다 / 마케코시는 올라가지 않는다 — 조노쿠치는 제외)를 지키며 앉힌다.
 * 신입(마에즈모)과 반즈케 밖에서 돌아오는 사람은 직전 성적이 없어 예측하지 않는다.
 * <br>幕内・十両は PredictEngine が決め、ここではその下をすべて決める。関取に上がらなかった全員を
 * 過去10年の表で並べ、慣例（勝ち越しは下がらない／負け越しは上がらない — 序ノ口は除く）を守って席に着かせる。
 * 新弟子と番付外から戻る力士は前の成績がないので予想しない。
 *
 * <p>파이썬 원본: pyxisumo/predict_lower.py
 */
public final class LowerPredictor {

    private LowerPredictor() {}

    static final Set<Division> LOWER = Set.of(Division.Makushita, Division.Sandanme, Division.Jonidan, Division.Jonokuchi);
    static final int MAKUSHITA_SLOTS = 120;
    /** 전휴(0-0-7)는 따로 센다 / 全休（0-0-7）は別に数える */
    static final int ZENKYU = -9;

    private static final Map<Division, int[]> BANDS = new EnumMap<>(Division.class);
    private static final Map<Division, String> HEAD = new EnumMap<>(Division.class);

    static {
        BANDS.put(Division.Makushita, new int[]{5, 10, 15, 20, 25, 30, 35, 40, 45, 50, 55});
        int[] sd = new int[19];
        for (int i = 0; i < 19; i++) sd[i] = 5 + 5 * i;            // 5..95
        BANDS.put(Division.Sandanme, sd);
        int[] jd = new int[11];
        for (int i = 0; i < 11; i++) jd[i] = 10 + 10 * i;          // 10..110
        BANDS.put(Division.Jonidan, jd);
        BANDS.put(Division.Jonokuchi, new int[]{5, 10, 15, 20});
        HEAD.put(Division.Makushita, "s");
        HEAD.put(Division.Sandanme, "d");
        HEAD.put(Division.Jonidan, "n");
        HEAD.put(Division.Jonokuchi, "k");
    }

    /** 자리 띠 — 같은 단 안에서도 자리마다 움직임이 다르다 / 地位の帯 — 同じ段でも地位ごとに動きが違う */
    static String band(Rank r) {
        int n = r.num() == null ? 1 : r.num();
        Division d = r.division();
        if (d == Division.Makuuchi) return "J1";                   // 마쿠우치에서 바로 떨어지는 드문 경우 / 幕内から直接落ちるまれな場合
        if (d == Division.Juryo) return n <= 7 ? "J1" : n <= 11 ? "J8" : "J12";
        int[] edges = BANDS.get(d);
        if (edges == null) return d.name();
        for (int hi : edges) if (n <= hi) return HEAD.get(d) + hi;
        return HEAD.get(d) + "+";
    }

    /** 勝ち越し点 — 전휴는 따로 / 全休は別 */
    static int recordKey(int w, int l, int a) {
        if (w == 0 && l == 0 && a >= 7) return ZENKYU;
        return w - l - a;
    }

    /** 한 대회의 실제 명단에서 '위에서부터 몇 번째 칸' / 実際の名簿で「上から何番目」 */
    static final class Ladder {
        private final int[] values;

        Ladder(Collection<Rank> ranks) {
            values = ranks.stream().mapToInt(Rank::value).sorted().toArray();
        }

        int ord(Rank r) {
            return Py.bisectLeft(values, r.value());
        }
    }

    /** 두 대회가 연이은 것인가 (빠진 대회 하나는 건너뛴다) / 連続する場所か */
    static boolean consecutive(String a, String b) {
        int gap = (Integer.parseInt(b.substring(0, 4)) - Integer.parseInt(a.substring(0, 4))) * 12
            + Integer.parseInt(b.substring(4)) - Integer.parseInt(a.substring(4));
        return gap > 0 && gap <= 4;
    }

    /**
     * 연이은 대회 쌍마다 '세키토리가 아닌 자리로 간 사람' 의 움직임을 센다 (쥬료에서는 떨어진 사람만).
     * <br>連続する場所の組ごとに「関取ではない地位へ行った人」の動きを数える。
     */
    static LowerTable learn(Map<String, Map<Long, History.Entry>> by, List<String[]> pairs, int minCell, int calibrate) {
        Map<String, Map<Integer, List<Double>>> cells = new LinkedHashMap<>();
        Map<String, Ladder> ladders = new HashMap<>();
        int n = 0;
        for (String[] pr : pairs) {
            Map<Long, History.Entry> A = by.get(pr[0]), B = by.get(pr[1]);
            Ladder la = ladders.computeIfAbsent(pr[0], k -> new Ladder(A.values().stream().map(History.Entry::rank).toList()));
            Ladder lb = ladders.computeIfAbsent(pr[1], k -> new Ladder(B.values().stream().map(History.Entry::rank).toList()));
            for (Map.Entry<Long, History.Entry> e : A.entrySet()) {
                History.Entry nb = B.get(e.getKey());
                if (nb == null || !LOWER.contains(nb.rank().division())) continue;
                History.Entry v = e.getValue();
                cells.computeIfAbsent(band(v.rank()), g -> new LinkedHashMap<>())
                    .computeIfAbsent(recordKey(v.w(), v.l(), v.a()), k -> new ArrayList<>())
                    .add((double) (la.ord(v.rank()) - lb.ord(nb.rank())));
                n++;
            }
        }
        LowerTable tab = new LowerTable();
        tab.nMoves = n;
        tab.nPairs = pairs.size();
        if (!pairs.isEmpty()) {
            tab.spanFrom = pairs.get(0)[0];
            tab.spanTo = pairs.get(pairs.size() - 1)[1];
        }
        for (Map.Entry<String, Map<Integer, List<Double>>> e : cells.entrySet()) {
            Map<Integer, List<Double>> c = e.getValue();
            List<Integer> xs = c.entrySet().stream().filter(x -> x.getValue().size() >= minCell)
                .map(Map.Entry::getKey).sorted().toList();
            if (xs.size() < 2) continue;
            List<Double> ys = xs.stream().map(k -> Py.median(c.get(k))).toList();
            List<Double> fit = Py.isotonic(ys, xs.stream().map(k -> (double) c.get(k).size()).toList());
            TreeMap<Integer, Double> row = new TreeMap<>(), sp = new TreeMap<>();
            for (int i = 0; i < xs.size(); i++) {
                int k = xs.get(i);
                double m = fit.get(i);
                row.put(k, m);
                List<Double> ds = c.get(k);
                long hit = ds.stream().filter(d -> Math.abs(d - m) <= 2).count();
                sp.put(k, (double) hit / ds.size());
            }
            tab.table.put(e.getKey(), row);
            tab.spread.put(e.getKey(), sp);
        }
        if (calibrate > 0 && !pairs.isEmpty()) {
            calibrate(tab, by, pairs.subList(Math.max(0, pairs.size() - calibrate), pairs.size()));
        }
        return tab;
    }

    /**
     * 최근 대회 쌍을 실제로 예측해 보고, 날 확신도 구간마다 실제 ±1매 적중률을 잰다.
     * (칸 안의 흩어짐만 보면 앞뒤 사람의 움직임이 겹쳐 밀리는 몫이 빠져 실제보다 자신만만하다)
     * <br>最近の場所の組を実際に予想し、生の確信度の区間ごとに実際の±1枚的中率を測る。
     */
    static void calibrate(LowerTable tab, Map<String, Map<Long, History.Entry>> by, List<String[]> pairs) {
        Map<Division, Map<Integer, int[]>> hits = new LinkedHashMap<>();
        for (String[] pr : pairs) {
            Map<Long, History.Entry> A = by.get(pr[0]), B = by.get(pr[1]);
            List<RikishiResult> res = new ArrayList<>();
            A.forEach((rid, v) -> res.add(RikishiResult.simple(rid, v.rank(), v.w(), v.l(), v.a(), false)));
            Set<Long> upper = new java.util.HashSet<>();
            B.forEach((rid, v) -> { if (v.rank().division().isSekitori()) upper.add(rid); });
            for (Prediction p : predictLower(res, upper, tab, null)) {
                History.Entry act = B.get(p.rikishiId());
                if (act == null) continue;
                Rank a = act.rank(), r = p.rank();
                History.Entry src = A.get(p.rikishiId());
                double raw = tab.rawConfidence(band(p.prevRank()), recordKey(src.w(), src.l(), src.a()));
                int ao = (a.num() == null ? 1 : a.num()) * 2 + (a.side() == Side.W ? 1 : 0);
                int po = (r.num() == null ? 1 : r.num()) * 2 + (r.side() == Side.W ? 1 : 0);
                boolean ok = a.division() == r.division() && Math.abs(ao - po) <= 2;
                int[] cell = hits.computeIfAbsent(r.division(), d -> new HashMap<>())
                    .computeIfAbsent(Math.min(9, (int) (raw * 10)), k -> new int[2]);
                cell[0] += ok ? 1 : 0;
                cell[1]++;
            }
        }
        for (Map.Entry<Division, Map<Integer, int[]>> e : hits.entrySet()) {
            Map<Integer, int[]> cells = e.getValue();
            List<Integer> xs = cells.entrySet().stream().filter(x -> x.getValue()[1] >= 20)
                .map(Map.Entry::getKey).sorted().toList();
            if (xs.size() < 2) continue;
            List<Double> ys = xs.stream().map(k -> (double) cells.get(k)[0] / cells.get(k)[1]).toList();
            List<Double> fit = Py.isotonic(ys, xs.stream().map(k -> (double) cells.get(k)[1]).toList());
            List<double[]> steps = new ArrayList<>();
            for (int i = 0; i < xs.size(); i++) steps.add(new double[]{xs.get(i) / 10.0, Py.round(fit.get(i), 3)});
            tab.calib.put(e.getKey().name(), steps);
        }
    }

    /**
     * banzuke_entry 행들(전 단, 지난 N년)로 표를 만든다. 조니단까지 받아 둔 대회만 쓴다. 자료가 없으면 null.
     * <br>banzuke_entry の行（全段、過去N年）で表を作る。序二段まである場所だけ使う。資料がなければ null。
     */
    public static LowerTable buildFromRows(Iterable<EntryRow> rows, int minJonidan) {
        Map<String, Map<Long, History.Entry>> by = History.byBasho(rows);
        List<String> ids = by.entrySet().stream()
            .filter(e -> e.getValue().values().stream().filter(v -> v.rank().division() == Division.Jonidan).count() >= minJonidan)
            .map(Map.Entry::getKey).sorted().toList();
        List<String[]> pairs = new ArrayList<>();
        for (int i = 0; i + 1 < ids.size(); i++) {
            if (consecutive(ids.get(i), ids.get(i + 1))) pairs.add(new String[]{ids.get(i), ids.get(i + 1)});
        }
        if (pairs.isEmpty()) return null;
        return learn(by, pairs, 3, 8);
    }

    public static LowerTable buildFromRows(Iterable<EntryRow> rows) {
        return buildFromRows(rows, 100);
    }

    private record LCand(double score, int ord, RikishiResult r, String g, int k) {}

    /**
     * PredictEngine 이 세키토리로 정한 사람(upperIds)을 뺀 나머지를 앉힌다.
     * results 는 근거 대회 전원 (마쿠우치 ~ 조노쿠치). sizes 는 다음 대회의 단별 인원 (없으면 마쿠시타 120,
     * 산단메·조니단은 근거 대회 인원, 조노쿠치는 남는 사람 전부).
     * <br>PredictEngine が関取に決めた人（upperIds）を除いた残りを席に着かせる。
     */
    public static List<Prediction> predictLower(List<RikishiResult> results, Set<Long> upperIds, LowerTable table,
                                                Map<Division, Integer> sizes) {
        Ladder lad = new Ladder(results.stream().map(RikishiResult::rank).toList());
        Map<Division, Integer> count = new EnumMap<>(Division.class);
        for (RikishiResult r : results) count.merge(r.rank().division(), 1, Integer::sum);
        Map<Division, Integer> sz = sizes == null ? Map.of() : sizes;
        List<LCand> cands = new ArrayList<>();
        for (RikishiResult r : results) {
            if (r.retired() || upperIds.contains(r.rikishiId())) continue;
            String g = band(r.rank());
            int k = recordKey(r.wins(), r.losses(), r.absences());
            int o = lad.ord(r.rank());
            cands.add(new LCand(o - table.delta(g, k), o, r, g, k));
        }
        cands.sort((a, b) -> {
            int x = Py.cmp(a.score(), b.score());
            return x != 0 ? x : Integer.compare(a.ord(), b.ord());
        });

        List<Rank> slots = new ArrayList<>(PredictEngine.slots(Division.Makushita, RankKind.Numbered,
            sz.getOrDefault(Division.Makushita, MAKUSHITA_SLOTS)));
        for (Division d : List.of(Division.Sandanme, Division.Jonidan)) {
            slots.addAll(PredictEngine.slots(d, RankKind.Numbered, sz.getOrDefault(d, count.getOrDefault(d, 0))));
        }
        int rest = Math.max(0, cands.size() - slots.size());
        slots.addAll(PredictEngine.slots(Division.Jonokuchi, RankKind.Numbered, rest));

        Map<Long, String> basis = new HashMap<>();
        List<Prediction> out = new ArrayList<>();
        List<LCand> remaining = new ArrayList<>(cands);
        for (Rank slot : slots) {
            if (remaining.isEmpty()) break;
            int sv = slot.value();
            LCand pick = null;
            // 1) 이 자리를 놓치면 내려가게 되는 카치코시를 먼저 / この席を逃すと下がる勝ち越しを先に
            for (LCand c : remaining) {
                RikishiResult r = c.r();
                if (r.net() > 0 && LOWER.contains(r.rank().division()) && sv >= r.rank().value()) {
                    pick = c;
                    if (c != remaining.get(0)) basis.put(r.rikishiId(), "kachikoshi_hold");
                    break;
                }
            }
            // 2) 점수가 가장 좋은 사람 — 마케코시는 직전보다 올리지 않는다 (조노쿠치 제외)
            //    点数が最も良い人 — 負け越しは前より上げない（序ノ口は除く）
            if (pick == null) {
                for (LCand c : remaining) {
                    RikishiResult r = c.r();
                    Division d = r.rank().division();
                    if (r.net() < 0 && (d == Division.Makushita || d == Division.Sandanme || d == Division.Jonidan)
                        && sv < r.rank().value()) {
                        basis.put(r.rikishiId(), "makekoshi_no_rise");
                        continue;
                    }
                    pick = c;
                    break;
                }
            }
            if (pick == null) pick = remaining.get(0);
            remaining.remove(pick);
            RikishiResult r = pick.r();
            String b = basis.getOrDefault(r.rikishiId(), "history_table");
            if (r.rank().division().isSekitori()) b = "juryo_demotion";
            double conf = Py.round(Math.max(0.05, Math.min(0.95, table.confidence(pick.g(), pick.k(), slot.division().name()))), 2);
            out.add(new Prediction(r.rikishiId(), slot, conf, b, r.rank(), null, null));
        }
        return out;
    }
}
