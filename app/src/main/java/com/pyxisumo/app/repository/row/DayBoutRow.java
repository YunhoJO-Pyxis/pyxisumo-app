package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함).
 * <br>クエリ結果一行の形 — 一日分の関取の取組（両力士の当時の地位・対戦成績付き）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: TORIKUMI_DAY (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface DayBoutRow {

    /** 단 (Makuuchi …) / 段 */
    String getDivision();

    /** 그날 그 단의 경기 순서 / その日その段の取組順 */
    Short getMatchNo();

    /** 동 선수 번호 / 東の力士番号 */
    Long getEastId();

    /** 동 선수 이름 / 東の力士名 */
    String getEastName();

    /** 동 선수 일본어 이름 / 東の力士の日本語名 */
    String getEastNameJa();

    /** 동 선수 영어 이름 / 東の力士の英語名 */
    String getEastNameEn();

    /** 동 선수의 그때 단 / 東の力士の当時の段 */
    String getEastDivision();

    /** 동 선수의 그때 지위 / 東の力士の当時の地位 */
    String getEastKind();

    /** 동 선수의 그때 매수 / 東の力士の当時の枚数 */
    Short getEastNum();

    /** 동 선수의 그때 동서 / 東の力士の当時の東西 */
    String getEastSide();

    /** 서 선수 번호 / 西の力士番号 */
    Long getWestId();

    /** 서 선수 이름 / 西の力士名 */
    String getWestName();

    /** 서 선수 일본어 이름 / 西の力士の日本語名 */
    String getWestNameJa();

    /** 서 선수 영어 이름 / 西の力士の英語名 */
    String getWestNameEn();

    /** 서 선수의 그때 단 / 西の力士の当時の段 */
    String getWestDivision();

    /** 서 선수의 그때 지위 / 西の力士の当時の地位 */
    String getWestKind();

    /** 서 선수의 그때 매수 / 西の力士の当時の枚数 */
    Short getWestNum();

    /** 서 선수의 그때 동서 / 西の力士の当時の東西 */
    String getWestSide();

    /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
    Long getWinnerId();

    /** 결정수 (한국어) / 決まり手（韓国語） */
    String getKimariteKo();

    /** 결정수 (일본어) / 決まり手（日本語） */
    String getKimariteJa();

    /** 결정수 (영어) / 決まり手（英語） */
    String getKimariteEn();

    /** 부전(不戦)인가 / 不戦か */
    Boolean getIsFusen();

    /** 역대 대전 수 / 通算の対戦数 */
    Long getBouts();

    /** 동(東) 선수의 역대 승 / 東の力士の通算勝ち */
    Long getEastWins();

    /** 서(西) 선수의 역대 승 / 西の力士の通算勝ち */
    Long getWestWins();

    /** 동 선수의 Sumo-API 번호 / 東の力士の Sumo-API 番号 */
    Integer getEastApiId();

    /** 서 선수의 Sumo-API 번호 / 西の力士の Sumo-API 番号 */
    Integer getWestApiId();
}
