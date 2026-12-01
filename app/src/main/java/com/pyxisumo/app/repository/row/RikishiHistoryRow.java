package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터).
 * <br>クエリ結果一行の形 — 全力士の場所別の地位・成績（力士別、新しい場所から）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: RIKISHI_HISTORY_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface RikishiHistoryRow {

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 대회 번호 (YYYYMM) / 場所番号（YYYYMM） */
    String getBashoId();

    /** 대회 이름 / 場所名 */
    String getBashoName();

    /** 지위 원문 (API) / 地位の原文（API） */
    String getRankLabel();

    /** 서열 숫자 (작을수록 위) / 序列の数値（小さいほど上） */
    Integer getRankValue();

    /** 단 (Makuuchi …) / 段 */
    String getDivision();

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

    /** 동서 E / W / 東西 */
    String getSide();
}
