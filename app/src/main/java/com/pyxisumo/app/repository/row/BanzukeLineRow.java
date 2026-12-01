package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 한 대회의 반즈케 (마쿠시타 아래까지).
 * <br>クエリ結果一行の形 — 一場所の番付（幕下以下まで）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: BANZUKE, BANZUKE_SEKITORI (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface BanzukeLineRow {

    /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
    Integer getRankValue();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();

    /** 지위 (Yokozuna … Numbered) / 地位 */
    String getRankKind();

    /** 매수 / 枚数 */
    Short getRankNum();

    /** 동서 E / W / 東西 */
    String getSide();

    /** 지위 원문 (API) / 地位の原文（API） */
    String getRankLabel();

    /** 승 / 勝 */
    Short getWins();

    /** 패 / 敗 */
    Short getLosses();

    /** 휴 / 休 */
    Short getAbsences();

    /** 승-패 점수 / 勝ち越し点 */
    Integer getNet();

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** 가나 읽기 / かな読み */
    String getNameKana();

    /** 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …） */
    String getHeya();

    /** 헤야 일본어 이름 / 部屋の日本語名 */
    String getHeyaJa();

    /** 헤야 영어 이름 / 部屋の英語名 */
    String getHeyaEn();
}
