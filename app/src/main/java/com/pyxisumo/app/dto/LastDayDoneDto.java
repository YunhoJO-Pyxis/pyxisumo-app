package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.LastDayDoneRow;

/**
 * 센슈라쿠 관취 대전 수와 결과가 난 수.
 * <br>千秋楽の関取の取組数と決着数。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param n 개수 / 件数
 * @param decided 결과가 난 수 / 決着した数
 */
public record LastDayDoneDto(
        Long n,
        Long decided) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static LastDayDoneDto from(LastDayDoneRow r) {
        return new LastDayDoneDto(
            r.getN(),
            r.getDecided());
    }
}
