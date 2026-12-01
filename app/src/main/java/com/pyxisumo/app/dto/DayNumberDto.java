package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.DayNumberRow;

/**
 * 대전이 들어와 있는 모든 날.
 * <br>取組が入っているすべての日。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param day 며칠째 (1~15) / 何日目（1〜15）
 */
public record DayNumberDto(
        Integer day) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static DayNumberDto from(DayNumberRow r) {
        return new DayNumberDto(
            DtoValues.toInteger(r.getDay()));
    }
}
