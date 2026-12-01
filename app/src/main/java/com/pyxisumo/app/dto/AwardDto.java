package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.AwardRow;

/**
 * 우승·삼상 전부.
 * <br>優勝・三賞すべて。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiId 선수 번호 / 力士番号
 * @param bashoId 대회 번호 (YYYYMM) / 場所番号（YYYYMM）
 * @param award 상 yusho / jun_yusho / shukun / kanto / gino / 賞
 * @param division 단 (Makuuchi …) / 段
 */
public record AwardDto(
        Long rikishiId,
        String bashoId,
        String award,
        String division) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static AwardDto from(AwardRow r) {
        return new AwardDto(
            r.getRikishiId(),
            r.getBashoId(),
            r.getAward(),
            r.getDivision());
    }
}
