package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 선수마다 가장 최근 시코나.
 * <br>クエリ結果一行の形 — 力士ごとの最新の四股名。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: LATEST_SHIKONA_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface LatestShikonaRow {

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();
}
