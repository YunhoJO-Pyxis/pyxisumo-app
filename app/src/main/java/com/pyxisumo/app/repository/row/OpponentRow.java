package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 선수마다 많이 붙은 상대 20명 (2번 이상).
 * <br>クエリ結果一行の形 — 力士ごとに多く対戦した相手20人（2回以上）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: RIKISHI_OPPONENTS_ALL (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface OpponentRow {

    /** 선수 번호 / 力士番号 */
    Long getRikishiId();

    /** 상대 선수 번호 / 相手の力士番号 */
    Long getOpponentId();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** 역대 대전 수 / 通算の対戦数 */
    Long getBouts();

    /** 승 / 勝 */
    Long getWins();

    /** 패 / 敗 */
    Long getLosses();
}
