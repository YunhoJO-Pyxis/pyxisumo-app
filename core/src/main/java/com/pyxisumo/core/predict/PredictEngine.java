package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Collections;

/**
 * 반즈케 예측 엔진 — 마쿠우치·쥬료 (5단계).
 * <br>番付予想エンジン — 幕内・十両（5段階）。
 *
 * <ol>
 *   <li>하드 제약: 요코즈나는 내려가지 않는다, 番付編成要領 8조(오제키 강등·복귀), 마쿠시타 15매목 이내 전승
 *       <br>ハード制約: 横綱は下がらない、番付編成要領第8条、幕下15枚目以内の全勝</li>
 *   <li>점수: 지난 10년 표 75% + 목안(1점 = 1매) 25% <br>点数: 過去10年の表 75% + 目安 25%</li>
 *   <li>산야쿠 확정 <br>三役の確定</li>
 *   <li>정원(마쿠우치 42 · 쥬료 28) 안에서 다시 줄 세우기 <br>定員の中で並べ直し</li>
 *   <li>동서 배치 — 관례(마케코시는 오르지 않고, 카치코시는 내려가지 않는다)를 지키며 위에서부터
 *       <br>東西の配置 — 慣例を守りながら上から</li>
 * </ol>
 *
 * <p>좌표: 마쿠우치 + 쥬료 + 마쿠시타를 직전 반즈케 순서로 한 줄로 세운다. 1칸 = 동 또는 서 하나, 1매 = 2칸.
 * <br>座標: 幕内 + 十両 + 幕下を前の番付の順に一列に並べる。1マス = 東か西ひとつ、1枚 = 2マス。
 *
 * <p>파이썬 원본: pyxisumo/predict.py — 결과가 한 자리까지 같아야 한다 (PredictParityTest 가 확인한다).
 * <br>Python 版: pyxisumo/predict.py — 結果が一桁まで同じであること（PredictParityTest が確認する）。
 */
public final class PredictEngine {

    private PredictEngine() {}

    static final int MAKUUCHI_CAP = 42;
    static final int JURYO_CAP = 28;
    static final int SEKIWAKE_MIN = 2;
    static final int KOMUSUBI_MIN = 2;

    /** 엔진 안에서만 쓰는 후보 (값이 바뀐다) / エンジン内だけで使う候補（値が変わる） */
    static final class Cand {
        final RikishiResult res;
        final int baseIndex;
        double score;
        RankKind lockedKind;
        String basis = "linear";
        boolean juryoPriority;
        double scoreLin;

        Cand(RikishiResult res, int baseIndex) {
            this.res = res;
            this.baseIndex = baseIndex;
        }
    }

    // ── PHASE 1 — 하드 제약 / ハード制約 ─────────────────────────────────
    static void applyHardRules(List<Cand> cands, PredictParams p) {
        for (Cand c : cands) {
            RikishiResult r = c.res;
            RankKind kind = r.rank().kind();
            // [확정] 요코즈나는 마케코시·전휴여도 내려가지 않는다 / [確定] 横綱は負け越し・全休でも下がらない
            if (kind == RankKind.Yokozuna) {
                c.lockedKind = RankKind.Yokozuna;
                c.basis = "yokozuna_lock";
                continue;
            }
            // [확정] 番付編成要領 8조 — 카도반에서 또 마케코시면 세키와케로 / [確定] 角番で再び負け越すと関脇へ
            if (kind == RankKind.Ozeki) {
                if (r.ozekiState() == RikishiResult.OzekiState.KADOBAN && !r.kachikoshi()) {
                    c.lockedKind = RankKind.Sekiwake;
                    c.basis = "ozeki_art8_demotion";
                } else {
                    c.lockedKind = RankKind.Ozeki;
                    c.basis = "ozeki_art8_hold";
                }
                continue;
            }
            // [확정] 오제키에서 내려온 직후 세키와케 10승 → 복귀 / [確定] 大関陥落直後の関脇で10勝 → 復帰
            if (r.ozekiState() == RikishiResult.OzekiState.RETURNING) {
                if (r.wins() >= p.ozekiReturnWins()) {
                    c.lockedKind = RankKind.Ozeki;
                    c.basis = "ozeki_art8_return";
                }
                continue;
            }
            // [내규] 마쿠시타 15매목 이내 전승 → 쥬료 승격 최우선 / [内規] 幕下15枚目以内の全勝 → 十両昇進を最優先
            if (r.rank().division() == Division.Makushita && r.numOr99() <= p.makushitaZenshoMaxRank()
                && r.wins() == 7 && r.losses() == 0) {
                c.juryoPriority = true;
                c.basis = "makushita15_zensho";
            }
        }
    }

