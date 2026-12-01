package com.pyxisumo.app.repository.row;

import java.math.BigDecimal;

/**
 * 조회 결과 한 줄의 모양 — 예측 적중률 기록.
 * <br>クエリ結果一行の形 — 予想の的中率の記録。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: ACCURACY_HISTORY (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface AccuracyRow {

    /** 예측한 대회 / 予想した場所 */
    String getTargetBashoId();

    /** 예측 엔진 판 / 予想エンジンの版 */
    String getModelVersion();

    /** 채점한 인원 / 採点した人数 */
    Integer getGradedCount();

    /** 완전 일치 비율 / 完全一致の割合 */
    BigDecimal getExactRate();

    /** ±1매 이내 비율 / ±1枚以内の割合 */
    BigDecimal getWithin1Rate();

    /** 평균 오차 (매) / 平均誤差（枚） */
    BigDecimal getMaeRanks();

    /** 단 일치 비율 / 段の一致割合 */
    BigDecimal getDivisionCorrect();

    /** 채점한 날 / 採点日 */
    String getEvaluatedOn();
}
