package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 대전이 들어와 있는 모든 날.
 * <br>クエリ結果一行の形 — 取組が入っているすべての日。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: TORIKUMI_DAYS_ALL, TORIKUMI_RECENT_DAYS (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface DayNumberRow {

    /** 며칠째 (1~15) / 何日目（1〜15） */
    Short getDay();
}
