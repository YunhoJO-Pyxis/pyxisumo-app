package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 헤야마다 지금의 세키토리.
 * <br>クエリ結果一行の形 — 部屋ごとの現在の関取。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: HEYA_MEMBERS_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface HeyaMemberRow {

    /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
    String getSlug();

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** 지위 원문 (API) / 地位の原文（API） */
    String getRankLabel();

    /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
    Integer getRankValue();

    /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
    String getBashoId();

    /** 지위 (Yokozuna … Numbered) / 地位 */
    String getRankKind();

    /** 매수 / 枚数 */
    Short getRankNum();

    /** 동서 E / W / 東西 */
    String getSide();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();
}
