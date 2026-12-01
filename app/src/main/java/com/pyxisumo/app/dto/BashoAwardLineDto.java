package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.BashoAwardLineRow;

/**
 * 한 대회의 우승·삼상 (그 대회 지위·성적 포함).
 * <br>一場所の優勝・三賞（その場所の地位・成績付き）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param award 상 yusho / jun_yusho / shukun / kanto / gino / 賞
 * @param division 단 (Makuuchi …) / 段
 * @param rikishiId 선수 번호 / 力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param wins 승 / 勝
 * @param losses 패 / 敗
 * @param absences 휴 / 休
 * @param rankKind 지위 (Yokozuna … Numbered) / 地位
 * @param rankNum 매수 / 枚数
 * @param rankDivision 그 대회의 단 / その場所の段
 */
public record BashoAwardLineDto(
        String award,
        String division,
        Long rikishiId,
        String name,
        String nameJa,
        String nameEn,
        Integer wins,
        Integer losses,
        Integer absences,
        String rankKind,
        Integer rankNum,
        String rankDivision) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static BashoAwardLineDto from(BashoAwardLineRow r) {
        return new BashoAwardLineDto(
            r.getAward(),
            r.getDivision(),
            r.getRikishiId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            DtoValues.toInteger(r.getWins()),
            DtoValues.toInteger(r.getLosses()),
            DtoValues.toInteger(r.getAbsences()),
            r.getRankKind(),
            DtoValues.toInteger(r.getRankNum()),
            r.getRankDivision());
    }
}
