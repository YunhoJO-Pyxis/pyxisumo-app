package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람).
 * <br>クエリ結果一行の形 — 力士ページが作られる id（番付に載ったことがある人）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: RIKISHI_HAS_PAGE (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface RikishiIdRow {

    /** 번호 / 番号 */
    Long getId();
}