    // ── PHASE 2 — 점수 / 点数 ───────────────────────────────────────────
    static double juryoFloorIndex() {
        return MAKUUCHI_CAP + JURYO_CAP - 1;
    }

    /** 마쿠시타 → 쥬료 승격 목안: 筆頭 4승 / 3매목 5승 / 5매목 6승 / 幕下 → 十両の昇進目安 */
    static boolean makushitaPromotable(RikishiResult r, PredictParams p) {
        int n = r.numOr99();
        if (n <= p.makushitaZenshoMaxRank() && r.wins() == 7 && r.losses() == 0) return true;
        for (int[] g : p.makushitaPromoGates()) {
            if (n <= g[0] && r.wins() >= g[1]) return true;
        }
        return false;
    }

    private static double linearScore(Cand c, PredictParams p) {
        RikishiResult r = c.res;
        int net = r.net();
        double coef = r.rank().division() == Division.Makushita ? p.coefMakushitaPromo() : p.coef(r.rank().division());
        double deltaMaisu = coef * net;
        if (net <= p.heavyLossThreshold()) {
            int over = net - p.heavyLossThreshold();        // 음수 / 負
            deltaMaisu = coef * (p.heavyLossThreshold() + over * p.heavyLossDamping());
        } else if (net >= p.bigWinThreshold()) {
            int over = net - p.bigWinThreshold();           // 양수 / 正
            deltaMaisu = coef * (p.bigWinThreshold() + over * p.bigWinDamping());
        }
        double score = c.baseIndex - deltaMaisu * 2.0;
        if (r.fullKyujo()) score += p.fullKyujoPenalty() * 2.0;
        return clamp(c, score, p);
    }

    /** 마쿠시타 쪽 위·아래 제한 / 幕下側の上下の制限 */
    private static double clamp(Cand c, double score, PredictParams p) {
        RikishiResult r = c.res;
        if (c.juryoPriority) {
            score = Math.min(score, juryoFloorIndex() - 1.5);
        } else if (r.rank().division() == Division.Makushita && !makushitaPromotable(r, p)) {
            // 승격 목안을 못 넘긴 마쿠시타는 쥬료 아래로 / 目安に届かない幕下は十両より下
            score = Math.max(score, juryoFloorIndex() + 1.0);
        }
        if (r.rank().division() == Division.Makushita && p.makushitaTopJuryo() > 0) {
            // 새로 올라오는 마쿠시타는 쥬료 N매목보다 위로 가지 않는다 / 新十両は十両N枚目より上に行かない
            score = Math.max(score, (double) (MAKUUCHI_CAP + 2 * (p.makushitaTopJuryo() - 1)));
        }
        return score;
    }

    static void score(List<Cand> cands, PredictParams p, MoveTable table) {
        // 누가 어느 단에 드는지는 목안 점수로 가른다 — 먼저 계산해 둔다 / 段の振り分けは目安の点で — 先に計算する
        for (Cand c : cands) {
            c.score = linearScore(c, p);
            c.scoreLin = c.score;
        }
        if (table == null) return;
        for (Cand c : cands) {
            RikishiResult r = c.res;
            int net = r.net();
            Double learned = table.delta(History.groupOf(r.rank()), net);
            if (learned == null) continue;                  // 표가 없는 무리는 목안 그대로 / 表のないグループは目安のまま
            double blend = table.blend;
            if (blend < 1.0) {
                double lin = r.rank().division() != Division.Makushita
                    ? 2.0 * p.coef(r.rank().division()) * net
                    : 2.0 * p.coefMakushitaPromo() * net;
                learned = blend * learned + (1.0 - blend) * lin;
            }
            c.score = clamp(c, c.baseIndex - learned, p);
        }
    }

