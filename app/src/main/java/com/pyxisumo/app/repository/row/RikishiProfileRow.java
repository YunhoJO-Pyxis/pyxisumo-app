package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 선수 프로필 (최고 지위·통산 성적 포함).
 * <br>クエリ結果一行の形 — 力士プロフィール（最高位・通算成績付き）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: PROFILE_RIKISHI (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface RikishiProfileRow {

    /** 번호 / 番号 */
    Long getId();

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

    /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
    String getHeyaSlug();

    /** 출신지 / 出身地 */
    String getShusshin();

    /** 키 cm / 身長 cm */
    String getHeightCm();

    /** 몸무게 kg / 体重 kg */
    String getWeightKg();

    /** 생년월일 / 生年月日 */
    String getBirthDate();

    /** 첫 대회 / 初土俵の場所 */
    String getDebutBasho();

    /** 은퇴 대회 / 引退の場所 */
    String getRetiredBasho();

    /** 반즈케에 오른 대회 수 / 番付に載った場所数 */
    Long getCareerBasho();

    /** 최고 지위 서열 숫자 / 最高位の序列の数値 */
    Integer getBestRankValue();

    /** 최고 지위 원문 / 最高位の原文 */
    String getBestRankLabel();

    /** 최고 지위 / 最高位 */
    String getBestKind();

    /** 최고 지위 매수 / 最高位の枚数 */
    Short getBestNum();

    /** 최고 지위 동서 / 最高位の東西 */
    String getBestSide();

    /** 최고 지위의 단 / 最高位の段 */
    String getBestDivision();

    /** 통산 승 / 通算の勝ち */
    Long getTotalWins();

    /** 통산 패 / 通算の負け */
    Long getTotalLosses();

    /** 통산 휴 / 通算の休み */
    Long getTotalAbsences();

    /** 가장 최근 대회 / 最新の場所 */
    String getLastBasho();
}
