package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 결정수 이름표 (세 언어).
 * <br>クエリ結果一行の形 — 決まり手の名前（三言語）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: KIMARITE_NAMES (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface KimariteNameRow {

    /** 결정수 코드 / 決まり手コード */
    String getCode();

    /** 한국어 이름 / 韓国語名 */
    String getNameKo();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();
}
