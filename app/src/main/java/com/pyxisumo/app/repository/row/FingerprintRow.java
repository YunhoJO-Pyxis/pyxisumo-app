package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 그 대회 자료의 지문 (바뀌면 달라진다).
 * <br>クエリ結果一行の形 — その場所のデータの指紋（変われば変わる）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: LIVE_FINGERPRINT (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface FingerprintRow {

    /** 자료 지문 (md5) / データの指紋（md5） */
    String getStamp();
}
