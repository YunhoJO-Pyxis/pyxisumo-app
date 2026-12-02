package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 과거 반즈케에서 '이 자리에서 이 성적이면 다음에 몇 칸 움직였나' 를 배운다.
 * <br>過去の番付から「この地位でこの成績なら次に何マス動いたか」を学ぶ。
 *
 * <p>목안 '1점 = 1매' 는 곧지만 실제 편성은 자리마다 다르다 (마쿠우치 아래쪽 마케코시는 크게 떨어지고,
 * 쥬료 위쪽 카치코시는 한두 점으로 마쿠우치에 오른다). 그래서 자리 무리 × 勝ち越し点 마다
 * 지난 10년 동안 실제로 움직인 칸 수의 가운데값을 표로 만든다.
 * <br>目安「1点 = 1枚」は単純だが、実際の編成は地位ごとに違う。そこで地位グループ × 勝ち越し点ごとに
 * 過去10年に実際に動いたマス数の中央値を表にする。
 *
 * <p>좌표: 한 대회의 반즈케를 위에서부터 한 줄로 세운 순서(칸). 1매 = 2칸. 움직임 = 전 칸 − 다음 칸 (양수 = 올라감).
 * <br>座標: 番付を上から一列に並べた順番（マス）。1枚 = 2マス。動き = 前のマス − 次のマス（正 = 上昇）。
 *
 * <p>파이썬 원본: pyxisumo/history.py
 */
public final class History {

    private History() {}

    static final int MAKUSHITA_SIZE = 120;

    /** 자리 무리 / 地位グループ */
    static String groupOf(Rank r) {
        int n = r.num() == null ? 1 : r.num();
        switch (r.division()) {
            case Makuuchi -> {
                if (r.kind().isSanyaku()) return r.kind().name().substring(0, 1);   // Y O S K
                return n <= 3 ? "M1" : n <= 6 ? "M4" : n <= 9 ? "M7" : n <= 12 ? "M10" : "M13";
            }
            case Juryo -> {
                return n <= 3 ? "J1" : n <= 7 ? "J4" : n <= 11 ? "J8" : "J12";
            }
            case Makushita -> {
                return n <= 5 ? "s1" : n <= 10 ? "s6" : "s11";
            }
            default -> {
                return "low";
            }
        }
    }

    /**
     * 한 대회의 '위에서부터 몇 번째 칸'. 마쿠우치·쥬료는 실제 명단 순서 (산야쿠 인원이 대회마다 달라서),
     * 그 아래는 관취 수 뒤에 매수로 잇는다.
     * <br>場所の「上から何番目のマス」。幕内・十両は実際の名簿の順、それより下は関取の数の後ろに枚数でつなぐ。
     */
    static final class Ladder {
        private final int[] values;
        private final int nSekitori;

        Ladder(Collection<Rank> ranks) {
            values = ranks.stream().filter(r -> r.division().isSekitori()).mapToInt(Rank::value).sorted().toArray();
            nSekitori = values.length;
        }

        double ord(Rank r) {
            if (r.division().isSekitori()) return Py.bisectLeft(values, r.value());
            int side = r.side() == Side.E ? 0 : 1;
            int n = (r.num() == null ? 1 : r.num()) - 1;
            if (r.division() == Division.Makushita) return nSekitori + n * 2 + side;
            return nSekitori + MAKUSHITA_SIZE + n * 2 + side;
        }
    }

    /** 한 사람의 움직임 / 一人の動き */
    record Move(String group, int net, double delta, Division division, int num, int wins, int lost,
                Division nextDivision, RankKind kind, RankKind nextKind) {}

    /** 한 대회의 한 사람: 지위·승·패·휴 / 場所の一人: 地位・勝・敗・休 */
    record Entry(Rank rank, int w, int l, int a) {}

