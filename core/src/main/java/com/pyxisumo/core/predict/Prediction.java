package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Rank;

/**
 * 예측 한 줄 — 다음 대회의 지위·확신도·근거.
 * <br>予想一行 — 次の場所の地位・確信度・根拠。
 *
 * @param rikishiId  선수 번호 / 力士番号
 * @param rank       예상 지위 / 予想地位
 * @param confidence 확신도 0~1 / 確信度 0〜1
 * @param basis      근거 코드 ('yokozuna_lock', 'ozeki_art8_hold', 'linear' …) / 根拠コード
 * @param prevRank   근거 대회의 지위 / 根拠場所の地位
 * @param prevIndex  관취 축에서 근거 대회의 칸 (1매 = 2칸, 하위 단은 null) / 関取軸での根拠場所のマス
 * @param newIndex   관취 축에서 새 칸 / 関取軸での新しいマス
 *
 * <p>파이썬 원본: pyxisumo/predict.py 의 Prediction
 */
public record Prediction(long rikishiId, Rank rank, double confidence, String basis,
                         Rank prevRank, Integer prevIndex, Integer newIndex) {

    /** 움직인 매수 (+ 면 올라감) / 動いた枚数（+ なら上昇） */
    public Double movedMaisu() {
        if (prevIndex == null || newIndex == null) return null;
        return (prevIndex - newIndex) / 2.0;
    }
}