    // ── PHASE 3 — 산야쿠 / 三役 ─────────────────────────────────────────
    private static final Map<RankKind, Integer> KIND_ORDER = Map.of(
        RankKind.Yokozuna, 0, RankKind.Ozeki, 1, RankKind.Sekiwake, 2, RankKind.Komusubi, 3, RankKind.Maegashira, 4);

    /** 마케코시 선수를 이 산야쿠 지위에 두면 직전보다 올라가는가 / 負け越し力士をこの地位に置くと前より上がるか */
    static boolean wouldRise(Cand c, RankKind kind) {
        RikishiResult r = c.res;
        if (r.net() >= 0) return false;
        if (r.rank().division() != Division.Makuuchi) return true;
        return KIND_ORDER.get(kind) < KIND_ORDER.getOrDefault(r.rank().kind(), 9);
    }

    /** 빈 산야쿠 후보로서 '지난 10년 실제 승진 비율'. null = 표 없음, 0 = 후보 아님 / 空き三役の候補としての実際の昇進割合 */
    static Double fillRate(Cand c, RankKind target, MoveTable table) {
        if (table == null) return null;
        RikishiResult r = c.res;
        RankKind k = r.rank().kind();
        if (r.rank().division() != Division.Makuuchi) return 0.0;
        int num = r.rank().num() == null ? 1 : r.rank().num();
        return switch (k) {
            case Komusubi -> target == RankKind.Sekiwake ? table.sanyakuRate("Komusubi", 1, r.wins(), target.name()) : 1.0;
            case Maegashira -> table.sanyakuRate("Maegashira", num, r.wins(), target.name());
            case Sekiwake -> r.kachikoshi() ? 1.0 : 0.0;     // 6승 이하 세키와케는 남지 않는다 / 6勝以下の関脇は残らない
            default -> 0.0;
        };
    }

    /** 빈자리를 채울 순서 / 空席を埋める順番 */
    static List<Cand> fillOrder(List<Cand> pool, RankKind target, PredictParams p, MoveTable table) {
        if (!(p.sanyakuFillByHistory() && table != null && !table.sanyaku.isEmpty())) return pool;
        // 세키와케: 실제로 오른 비율이 높은 사람부터 / 코무스비: 점수 순 그대로 (과거 검증으로 골랐다)
        // 関脇: 実際に上がった割合の高い順 / 小結: 点数順のまま（過去の検証で選んだ）
        List<Cand> cs = new ArrayList<>(pool);
        List<Double> rates = new ArrayList<>();
        for (Cand c : cs) {
            Double v = fillRate(c, target, table);
            rates.add(v == null ? 0.0 : v);
        }
        List<Cand> yes = new ArrayList<>(), no = new ArrayList<>();
        List<Integer> idx = new ArrayList<>();
        for (int k = 0; k < cs.size(); k++) idx.add(k);
        if (target == RankKind.Sekiwake) {
            idx.sort((a, b) -> {
                int x = Py.cmp(-rates.get(a), -rates.get(b));
                return x != 0 ? x : Py.cmp(cs.get(a).score, cs.get(b).score);
            });
        }
        for (int k : idx) if (rates.get(k) > 0) yes.add(cs.get(k));
        for (int k = 0; k < cs.size(); k++) if (rates.get(k) <= 0) no.add(cs.get(k));
        yes.addAll(no);
        return yes;
    }

    private static boolean has(List<Cand> list, Cand c) {
        for (Cand x : list) if (x == c) return true;
        return false;
    }

    private static List<Cand> notRising(List<Cand> fill, RankKind kind) {
        List<Cand> out = new ArrayList<>();
        for (Cand c : fill) if (!wouldRise(c, kind)) out.add(c);
        for (Cand c : fill) if (wouldRise(c, kind)) out.add(c);
        return out;
    }

    private static final Comparator<Cand> BY_SCORE = (a, b) -> Py.cmp(a.score, b.score);

