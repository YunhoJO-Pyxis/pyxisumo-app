package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.RikishiHistoryRow;

/**
 * 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터).
 * <br>全力士の場所別の地位・成績（力士別、新しい場所から）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiId 선수 번호 / 力士番号
 * @param bashoId 대회 번호 (YYYYMM) / 場所番号（YYYYMM）
 * @param bashoName 대회 이름 / 場所名
 * @param rankLabel 지위 원문 (API) / 地位の原文（API）
 * @param rankValue 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上）
 * @param division 단 (Makuuchi …) / 段
 * @param wins 승 / 勝
 * @param losses 패 / 敗
 * @param absences 휴 / 休
 * @param rankKind 지위 (Yokozuna … Numbered) / 地位
 * @param rankNum 매수 / 枚数
 * @param side 동서 E / W / 東西
 */
public record RikishiHistoryDto(
        Long rikishiId,
        String bashoId,
        String bashoName,
        String rankLabel,
        Integer rankValue,
        String division,
        Integer wins,
        Integer losses,
        Integer absences,
        String rankKind,
        Integer rankNum,
        String side) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static RikishiHistoryDto from(RikishiHistoryRow r) {
        return new RikishiHistoryDto(
            r.getRikishiId(),
            r.getBashoId(),
            r.getBashoName(),
            r.getRankLabel(),
            r.getRankValue(),
            r.getDivision(),
            DtoValues.toInteger(r.getWins()),
            DtoValues.toInteger(r.getLosses()),
            DtoValues.toInteger(r.getAbsences()),
            r.getRankKind(),
            DtoValues.toInteger(r.getRankNum()),
            r.getSide());
    }
}
