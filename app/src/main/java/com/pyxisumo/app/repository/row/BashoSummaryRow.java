package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 반즈케가 있는 대회 목록 (최신순).
 * <br>クエリ結果一行の形 — 番付がある場所の一覧（新しい順）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: BASHO_LIST (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface BashoSummaryRow {

    /** 번호 / 番号 */
    String getId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 개최지 / 開催地 */
    String getVenue();

    /** 초일 (YYYY-MM-DD) / 初日 */
    String getStartDate();

    /** 센슈라쿠 / 千秋楽 */
    String getEndDate();

    /** 상태 upcoming / ongoing / finished / 状態 */
    String getStatus();

    /** 반즈케 인원 (마쿠시타 아래 포함) / 番付人数（幕下以下含む） */
    Long getEntryCount();

    /** 치른 경기 수 (승+패+휴) / 消化した取組数 */
    Long getPlayed();

    /** 관취 인원 / 関取の人数 */
    Long getSekitoriCount();
}