    static List<Cand> assignSanyaku(List<Cand> cands, PredictParams p, MoveTable table) {
        List<Cand> byScore = new ArrayList<>(cands);
        byScore.sort(BY_SCORE);

        List<Cand> yokozuna = new ArrayList<>(), ozeki = new ArrayList<>();
        for (Cand c : byScore) if (c.lockedKind == RankKind.Yokozuna) yokozuna.add(c);
        for (Cand c : byScore) if (c.lockedKind == RankKind.Ozeki) ozeki.add(c);

        // 오제키 승진 신호 (경험칙: 3대회 33승, 우승이 있으면 32승) / 大関昇進の目安（3場所33勝、優勝があれば32勝）
        for (Cand c : byScore) {
            if (c.lockedKind != null || has(ozeki, c)) continue;
            RikishiResult r = c.res;
            if (r.rank().kind() != RankKind.Sekiwake && r.rank().kind() != RankKind.Komusubi) continue;
            if (!r.sanyaku3All() || r.sanyaku3Wins() == null) continue;
            int threshold = r.yusho() ? p.ozekiPromoWinsWithYusho() : p.ozekiPromoWins3basho();
            if (r.sanyaku3Wins() >= threshold && r.kachikoshi()) {
                c.lockedKind = RankKind.Ozeki;
                c.basis = "ozeki_promotion_signal";
                ozeki.add(c);
            }
        }

        Set<Cand> locked = Collections.newSetFromMap(new IdentityHashMap<>());
        locked.addAll(yokozuna);
        locked.addAll(ozeki);
        List<Cand> rest = new ArrayList<>();
        for (Cand c : byScore) if (!locked.contains(c)) rest.add(c);

        // [관례] 세키와케 7승 → 코무스비 / [慣例] 関脇7勝 → 小結
        List<Cand> toKomusubi = new ArrayList<>();
        if (p.sekiwake7winToKomusubi()) {
            for (Cand c : rest) {
                RikishiResult r = c.res;
                if (r.rank().kind() == RankKind.Sekiwake && c.lockedKind == null && r.wins() == 7
                    && !r.kachikoshi() && r.ozekiState() != RikishiResult.OzekiState.RETURNING) {
                    c.basis = "sekiwake_7win_komusubi";
                    toKomusubi.add(c);
                }
            }
        }

        // ── 세키와케 / 関脇
        List<Cand> sekiwake = new ArrayList<>();
        for (Cand c : rest) if (c.lockedKind == RankKind.Sekiwake) sekiwake.add(c);        // (a) 8조 강등 / 8条の陥落
        for (Cand c : rest) {                                                            // (b) 코무스비 11승 / 小結11勝
            if (has(sekiwake, c)) continue;
            if (c.res.rank().kind() == RankKind.Komusubi && c.res.wins() >= p.komusubiToSekiwakeWins()) {
                c.basis = "komusubi_11win_promotion";
                sekiwake.add(c);
            }
        }
        if (p.rankDirectionRule()) {                                                     // (b2) 카치코시 세키와케는 남는다 / 勝ち越し関脇は残る
            for (Cand c : rest) {
                if (!has(sekiwake, c) && c.res.rank().kind() == RankKind.Sekiwake && c.res.kachikoshi()) {
                    c.basis = "kachikoshi_hold";
                    sekiwake.add(c);
                }
            }
        }
        List<Cand> fill = new ArrayList<>();                                             // (c) 최소 2명 / 最低2人
        for (Cand c : rest) if (!has(sekiwake, c) && !has(toKomusubi, c)) fill.add(c);
        if (p.rankDirectionRule()) fill = notRising(fill, RankKind.Sekiwake);
        fill = fillOrder(fill, RankKind.Sekiwake, p, table);
        for (Cand c : fill) {
            if (sekiwake.size() >= SEKIWAKE_MIN) break;
            sekiwake.add(c);
            if (c.basis.equals("linear")) c.basis = "sanyaku_fill";
        }

        Set<Cand> seki = Collections.newSetFromMap(new IdentityHashMap<>());
        seki.addAll(sekiwake);
        List<Cand> rest2 = new ArrayList<>();
        for (Cand c : rest) if (!seki.contains(c)) rest2.add(c);

        // ── 코무스비 / 小結
        List<Cand> komusubi = new ArrayList<>();
        for (Cand c : toKomusubi) if (!seki.contains(c)) komusubi.add(c);
        for (Cand c : rest2) {                                                           // 東前頭筆頭 카치코시 / 東前頭筆頭の勝ち越し
            RikishiResult r = c.res;
            if (r.rank().kind() == RankKind.Maegashira && r.numOr99() == 1 && r.rank().side() == Side.E && r.kachikoshi()) {
                c.basis = "east_m1_kachikoshi";
                komusubi.add(c);
                break;
            }
        }
        if (p.rankDirectionRule()) {
            for (Cand c : rest2) {
                if (!has(komusubi, c) && c.res.rank().kind() == RankKind.Komusubi && c.res.kachikoshi()) {
                    c.basis = "kachikoshi_hold";
                    komusubi.add(c);
                }
            }
        }
        fill = new ArrayList<>();
        for (Cand c : rest2) if (!has(komusubi, c)) fill.add(c);
        if (p.rankDirectionRule()) fill = notRising(fill, RankKind.Komusubi);
        fill = fillOrder(fill, RankKind.Komusubi, p, table);
        for (Cand c : fill) {
            if (komusubi.size() >= KOMUSUBI_MIN) break;
            komusubi.add(c);
            if (c.basis.equals("linear")) c.basis = "sanyaku_fill";
        }

        for (Cand c : sekiwake) c.lockedKind = RankKind.Sekiwake;
        for (Cand c : komusubi) c.lockedKind = RankKind.Komusubi;

        yokozuna.sort(BY_SCORE);
        ozeki.sort(BY_SCORE);
        sekiwake.sort(BY_SCORE);
        komusubi.sort(BY_SCORE);
        List<Cand> out = new ArrayList<>(yokozuna);
        out.addAll(ozeki);
        out.addAll(sekiwake);
        out.addAll(komusubi);
        return out;
    }

