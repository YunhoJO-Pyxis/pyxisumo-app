package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.PredictionRunRow;

/**
 * 가장 최근의 예측 실행.
 * <br>最新の予想の実行。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param id 번호 / 番号
 * @param targetBashoId 예측한 대회 / 予想した場所
 * @param sourceBashoId 근거로 쓴 대회 / 根拠にした場所
 * @param modelVersion 예측 엔진 판 / 予想エンジンの版
 * @param createdOn 만든 날 / 作成日
 * @param params 엔진 설정 (JSON 글자) / エンジン設定（JSON 文字列）
 */
public record PredictionRunDto(
        Long id,
        String targetBashoId,
        String sourceBashoId,
        String modelVersion,
        String createdOn,
        String params) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static PredictionRunDto from(PredictionRunRow r) {
        return new PredictionRunDto(
            r.getId(),
            r.getTargetBashoId(),
            r.getSourceBashoId(),
            r.getModelVersion(),
            r.getCreatedOn(),
            r.getParams());
    }
}
