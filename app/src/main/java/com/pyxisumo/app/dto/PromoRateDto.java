package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.PromoRateRow;

/**
 * 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년).
 * <br>幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rankNum 매수 / 枚数
 * @param wins 승 / 勝
 * @param up 다음 대회에 쥬료 이상이었던 수 / 翌場所十両以上だった数
 * @param n 개수 / 件数
 */
public record PromoRateDto(
        Integer rankNum,
        Integer wins,
        Long up,
        Long n) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static PromoRateDto from(PromoRateRow r) {
        return new PromoRateDto(
            DtoValues.toInteger(r.getRankNum()),
            DtoValues.toInteger(r.getWins()),
            r.getUp(),
            r.getN());
    }
}
