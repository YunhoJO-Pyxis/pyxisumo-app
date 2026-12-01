package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 가장 최근의 예측 실행.
 * <br>クエリ結果一行の形 — 最新の予想の実行。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: LATEST_PREDICTION (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface PredictionRunRow {

    /** 번호 / 番号 */
    Long getId();

    /** 예측한 대회 / 予想した場所 */
    String getTargetBashoId();

    /** 근거로 쓴 대회 / 根拠にした場所 */
    String getSourceBashoId();

    /** 예측 엔진 판 / 予想エンジンの版 */
    String getModelVersion();

    /** 만든 날 / 作成日 */
    String getCreatedOn();

    /** 엔진 설정 (JSON 글자) / エンジン設定（JSON 文字列） */
    String getParams();
}
