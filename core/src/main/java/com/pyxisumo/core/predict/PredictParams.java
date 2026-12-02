package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 예측 계수 — 전부 경험칙. prediction_run.params 에 그대로 저장된다.
 * <br>予想の係数 — すべて経験則。prediction_run.params にそのまま保存される。
 *
 * <p>각 값의 뜻과 고른 이유는 파이썬 원본(pyxisumo/predict.py 의 PredictParams)의 주석과 같다. 요점만:
 * <br>各値の意味と選んだ理由は Python 版の注釈と同じ。要点だけ:
 * <ul>
 *   <li>coef* — 勝ち越し点 1점당 이동 매수 (1.0 = '1점 = 1매') / 勝ち越し点 1点あたりの移動枚数</li>
 *   <li>coefMakushitaPromo · makushitaTopJuryo — 마쿠시타 → 쥬료로 넘어올 때 / 幕下 → 十両へ上がるとき</li>
 *   <li>rankDirectionRule — [관례] 마케코시는 올라가지 않고 카치코시는 내려가지 않는다 / [慣例] 負け越しは上がらず勝ち越しは下がらない</li>
 *   <li>historyYears · historyBlend — 지난 10년 표 75% + 목안 25% / 過去10年の表 75% + 目安 25%</li>
 *   <li>sekiwake7winToKomusubi · sanyakuFillByHistory — 빈 산야쿠를 채우는 규칙 / 空いた三役を埋めるルール</li>
 *   <li>ozeki* — 오제키 승진 신호(33승)와 특례 복귀(10승) / 大関昇進の目安（33勝）と特例復帰（10勝）</li>
 *   <li>makushitaPromoGates — 筆頭 4승 / 3매목 5승 / 5매목 6승 / 筆頭4勝・3枚目5勝・5枚目6勝</li>
 * </ul>
 */
