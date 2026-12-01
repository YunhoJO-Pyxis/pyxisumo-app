package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.BoutRow;

/**
 * 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료).
 * <br>一年分の取組（力士ページの「この場所の取組」・星取の材料）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param bashoId 대회 번호 (YYYYMM) / 場所番号（YYYYMM）
 * @param day 며칠째 (1~15) / 何日目（1〜15）
 * @param eastId 동 선수 번호 / 東の力士番号
 * @param westId 서 선수 번호 / 西の力士番号
 * @param winnerId 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null）
 * @param isFusen 부전(不戦)인가 / 不戦か
 * @param kimariteKo 결정수 (한국어) / 決まり手（韓国語）
 * @param kimariteJa 결정수 (일본어) / 決まり手（日本語）
 * @param kimariteEn 결정수 (영어) / 決まり手（英語）
 */
public record BoutDto(
        String bashoId,
        Integer day,
        Long eastId,
        Long westId,
        Long winnerId,
        Boolean isFusen,
        String kimariteKo,
        String kimariteJa,
        String kimariteEn) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static BoutDto from(BoutRow r) {
        return new BoutDto(
            r.getBashoId(),
            DtoValues.toInteger(r.getDay()),
            r.getEastId(),
            r.getWestId(),
            r.getWinnerId(),
            r.getIsFusen(),
            r.getKimariteKo(),
            r.getKimariteJa(),
            r.getKimariteEn());
    }
}
