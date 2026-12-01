package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.HeyaMemberRow;

/**
 * 헤야마다 지금의 세키토리.
 * <br>部屋ごとの現在の関取。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param slug 헤야 주소용 이름 / 部屋の URL 用の名前
 * @param rikishiId 선수 번호 / 力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param rankLabel 지위 원문 (API) / 地位の原文（API）
 * @param rankValue 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上）
 * @param bashoId 대회 번호 (YYYYMM) / 場所番号（YYYYMM）
 * @param rankKind 지위 (Yokozuna … Numbered) / 地位
 * @param rankNum 매수 / 枚数
 * @param side 동서 E / W / 東西
 * @param division 단 (Makuuchi …) / 段
 */
public record HeyaMemberDto(
        String slug,
        Long rikishiId,
        String name,
        String nameJa,
        String nameEn,
        String rankLabel,
        Integer rankValue,
        String bashoId,
        String rankKind,
        Integer rankNum,
        String side,
        String division) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static HeyaMemberDto from(HeyaMemberRow r) {
        return new HeyaMemberDto(
            r.getSlug(),
            r.getRikishiId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getRankLabel(),
            r.getRankValue(),
            r.getBashoId(),
            r.getRankKind(),
            DtoValues.toInteger(r.getRankNum()),
            r.getSide(),
            r.getDivision());
    }
}
