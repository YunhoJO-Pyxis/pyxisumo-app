package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외).
 * <br>クエリ結果一行の形 — 金星の数（前頭が横綱に勝ったもの、不戦勝除く）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: KINBOSHI_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface KinboshiRow {

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
    String getBashoId();

    /** 수 / 数 */
    Long getCount();
}
