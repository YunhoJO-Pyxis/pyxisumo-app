package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 센슈라쿠 관취 대전 수와 결과가 난 수.
 * <br>クエリ結果一行の形 — 千秋楽の関取の取組数と決着数。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: LAST_DAY_DONE (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface LastDayDoneRow {

    /** 개수 / 件数 */
    Long getN();

    /** 결과가 난 수 / 決着した数 */
    Long getDecided();
}