    /** 두 대회 사이의 움직임 (요코즈나·오제키는 규정으로 정해지므로 세지 않는다) / 二場所間の動き */
    static List<Move> movesBetween(Map<Long, Entry> prev, Map<Long, Rank> next, Ladder pl, Ladder nl) {
        List<Move> out = new ArrayList<>();
        for (Map.Entry<Long, Entry> e : prev.entrySet()) {
            Entry v = e.getValue();
            Rank rk = v.rank();
            if (rk.kind() == RankKind.Yokozuna || rk.kind() == RankKind.Ozeki) continue;
            Rank nr = next.get(e.getKey());
            if (nr == null) continue;
            out.add(new Move(groupOf(rk), v.w() - v.l() - v.a(), pl.ord(rk) - nl.ord(nr), rk.division(),
                rk.num() == null ? 1 : rk.num(), v.w(), v.l() + v.a(), nr.division(), rk.kind(), nr.kind()));
        }
        return out;
    }

    /**
     * 움직임 목록으로 표를 만든다. 칸마다 가운데값 (은퇴 직전 대패 같은 몇 사람이 평균을 끌지 않게),
     * 표본이 minCell 보다 적은 칸은 비우고, 무리 전체가 minGroup 보다 적으면 그 무리는 표를 만들지 않는다.
     * <br>動きの一覧で表を作る。マスごとに中央値、標本が minCell 未満のマスは空け、グループ全体が minGroup 未満なら表を作らない。
     */
    static MoveTable learn(List<Move> moves, int nPairs, String from, String to, int minGroup, int minCell) {
        Map<String, Map<Integer, List<Double>>> by = new LinkedHashMap<>();
        for (Move m : moves) {
            by.computeIfAbsent(m.group(), g -> new LinkedHashMap<>()).computeIfAbsent(m.net(), n -> new ArrayList<>()).add(m.delta());
        }
        MoveTable tab = new MoveTable();
        tab.nMoves = moves.size();
        tab.nPairs = nPairs;
        tab.spanFrom = from;
        tab.spanTo = to;
        // 승강 비율 — 마쿠시타 15매목 이내 → 쥬료 승격, 쥬료 잔류 / 昇降の割合 — 幕下15枚目以内 → 十両昇進、十両残留
        for (Move m : moves) {
            String key;
            if (m.division() == Division.Makushita && m.num() <= 15) key = "Makushita|" + m.num() + "|" + m.wins();
            else if (m.division() == Division.Juryo) key = "Juryo|" + m.num() + "|" + m.wins() + "|" + m.lost();
            else continue;
            int[] cell = tab.rates.computeIfAbsent(key, k -> new int[2]);
            cell[1]++;
            if (m.nextDivision().isSekitori()) cell[0]++;
        }
        // 산야쿠 승진 비율 / 三役昇進の割合
        for (Move m : moves) {
            if (m.division() != Division.Makuuchi || (m.kind() != RankKind.Maegashira && m.kind() != RankKind.Komusubi)) continue;
            int num = m.kind() == RankKind.Maegashira ? m.num() : 1;
            int[] cell = tab.sanyaku.computeIfAbsent(m.kind().name() + "|" + num + "|" + m.wins(), k -> new int[3]);
            cell[2]++;
            RankKind nk = m.nextKind();
            if (nk == RankKind.Yokozuna || nk == RankKind.Ozeki || nk == RankKind.Sekiwake) cell[0]++;
            if (nk == RankKind.Yokozuna || nk == RankKind.Ozeki || nk == RankKind.Sekiwake || nk == RankKind.Komusubi) cell[1]++;
        }
        for (Map.Entry<String, Map<Integer, List<Double>>> e : by.entrySet()) {
            Map<Integer, List<Double>> cells = e.getValue();
            int total = cells.values().stream().mapToInt(List::size).sum();
            tab.counts.put(e.getKey(), total);
            if (total < minGroup) continue;
            List<Integer> xs = cells.entrySet().stream().filter(c -> c.getValue().size() >= minCell)
                .map(Map.Entry::getKey).sorted().toList();
            if (xs.size() < 2) continue;
            List<Double> ys = xs.stream().map(n -> Py.median(cells.get(n))).toList();
            List<Double> ws = xs.stream().map(n -> (double) cells.get(n).size()).toList();
            List<Double> fit = Py.isotonic(ys, ws);
            TreeMap<Integer, Double> row = new TreeMap<>();
            for (int k = 0; k < xs.size(); k++) row.put(xs.get(k), fit.get(k));
            tab.table.put(e.getKey(), row);
        }
        return tab;
    }

