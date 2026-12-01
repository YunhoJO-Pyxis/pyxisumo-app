package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.H2hBoutRow;

/**
 * 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용).
 * <br>今の番付の力士同士の取組すべて（対戦検索用）。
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
 * @param kimarite 결정수 코드 / 決まり手コード
 * @param kimariteKo 결정수 (한국어) / 決まり手（韓国語）
 * @param kimariteJa 결정수 (일본어) / 決まり手（日本語）
 * @param kimariteEn 결정수 (영어) / 決まり手（英語）
 * @param eastRankValue 동 선수의 그때 서열 숫자 / 東の力士の当時の序列の数値
 * @param eastKind 동 선수의 그때 지위 / 東の力士の当時の地位
 * @param eastNum 동 선수의 그때 매수 / 東の力士の当時の枚数
 * @param eastDivision 동 선수의 그때 단 / 東の力士の当時の段
 * @param westRankValue 서 선수의 그때 서열 숫자 / 西の力士の当時の序列の数値
 * @param westKind 서 선수의 그때 지위 / 西の力士の当時の地位
 * @param westNum 서 선수의 그때 매수 / 西の力士の当時の枚数
 * @param westDivision 서 선수의 그때 단 / 西の力士の当時の段
 */
public record H2hBoutDto(
        String bashoId,
        Integer day,
        Long eastId,
        Long westId,
        Long winnerId,
        Boolean isFusen,
        String kimarite,
        String kimariteKo,
        String kimariteJa,
        String kimariteEn,
        Integer eastRankValue,
        String eastKind,
        Integer eastNum,
        String eastDivision,
        Integer westRankValue,
        String westKind,
        Integer westNum,
        String westDivision) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static H2hBoutDto from(H2hBoutRow r) {
        return new H2hBoutDto(
            r.getBashoId(),
            DtoValues.toInteger(r.getDay()),
            r.getEastId(),
            r.getWestId(),
            r.getWinnerId(),
            r.getIsFusen(),
            r.getKimarite(),
            r.getKimariteKo(),
            r.getKimariteJa(),
            r.getKimariteEn(),
            r.getEastRankValue(),
            r.getEastKind(),
            DtoValues.toInteger(r.getEastNum()),
            r.getEastDivision(),
            r.getWestRankValue(),
            r.getWestKind(),
            DtoValues.toInteger(r.getWestNum()),
            r.getWestDivision());
    }
}