    // ── PHASE 4·5 — 자리에 앉히기 / 席に着かせる ─────────────────────────
    record Placed(Cand cand, Rank rank) {}

    /** 단 안에서 count 명의 (매수, 동서) — 위에서부터 / 段の中で count 人分の（枚数, 東西）— 上から */
    static List<Rank> slots(Division d, RankKind kind, int count) {
        List<Rank> out = new ArrayList<>();
        for (int i = 0; i < count; i++) out.add(new Rank(d, kind, i / 2 + 1, i % 2 == 0 ? Side.E : Side.W));
        return out;
    }

    /**
     * 점수 순서대로 자리에 앉히되 관례를 어기는 자리는 건너뛴다. 위에서부터 한 자리씩:
     * 1) 이 자리를 놓치면 내려가게 되는 카치코시가 있으면 그를 먼저,
     * 2) 없으면 점수가 가장 좋은 사람 중 관례를 어기지 않는 사람 (마케코시는 오르지 않고, 마쿠시타는 쥬료를 건너뛰지 않는다),
     * 3) 아무도 없으면 점수 순서 그대로.
     * <br>点数順に席に着かせるが、慣例に反する席は飛ばす。上から一席ずつ:
     * 1) この席を逃すと下がる勝ち越し力士がいれば先に、2) いなければ慣例を破らない最上位、3) 誰もいなければ点数順。
     */
    static List<Placed> placeInOrder(List<Cand> pool, List<Rank> slots, PredictParams p) {
        List<Placed> out = new ArrayList<>();
        if (!p.rankDirectionRule()) {
            for (int i = 0; i < Math.min(pool.size(), slots.size()); i++) out.add(new Placed(pool.get(i), slots.get(i)));
            return out;
        }
        List<Cand> remaining = new ArrayList<>(pool);
        for (Rank slot : slots) {
            if (remaining.isEmpty()) break;
            int sv = slot.value();
            Cand pick = null;
            for (Cand c : remaining) {
                if (c.res.kachikoshi() && c.res.rank().division() != Division.Makushita && sv >= c.res.rank().value()) {
                    pick = c;
                    break;
                }
            }
            if (pick != null && pick != remaining.get(0) && pick.basis.equals("linear")) {
                pick.basis = "kachikoshi_hold";            // 점수로는 더 내려갈 자리였다 / 点数ではもっと下の席だった
            }
            if (pick == null) {
                for (Cand c : remaining) {
                    RikishiResult r = c.res;
                    if (r.rank().division() == Division.Makushita && slot.division() == Division.Makuuchi) continue;
                    if (r.net() < 0 && sv < r.rank().value()) {
                        if (c.basis.equals("linear")) c.basis = "makekoshi_no_rise";
                        continue;
                    }
                    pick = c;
                    break;
                }
            }
            if (pick == null) pick = remaining.get(0);
            if (pick.res.rank().division() == Division.Makushita && pick.basis.equals("linear")) {
                pick.basis = "makushita_promotion";
            }
            remaining.remove(pick);
            out.add(new Placed(pick, slot));
        }
        return out;
    }

