package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용).
 * <br>クエリ結果一行の形 — 今の番付の力士同士の取組すべて（対戦検索用）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: H2H_CURRENT (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface H2hBoutRow {

    /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
    String getBashoId();

    /** 며칠째 (1~15) / 何日目（1〜15） */
    Short getDay();

    /** 동 선수 번호 / 東の力士番号 */
    Long getEastId();

    /** 서 선수 번호 / 西の力士番号 */
    Long getWestId();

    /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
    Long getWinnerId();

    /** 부전(不戦)인가 / 不戦か */
    Boolean getIsFusen();

    /** 결정수 코드 / 決まり手コード */
    String getKimarite();

    /** 결정수 (한국어) / 決まり手（韓国語） */
    String getKimariteKo();

    /** 결정수 (일본어) / 決まり手（日本語） */
    String getKimariteJa();

    /** 결정수 (영어) / 決まり手（英語） */
    String getKimariteEn();

    /** 동 선수의 그때 서열 숫자 / 東の力士の当時の序列の数値 */
    Integer getEastRankValue();

    /** 동 선수의 그때 지위 / 東の力士の当時の地位 */
    String getEastKind();

    /** 동 선수의 그때 매수 / 東の力士の当時の枚数 */
    Short getEastNum();

    /** 동 선수의 그때 단 / 東の力士の当時の段 */
    String getEastDivision();

    /** 서 선수의 그때 서열 숫자 / 西の力士の当時の序列の数値 */
    Integer getWestRankValue();

    /** 서 선수의 그때 지위 / 西の力士の当時の地位 */
    String getWestKind();

    /** 서 선수의 그때 매수 / 西の力士の当時の枚数 */
    Short getWestNum();

    /** 서 선수의 그때 단 / 西の力士の当時の段 */
    String getWestDivision();
}
