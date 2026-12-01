package com.pyxisumo.app.repository.row;

import java.math.BigDecimal;

/**
 * 조회 결과 한 줄의 모양 — 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위).
 * <br>クエリ結果一行の形 — 予想一行ずつ（直前の地位・成績、発表後は実際の地位）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: PREDICTION_ENTRIES (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface PredictionLineRow {

    /** 예상 지위의 서열 숫자 / 予想地位の序列の数値 */
    Integer getPredRankValue();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();

    /** 지위 (Yokozuna … Numbered) / 地位 */
    String getRankKind();

    /** 매수 / 枚数 */
    Short getRankNum();

    /** 동서 E / W / 東西 */
    String getSide();

    /** 확신도 0~1 / 確信度 0〜1 */
    BigDecimal getConfidence();

    /** 근거 코드 / 根拠コード */
    String getBasis();

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** 헤야 이름 (한국어 → …) / 部屋名（韓国語 → …） */
    String getHeya();

    /** 헤야 일본어 이름 / 部屋の日本語名 */
    String getHeyaJa();

    /** 헤야 영어 이름 / 部屋の英語名 */
    String getHeyaEn();

    /** 직전 대회 지위 원문 / 前場所の地位の原文 */
    String getPrevRankLabel();

    /** 승 / 勝 */
    Short getWins();

    /** 패 / 敗 */
    Short getLosses();

    /** 휴 / 休 */
    Short getAbsences();

    /** 직전 지위 / 前場所の地位 */
    String getPrevKind();

    /** 직전 매수 / 前場所の枚数 */
    Short getPrevNum();

    /** 직전 동서 / 前場所の東西 */
    String getPrevSide();

    /** 직전 단 / 前場所の段 */
    String getPrevDivision();

    /** 실제 지위 (발표 전이면 null) / 実際の地位（発表前は null） */
    String getActKind();

    /** 실제 매수 / 実際の枚数 */
    Short getActNum();

    /** 실제 동서 / 実際の東西 */
    String getActSide();

    /** 실제 단 / 実際の段 */
    String getActDivision();

    /** 실제 지위 원문 / 実際の地位の原文 */
    String getActLabel();

    /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
    String getHeyaSlug();
}
