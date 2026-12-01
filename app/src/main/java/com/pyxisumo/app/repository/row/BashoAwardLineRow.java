package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 한 대회의 우승·삼상 (그 대회 지위·성적 포함).
 * <br>クエリ結果一行の形 — 一場所の優勝・三賞（その場所の地位・成績付き）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: AWARDS_FOR_BASHO (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface BashoAwardLineRow {

    /** 상 yusho / jun_yusho / shukun / kanto / gino / 賞 */
    String getAward();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** 승 / 勝 */
    Short getWins();

    /** 패 / 敗 */
    Short getLosses();

    /** 휴 / 休 */
    Short getAbsences();

    /** 지위 (Yokozuna … Numbered) / 地位 */
    String getRankKind();

    /** 매수 / 枚数 */
    Short getRankNum();

    /** 그 대회의 단 / その場所の段 */
    String getRankDivision();
}
