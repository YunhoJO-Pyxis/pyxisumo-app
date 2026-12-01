package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.SiteStatsRow;

/**
 * 사이트 전체 수록 현황.
 * <br>サイト全体の収録状況。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiCount 선수 수 / 力士数
 * @param banzukeCount 반즈케 기록 수 / 番付記録数
 * @param torikumiCount 대전 기록 수 / 取組記録数
 * @param bashoCount 대회 수 / 場所数
 * @param firstBasho 가장 이른 대회 / 最も古い場所
 * @param lastBasho 가장 최근 대회 / 最新の場所
 */
public record SiteStatsDto(
        Long rikishiCount,
        Long banzukeCount,
        Long torikumiCount,
        Long bashoCount,
        String firstBasho,
        String lastBasho) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static SiteStatsDto from(SiteStatsRow r) {
        return new SiteStatsDto(
            r.getRikishiCount(),
            r.getBanzukeCount(),
            r.getTorikumiCount(),
            r.getBashoCount(),
            r.getFirstBasho(),
            r.getLastBasho());
    }
}