    /** 승강이 걸린 자리는 '지난 10년 같은 자리·같은 성적에서 실제로 그렇게 된 비율' / 昇降がかかる席は実際の割合 */
    static Double rateConfidence(Cand c, Rank rank, MoveTable table) {
        if (table == null || table.rates.isEmpty()) return null;
        RikishiResult r = c.res;
        int num = r.rank().num() == null ? 1 : r.rank().num();
        int[] got;
        if (r.rank().division() == Division.Makushita && rank.division() == Division.Juryo) {
            got = table.rate("Makushita|" + num + "|" + r.wins());
        } else if (r.rank().division() == Division.Juryo && rank.division() == Division.Juryo && num >= 10 && r.net() < 0) {
            got = table.rate("Juryo|" + num + "|" + r.wins() + "|" + (r.losses() + r.absences()));
        } else {
            return null;
        }
        if (got == null || got[1] < 5) return null;
        return Py.round(Math.max(0.05, Math.min(0.95, (double) (got[0] + 1) / (got[1] + 2))), 2);
    }

    /** 휴리스틱 확신도 — 이동폭이 클수록 낮춘다 (교정된 확률이 아니다) / ヒューリスティックな確信度 */
    static double confidence(Cand c, double movedMaisu) {
        if (c.basis.startsWith("yokozuna") || c.basis.startsWith("ozeki_art8")) return 0.98;
        double base = c.res.rank().division() == Division.Makuuchi ? 0.90 : 0.85;
        double conf = base * Math.exp(-Math.abs(movedMaisu) / 12.0);
        if (c.res.fullKyujo()) conf *= 0.8;
        if (c.basis.equals("ozeki_promotion_signal") || c.basis.equals("komusubi_11win_promotion")) conf = Math.min(conf, 0.70);
        return Py.round(Math.max(0.25, Math.min(0.99, conf)), 2);
    }