    /** 행을 대회별로 모은다 (뒤에 온 같은 사람이 앞을 덮는다 — 파이썬 dict 와 같다) / 行を場所別にまとめる */
    static Map<String, Map<Long, Entry>> byBasho(Iterable<EntryRow> rows) {
        Map<String, Map<Long, Entry>> by = new LinkedHashMap<>();
        for (EntryRow row : rows) {
            Rank rk = row.rank();
            if (rk == null) continue;                    // 이상한 지위는 건너뛴다 / おかしな地位は飛ばす
            by.computeIfAbsent(row.bashoId(), b -> new LinkedHashMap<>())
                .put(row.rikishiId(), new Entry(rk, row.wins(), row.losses(), row.absences()));
        }
        return by;
    }

    /**
     * banzuke_entry 행들(마쿠우치 ~ 산단메, 지난 N년)로 표를 만든다. 자료가 모자라면 null.
     * 연이은 두 대회가 둘 다 마쿠시타 명단을 갖고 있을 때만 쓴다 (없으면 떨어진 사람만 빠진 채 세어진다).
     * <br>banzuke_entry の行（幕内〜三段目、過去N年）で表を作る。足りなければ null。
     * 連続する二場所が両方とも幕下の名簿を持つときだけ使う。
     */
    public static MoveTable buildFromRows(Iterable<EntryRow> rows, int minMakushita, double blend) {
        Map<String, Map<Long, Entry>> by = byBasho(rows);
        List<String> ids = by.entrySet().stream()
            .filter(e -> e.getValue().values().stream().filter(v -> v.rank().division() == Division.Makushita).count() >= minMakushita)
            .map(Map.Entry::getKey).sorted().toList();
        if (ids.size() < 2) return null;
        Map<String, Ladder> ladders = new LinkedHashMap<>();
        for (String b : ids) ladders.put(b, new Ladder(by.get(b).values().stream().map(Entry::rank).toList()));
        List<Move> moves = new ArrayList<>();
        int pairs = 0;
        for (int k = 0; k + 1 < ids.size(); k++) {
            String a = ids.get(k), b = ids.get(k + 1);
            // 연이은 대회일 때만 (2020년 5월처럼 빠졌으면 건너뛴다) / 連続する場所のときだけ
            int gap = (Integer.parseInt(b.substring(0, 4)) - Integer.parseInt(a.substring(0, 4))) * 12
                + Integer.parseInt(b.substring(4)) - Integer.parseInt(a.substring(4));
            if (gap > 4) continue;
            Map<Long, Entry> top = new LinkedHashMap<>();
            by.get(a).forEach((rid, v) -> {
                Rank r = v.rank();
                if (r.division().isSekitori() || (r.division() == Division.Makushita && (r.num() == null ? 99 : r.num()) <= 15)) {
                    top.put(rid, v);
                }
            });
            Map<Long, Rank> where = new LinkedHashMap<>();
            by.get(b).forEach((rid, v) -> where.put(rid, v.rank()));
            moves.addAll(movesBetween(top, where, ladders.get(a), ladders.get(b)));
            pairs++;
        }
        if (pairs == 0) return null;
        MoveTable tab = learn(moves, pairs, ids.get(0), ids.get(ids.size() - 1), 40, 3);
        tab.blend = blend;
        tab.splitLinear = true;
        return tab;
    }

    /** 기본 설정 (마쿠시타 60명 이상인 대회만) / 既定の設定（幕下60人以上の場所だけ） */
    public static MoveTable buildFromRows(Iterable<EntryRow> rows, double blend) {
        return buildFromRows(rows, 60, blend);
    }
}
