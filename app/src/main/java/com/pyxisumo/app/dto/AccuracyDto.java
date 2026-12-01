package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.AccuracyRow;

/**
 * 예측 적중률 기록.
 * <br>予想の的中率の記録。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param targetBashoId 예측한 대회 / 予想した場所
 * @param modelVersion 예측 엔진 판 / 予想エンジンの版
 * @param gradedCount 채점한 인원 / 採点した人数
 * @param exactRate 완전 일치 비율 / 完全一致の割合
 * @param within1Rate ±1매 이내 비율 / ±1枚以内の割合
 * @param maeRanks 평균 오차 (매) / 平均誤差（枚）
 * @param divisionCorrect 단 일치 비율 / 段の一致割合
 * @param evaluatedOn 채점한 날 / 採点日
 */
public record AccuracyDto(
        String targetBashoId,
        String modelVersion,
        Integer gradedCount,
        Double exactRate,
        Double within1Rate,
        Double maeRanks,
        Double divisionCorrect,
        String evaluatedOn) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static AccuracyDto from(AccuracyRow r) {
        return new AccuracyDto(
            r.getTargetBashoId(),
            r.getModelVersion(),
            r.getGradedCount(),
            DtoValues.toDouble(r.getExactRate()),
            DtoValues.toDouble(r.getWithin1Rate()),
            DtoValues.toDouble(r.getMaeRanks()),
            DtoValues.toDouble(r.getDivisionCorrect()),
            r.getEvaluatedOn());
    }
}
