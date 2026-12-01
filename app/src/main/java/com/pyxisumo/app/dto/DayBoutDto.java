package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.DayBoutRow;

/**
 * 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함).
 * <br>一日分の関取の取組（両力士の当時の地位・対戦成績付き）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param division 단 (Makuuchi …) / 段
 * @param matchNo 그날 그 단의 경기 순서 / その日その段の取組順
 * @param eastId 동 선수 번호 / 東の力士番号
 * @param eastName 동 선수 이름 / 東の力士名
 * @param eastNameJa 동 선수 일본어 이름 / 東の力士の日本語名
 * @param eastNameEn 동 선수 영어 이름 / 東の力士の英語名
 * @param eastDivision 동 선수의 그때 단 / 東の力士の当時の段
 * @param eastKind 동 선수의 그때 지위 / 東の力士の当時の地位
 * @param eastNum 동 선수의 그때 매수 / 東の力士の当時の枚数
 * @param eastSide 동 선수의 그때 동서 / 東の力士の当時の東西
 * @param westId 서 선수 번호 / 西の力士番号
 * @param westName 서 선수 이름 / 西の力士名
 * @param westNameJa 서 선수 일본어 이름 / 西の力士の日本語名
 * @param westNameEn 서 선수 영어 이름 / 西の力士の英語名
 * @param westDivision 서 선수의 그때 단 / 西の力士の当時の段
 * @param westKind 서 선수의 그때 지위 / 西の力士の当時の地位
 * @param westNum 서 선수의 그때 매수 / 西の力士の当時の枚数
 * @param westSide 서 선수의 그때 동서 / 西の力士の当時の東西
 * @param winnerId 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null）
 * @param kimariteKo 결정수 (한국어) / 決まり手（韓国語）
 * @param kimariteJa 결정수 (일본어) / 決まり手（日本語）
 * @param kimariteEn 결정수 (영어) / 決まり手（英語）
 * @param isFusen 부전(不戦)인가 / 不戦か
 * @param bouts 역대 대전 수 / 通算の対戦数
 * @param eastWins 동(東) 선수의 역대 승 / 東の力士の通算勝ち
 * @param westWins 서(西) 선수의 역대 승 / 西の力士の通算勝ち
 * @param eastApiId 동 선수의 Sumo-API 번호 / 東の力士の Sumo-API 番号
 * @param westApiId 서 선수의 Sumo-API 번호 / 西の力士の Sumo-API 番号
 */
public record DayBoutDto(
        String division,
        Integer matchNo,
        Long eastId,
        String eastName,
        String eastNameJa,
        String eastNameEn,
        String eastDivision,
        String eastKind,
        Integer eastNum,
        String eastSide,
        Long westId,
        String westName,
        String westNameJa,
        String westNameEn,
        String westDivision,
        String westKind,
        Integer westNum,
        String westSide,
        Long winnerId,
        String kimariteKo,
        String kimariteJa,
        String kimariteEn,
        Boolean isFusen,
        Long bouts,
        Long eastWins,
        Long westWins,
        Integer eastApiId,
        Integer westApiId) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static DayBoutDto from(DayBoutRow r) {
        return new DayBoutDto(
            r.getDivision(),
            DtoValues.toInteger(r.getMatchNo()),
            r.getEastId(),
            r.getEastName(),
            r.getEastNameJa(),
            r.getEastNameEn(),
            r.getEastDivision(),
            r.getEastKind(),
            DtoValues.toInteger(r.getEastNum()),
            r.getEastSide(),
            r.getWestId(),
            r.getWestName(),
            r.getWestNameJa(),
            r.getWestNameEn(),
            r.getWestDivision(),
            r.getWestKind(),
            DtoValues.toInteger(r.getWestNum()),
            r.getWestSide(),
            r.getWinnerId(),
            r.getKimariteKo(),
            r.getKimariteJa(),
            r.getKimariteEn(),
            r.getIsFusen(),
            r.getBouts(),
            r.getEastWins(),
            r.getWestWins(),
            r.getEastApiId(),
            r.getWestApiId());
    }
}
