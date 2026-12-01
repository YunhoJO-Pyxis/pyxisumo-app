package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 우승·삼상 전부.
 * <br>クエリ結果一行の形 — 優勝・三賞すべて。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: AWARDS_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface AwardRow {

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
    String getBashoId();

    /** 상 yusho / jun_yusho / shukun / kanto / gino / 賞 */
    String getAward();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();
}
