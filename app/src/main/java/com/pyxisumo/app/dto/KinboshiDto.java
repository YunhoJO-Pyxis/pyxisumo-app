package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.KinboshiRow;

/**
 * 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외).
 * <br>金星の数（前頭が横綱に勝ったもの、不戦勝除く）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiId 선수 번호 / 力士番号
 * @param bashoId 대회 번호 (YYYYMM) / 場所番号（YYYYMM）
 * @param count 수 / 数
 */
public record KinboshiDto(
        Long rikishiId,
        String bashoId,
        Long count) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static KinboshiDto from(KinboshiRow r) {
        return new KinboshiDto(
            r.getRikishiId(),
            r.getBashoId(),
            r.getCount());
    }
}