public record PredictParams(
    String modelVersion,
    double coefMakuuchi, double coefJuryo, double coefMakushita,
    double coefMakushitaPromo, int makushitaTopJuryo,
    boolean rankDirectionRule,
    int historyYears, double historyBlend,
    double fullKyujoPenalty,
    int heavyLossThreshold, double heavyLossDamping,
    int bigWinThreshold, double bigWinDamping,
    int komusubiToSekiwakeWins, boolean sekiwake7winToKomusubi, boolean sanyakuFillByHistory,
    int ozekiPromoWins3basho, int ozekiPromoWinsWithYusho, int ozekiReturnWins,
    int makushitaZenshoMaxRank,
    int[][] makushitaPromoGates) {

    /** 기본값 (파이썬과 같다) / 既定値（Python と同じ） */
    public static PredictParams defaults() {
        return new PredictParams("v1.1-rules", 1.0, 1.0, 4.0, 1.0, 6, true, 10, 0.75, 2.0,
            -5, 0.78, 5, 0.72, 11, true, true, 33, 32, 10, 15,
            new int[][]{{1, 4}, {3, 5}, {5, 6}});
    }

    /** 판 이름만 바꾼 사본 / 版名だけ変えた写し */
    public PredictParams withModelVersion(String v) {
        return new PredictParams(v, coefMakuuchi, coefJuryo, coefMakushita, coefMakushitaPromo, makushitaTopJuryo,
            rankDirectionRule, historyYears, historyBlend, fullKyujoPenalty, heavyLossThreshold, heavyLossDamping,
            bigWinThreshold, bigWinDamping, komusubiToSekiwakeWins, sekiwake7winToKomusubi, sanyakuFillByHistory,
            ozekiPromoWins3basho, ozekiPromoWinsWithYusho, ozekiReturnWins, makushitaZenshoMaxRank, makushitaPromoGates);
    }

    /** 단마다의 1점당 매수 / 段ごとの1点あたりの枚数 */
    double coef(Division d) {
        return d == Division.Makuuchi ? coefMakuuchi : d == Division.Juryo ? coefJuryo : coefMakushita;
    }

    /** prediction_run.params 에 저장할 모양 (파이썬 to_json 과 같은 키) / 保存する形（Python と同じキー） */
    public Map<String, Object> toJson() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("model_version", modelVersion);
        m.put("coef_makuuchi", coefMakuuchi);
        m.put("coef_juryo", coefJuryo);
        m.put("coef_makushita", coefMakushita);
        m.put("coef_makushita_promo", coefMakushitaPromo);
        m.put("makushita_top_juryo", makushitaTopJuryo);
        m.put("rank_direction_rule", rankDirectionRule);
        m.put("history_years", historyYears);
        m.put("history_blend", historyBlend);
        m.put("full_kyujo_penalty", fullKyujoPenalty);
        m.put("heavy_loss_threshold", heavyLossThreshold);
        m.put("heavy_loss_damping", heavyLossDamping);
        m.put("big_win_threshold", bigWinThreshold);
        m.put("big_win_damping", bigWinDamping);
        m.put("komusubi_to_sekiwake_wins", komusubiToSekiwakeWins);
        m.put("sekiwake_7win_to_komusubi", sekiwake7winToKomusubi);
        m.put("sanyaku_fill_by_history", sanyakuFillByHistory);
        m.put("ozeki_promo_wins_3basho", ozekiPromoWins3basho);
        m.put("ozeki_promo_wins_with_yusho", ozekiPromoWinsWithYusho);
        m.put("ozeki_return_wins", ozekiReturnWins);
        m.put("makushita_zensho_max_rank", makushitaZenshoMaxRank);
        List<List<Integer>> gates = new ArrayList<>();
        for (int[] g : makushitaPromoGates) gates.add(List.of(g[0], g[1]));
        m.put("makushita_promo_gates", gates);
        return m;
    }

    /**
     * tune 이 app_setting('predict_params') 에 저장해 둔 계수를 덮어쓴다.
     * 파이썬 load_saved_params 와 같이 정해진 계수만 받고, 판 이름은 받지 않는다 (판은 코드가 정한다).
     * <br>tune が保存した係数で上書きする。Python と同じく決まった係数だけ受け取り、版名は受け取らない。
     */
    public static PredictParams fromSaved(Map<String, ?> saved) {
        PredictParams d = defaults();
        if (saved == null) return d;
        return new PredictParams(d.modelVersion,
            dbl(saved, "coef_makuuchi", d.coefMakuuchi), dbl(saved, "coef_juryo", d.coefJuryo),
            dbl(saved, "coef_makushita", d.coefMakushita), d.coefMakushitaPromo, d.makushitaTopJuryo,
            d.rankDirectionRule, d.historyYears, d.historyBlend,
            dbl(saved, "full_kyujo_penalty", d.fullKyujoPenalty),
            num(saved, "heavy_loss_threshold", d.heavyLossThreshold), dbl(saved, "heavy_loss_damping", d.heavyLossDamping),
            num(saved, "big_win_threshold", d.bigWinThreshold), dbl(saved, "big_win_damping", d.bigWinDamping),
            num(saved, "komusubi_to_sekiwake_wins", d.komusubiToSekiwakeWins), d.sekiwake7winToKomusubi, d.sanyakuFillByHistory,
            num(saved, "ozeki_promo_wins_3basho", d.ozekiPromoWins3basho),
            num(saved, "ozeki_promo_wins_with_yusho", d.ozekiPromoWinsWithYusho),
            num(saved, "ozeki_return_wins", d.ozekiReturnWins),
            num(saved, "makushita_zensho_max_rank", d.makushitaZenshoMaxRank),
            d.makushitaPromoGates);
    }

    private static double dbl(Map<String, ?> m, String k, double def) {
        return m.get(k) instanceof Number n ? n.doubleValue() : def;
    }

    private static int num(Map<String, ?> m, String k, int def) {
        return m.get(k) instanceof Number n ? n.intValue() : def;
    }
}
