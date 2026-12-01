package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 최신 예측에 선수가 있는 헤야.
 * <br>クエリ結果一行の形 — 最新の予想に力士がいる部屋。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: PREDICTED_HEYA (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface HeyaSlugRow {

    /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
    String getSlug();
}
