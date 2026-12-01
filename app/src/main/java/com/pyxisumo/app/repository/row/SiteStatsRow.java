package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 사이트 전체 수록 현황.
 * <br>クエリ結果一行の形 — サイト全体の収録状況。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: SITE_STATS (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface SiteStatsRow {

    /** 선수 수 / 力士数 */
    Long getRikishiCount();

    /** 반즈케 기록 수 / 番付記録数 */
    Long getBanzukeCount();

    /** 대전 기록 수 / 取組記録数 */
    Long getTorikumiCount();

    /** 대회 수 / 場所数 */
    Long getBashoCount();

    /** 가장 이른 대회 / 最も古い場所 */
    String getFirstBasho();

    /** 가장 최근 대회 / 最新の場所 */
    String getLastBasho();
}
