package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.BashoRangeRow;

/**
 * 대전 기록이 들어 있는 범위.
 * <br>取組記録が入っている範囲。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param firstBasho 가장 이른 대회 / 最も古い場所
 * @param lastBasho 가장 최근 대회 / 最新の場所
 */
public record BashoRangeDto(
        String firstBasho,
        String lastBasho) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static BashoRangeDto from(BashoRangeRow r) {
        return new BashoRangeDto(
            r.getFirstBasho(),
            r.getLastBasho());
    }
}
