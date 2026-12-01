package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.BashoSummaryRow;

/**
 * 반즈케가 있는 대회 목록 (최신순).
 * <br>番付がある場所の一覧（新しい順）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param id 번호 / 番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param venue 개최지 / 開催地
 * @param startDate 초일 (YYYY-MM-DD) / 初日
 * @param endDate 센슈라쿠 / 千秋楽
 * @param status 상태 upcoming / ongoing / finished / 状態
 * @param entryCount 반즈케 인원 (마쿠시타 아래 포함) / 番付人数（幕下以下含む）
 * @param played 치른 경기 수 (승+패+휴) / 消化した取組数
 * @param sekitoriCount 관취 인원 / 関取の人数
 */
public record BashoSummaryDto(
        String id,
        String name,
        String nameJa,
        String venue,
        String startDate,
        String endDate,
        String status,
        Long entryCount,
        Long played,
        Long sekitoriCount) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static BashoSummaryDto from(BashoSummaryRow r) {
        return new BashoSummaryDto(
            r.getId(),
            r.getName(),
            r.getNameJa(),
            r.getVenue(),
            r.getStartDate(),
            r.getEndDate(),
            r.getStatus(),
            r.getEntryCount(),
            r.getPlayed(),
            r.getSekitoriCount());
    }
}
