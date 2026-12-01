package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.BanzukeLineRow;

/**
 * 한 대회의 반즈케 (마쿠시타 아래까지).
 * <br>一場所の番付（幕下以下まで）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rankValue 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上）
 * @param division 단 (Makuuchi …) / 段
 * @param rankKind 지위 (Yokozuna … Numbered) / 地位
 * @param rankNum 매수 / 枚数
 * @param side 동서 E / W / 東西
 * @param rankLabel 지위 원문 (API) / 地位の原文（API）
 * @param wins 승 / 勝
 * @param losses 패 / 敗
 * @param absences 휴 / 休
 * @param net 승-패 점수 / 勝ち越し点
 * @param rikishiId 선수 번호 / 力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param nameKana 가나 읽기 / かな読み
 * @param heya 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …）
 * @param heyaJa 헤야 일본어 이름 / 部屋の日本語名
 * @param heyaEn 헤야 영어 이름 / 部屋の英語名
 */
public record BanzukeLineDto(
        Integer rankValue,
        String division,
        String rankKind,
        Integer rankNum,
        String side,
        String rankLabel,
        Integer wins,
        Integer losses,
        Integer absences,
        Integer net,
        Long rikishiId,
        String name,
        String nameJa,
        String nameEn,
        String nameKana,
        String heya,
        String heyaJa,
        String heyaEn) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static BanzukeLineDto from(BanzukeLineRow r) {
        return new BanzukeLineDto(
            r.getRankValue(),
            r.getDivision(),
            r.getRankKind(),
            DtoValues.toInteger(r.getRankNum()),
            r.getSide(),
            r.getRankLabel(),
            DtoValues.toInteger(r.getWins()),
            DtoValues.toInteger(r.getLosses()),
            DtoValues.toInteger(r.getAbsences()),
            r.getNet(),
            r.getRikishiId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getNameKana(),
            r.getHeya(),
            r.getHeyaJa(),
            r.getHeyaEn());
    }
}
