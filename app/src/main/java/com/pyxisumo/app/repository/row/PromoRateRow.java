package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년).
 * <br>クエリ結果一行の形 — 幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: PROMO_RATES (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface PromoRateRow {

    /** 매수 / 枚数 */
    Short getRankNum();

    /** 승 / 勝 */
    Short getWins();

    /** 다음 대회에 쥬료 이상이었던 수 / 翌場所十両以上だった数 */
    Long getUp();

    /** 개수 / 件数 */
    Long getN();
}
