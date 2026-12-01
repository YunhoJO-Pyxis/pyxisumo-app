package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.PredictionLineRow;

/**
 * 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위).
 * <br>予想一行ずつ（直前の地位・成績、発表後は実際の地位）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param predRankValue 예상 지위의 서열 숫자 / 予想地位の序列の数値
 * @param division 단 (Makuuchi …) / 段
 * @param rankKind 지위 (Yokozuna … Numbered) / 地位
 * @param rankNum 매수 / 枚数
 * @param side 동서 E / W / 東西
 * @param confidence 확신도 0~1 / 確信度 0〜1
 * @param basis 근거 코드 / 根拠コード
 * @param rikishiId 선수 번호 / 力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param heya 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …）
 * @param heyaJa 헤야 일본어 이름 / 部屋の日本語名
 * @param heyaEn 헤야 영어 이름 / 部屋の英語名
 * @param prevRankLabel 직전 대회 지위 원문 / 前場所の地位の原文
 * @param wins 승 / 勝
 * @param losses 패 / 敗
 * @param absences 휴 / 休
 * @param prevKind 직전 지위 / 前場所の地位
 * @param prevNum 직전 매수 / 前場所の枚数
 * @param prevSide 직전 동서 / 前場所の東西
 * @param prevDivision 직전 단 / 前場所の段
 * @param actKind 실제 지위 (발표 전이면 null) / 実際の地位（発表前は null）
 * @param actNum 실제 매수 / 実際の枚数
 * @param actSide 실제 동서 / 実際の東西
 * @param actDivision 실제 단 / 実際の段
 * @param actLabel 실제 지위 원문 / 実際の地位の原文
 * @param heyaSlug 헤야 주소용 이름 / 部屋の URL 用の名前
 */
public record PredictionLineDto(
        Integer predRankValue,
        String division,
        String rankKind,
        Integer rankNum,
        String side,
        Double confidence,
        String basis,
        Long rikishiId,
        String name,
        String nameJa,
        String nameEn,
        String heya,
        String heyaJa,
        String heyaEn,
        String prevRankLabel,
        Integer wins,
        Integer losses,
        Integer absences,
        String prevKind,
        Integer prevNum,
        String prevSide,
        String prevDivision,
        String actKind,
        Integer actNum,
        String actSide,
        String actDivision,
        String actLabel,
        String heyaSlug) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static PredictionLineDto from(PredictionLineRow r) {
        return new PredictionLineDto(
            r.getPredRankValue(),
            r.getDivision(),
            r.getRankKind(),
            DtoValues.toInteger(r.getRankNum()),
            r.getSide(),
            DtoValues.toDouble(r.getConfidence()),
            r.getBasis(),
            r.getRikishiId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getHeya(),
            r.getHeyaJa(),
            r.getHeyaEn(),
            r.getPrevRankLabel(),
            DtoValues.toInteger(r.getWins()),
            DtoValues.toInteger(r.getLosses()),
            DtoValues.toInteger(r.getAbsences()),
            r.getPrevKind(),
            DtoValues.toInteger(r.getPrevNum()),
            r.getPrevSide(),
            r.getPrevDivision(),
            r.getActKind(),
            DtoValues.toInteger(r.getActNum()),
            r.getActSide(),
            r.getActDivision(),
            r.getActLabel(),
            r.getHeyaSlug());
    }
}