    /**
     * 직전 대회 성적 → 다음 반즈케 (마쿠우치 + 쥬료).
     * 입력에는 마쿠우치·쥬료 전원과 마쿠시타(쥬료 승격 후보)를 넣는다. table 이 null 이면 목안만으로 계산한다.
     * <br>前の場所の成績 → 次の番付（幕内 + 十両）。入力には幕内・十両全員と幕下を入れる。table が null なら目安だけで計算する。
     */
    public static List<Prediction> predictBanzuke(List<RikishiResult> results, PredictParams params, MoveTable table) {
        PredictParams p = params == null ? PredictParams.defaults() : params;
        List<RikishiResult> live = new ArrayList<>();
        for (RikishiResult r : results) if (!r.retired()) live.add(r);
        if (live.isEmpty()) return List.of();

        live.sort(Comparator.comparingInt(r -> r.rank().value()));
        List<Cand> cands = new ArrayList<>();
        for (int i = 0; i < live.size(); i++) cands.add(new Cand(live.get(i), i));

        applyHardRules(cands, p);                      // PHASE 1
        score(cands, p, table);                        // PHASE 2
        List<Cand> sanyaku = assignSanyaku(cands, p, table);   // PHASE 3

        Set<Cand> sy = Collections.newSetFromMap(new IdentityHashMap<>());
        sy.addAll(sanyaku);
        List<Cand> others = new ArrayList<>();
        for (Cand c : cands) if (!sy.contains(c)) others.add(c);
        others.sort(BY_SCORE);

        int nMaegashira = Math.max(0, MAKUUCHI_CAP - sanyaku.size());
        List<Placed> placed = new ArrayList<>();

        for (RankKind kind : List.of(RankKind.Yokozuna, RankKind.Ozeki)) {
            List<Cand> group = new ArrayList<>();
            for (Cand c : sanyaku) if (c.lockedKind == kind) group.add(c);
            List<Rank> s = slots(Division.Makuuchi, kind, group.size());
            for (int i = 0; i < group.size(); i++) placed.add(new Placed(group.get(i), s.get(i)));
        }
        // 세키와케·코무스비 안의 동서도 같은 관례로 / 関脇・小結の中の東西も同じ慣例で
        for (RankKind kind : List.of(RankKind.Sekiwake, RankKind.Komusubi)) {
            List<Cand> group = new ArrayList<>();
            for (Cand c : sanyaku) if (c.lockedKind == kind) group.add(c);
            placed.addAll(placeInOrder(group, slots(Division.Makuuchi, kind, group.size()), p));
        }

        List<Rank> maegSlots = slots(Division.Makuuchi, RankKind.Maegashira, nMaegashira);
        List<Rank> juryoSlots = slots(Division.Juryo, RankKind.Numbered, JURYO_CAP);
        List<Rank> both = new ArrayList<>(maegSlots);
        both.addAll(juryoSlots);
        if (table != null && table.splitLinear) {
            // 단 가르기는 목안 점수로, 단 안의 순서는 지난 10년 표로 (과거 검증에서 가장 좋았다)
            // 段の振り分けは目安の点で、段の中の順番は過去10年の表で（過去の検証で最も良かった）
            List<Cand> byLin = new ArrayList<>(others);
            byLin.sort((a, b) -> {
                int x = Py.cmp(a.scoreLin, b.scoreLin);
                return x != 0 ? x : Integer.compare(a.baseIndex, b.baseIndex);
            });
            List<Placed> first = placeInOrder(byLin, both, p);
            Comparator<Cand> byScoreIdx = (a, b) -> {
                int x = Py.cmp(a.score, b.score);
                return x != 0 ? x : Integer.compare(a.baseIndex, b.baseIndex);
            };
            List<Cand> upper = new ArrayList<>(), middle = new ArrayList<>();
            for (Placed pl : first) {
                if (pl.rank().division() == Division.Makuuchi) upper.add(pl.cand());
                else if (pl.rank().division() == Division.Juryo) middle.add(pl.cand());
            }
            upper.sort(byScoreIdx);
            middle.sort(byScoreIdx);
            placed.addAll(placeInOrder(upper, maegSlots, p));
            placed.addAll(placeInOrder(middle, juryoSlots, p));
        } else {
            placed.addAll(placeInOrder(others, both, p));
        }

        placed.sort(Comparator.comparingInt(pl -> pl.rank().value()));

        // 이동량은 칸 번호로 계산한다 (rank value 뺄셈은 지위 오프셋 때문에 틀린다)
        // 移動量はマス番号で計算する（rank value の引き算は地位のオフセットのせいで誤る）
        List<Prediction> out = new ArrayList<>();
        for (int newIndex = 0; newIndex < placed.size(); newIndex++) {
            Placed pl = placed.get(newIndex);
            Cand c = pl.cand();
            double moved = (c.baseIndex - newIndex) / 2.0;
            double conf = confidence(c, moved);
            Double rc = rateConfidence(c, pl.rank(), table);
            if (rc != null) conf = rc;
            out.add(new Prediction(c.res.rikishiId(), pl.rank(), conf, c.basis, c.res.rank(), c.baseIndex, newIndex));
        }
        return out;
    }

    // ── 적중률 / 的中率 ───────────────────────────────────────────────────
    /**
     * @param nRikishi        채점한 인원 / 採点した人数
     * @param exactRate       완전 일치 / 完全一致
     * @param within1Rate     ±1매 이내 (주 지표) / ±1枚以内（主指標）
     * @param maeRanks        평균 절대오차(매) / 平均絶対誤差（枚）
     * @param divisionCorrect 단 일치 / 段の一致
     */
    public record Accuracy(int nRikishi, double exactRate, double within1Rate, double maeRanks, double divisionCorrect) {}

    private static final List<Object[]> LADDER_ORDER = List.of(
        new Object[]{Division.Makuuchi, RankKind.Yokozuna}, new Object[]{Division.Makuuchi, RankKind.Ozeki},
        new Object[]{Division.Makuuchi, RankKind.Sekiwake}, new Object[]{Division.Makuuchi, RankKind.Komusubi},
        new Object[]{Division.Makuuchi, RankKind.Maegashira}, new Object[]{Division.Juryo, RankKind.Numbered},
        new Object[]{Division.Makushita, RankKind.Numbered}, new Object[]{Division.Sandanme, RankKind.Numbered},
        new Object[]{Division.Jonidan, RankKind.Numbered}, new Object[]{Division.Jonokuchi, RankKind.Numbered});

    private static String key(Rank r) {
        return r.division() + "|" + r.kind() + "|" + (r.num() == null ? 1 : r.num()) + "|" + r.side();
    }

    /** 등장하는 지위들로 빈틈 없는 칸 사다리를 만든다 (산야쿠 인원이 대회마다 달라서) / 登場する地位で隙間のないはしごを作る */
    static Map<String, Integer> slotLadder(List<Rank> ranks) {
        Map<String, Integer> maxNum = new HashMap<>();
        for (Rank r : ranks) maxNum.merge(r.division() + "|" + r.kind(), r.num() == null ? 1 : r.num(), Math::max);
        Map<String, Integer> ladder = new HashMap<>();
        int i = 0;
        for (Object[] dk : LADDER_ORDER) {
            Integer top = maxNum.get(dk[0] + "|" + dk[1]);
            if (top == null || top == 0) continue;
            for (int num = 1; num <= top; num++) {
                for (Side s : Side.values()) ladder.put(dk[0] + "|" + dk[1] + "|" + num + "|" + s, i++);
            }
        }
        return ladder;
    }

    /**
     * 예측 vs 실제 반즈케 — 완전 일치, ±1매 이내(주 지표), 평균 절대오차(매), 단 일치.
     * <br>予想 vs 実際の番付 — 完全一致、±1枚以内（主指標）、平均絶対誤差（枚）、段の一致。
     */
    public static Accuracy evaluate(List<Prediction> predictions, Map<Long, Rank> actual) {
        List<Prediction> matched = new ArrayList<>();
        for (Prediction pr : predictions) if (actual.containsKey(pr.rikishiId())) matched.add(pr);
        int n = matched.size();
        if (n == 0) return new Accuracy(0, 0.0, 0.0, 0.0, 0.0);
        List<Rank> all = new ArrayList<>();
        for (Prediction pr : predictions) all.add(pr.rank());
        all.addAll(actual.values());
        Map<String, Integer> ladder = slotLadder(all);
        int exact = 0, within1 = 0, divOk = 0;
        double absErr = 0.0;
        for (Prediction pr : matched) {
            Rank act = actual.get(pr.rikishiId());
            Rank r = pr.rank();
            if (act.division() == r.division()) divOk++;
            if (act.division() == r.division() && act.kind() == r.kind()
                && (act.num() == null ? 1 : act.num()) == (r.num() == null ? 1 : r.num()) && act.side() == r.side()) {
                exact++;
            }
            double err = Math.abs(ladder.get(key(r)) - ladder.get(key(act))) / 2.0;
            absErr += err;
            if (err <= 1.0) within1++;
        }
        return new Accuracy(n, Py.round((double) exact / n, 4), Py.round((double) within1 / n, 4),
            Py.round(absErr / n, 3), Py.round((double) divOk / n, 4));
    }
}
