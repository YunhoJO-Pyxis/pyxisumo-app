package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Division;
import com.pyxisumo.core.rank.Rank;
import com.pyxisumo.core.rank.RankKind;
import com.pyxisumo.core.rank.Side;

/**
 * banzuke_entry 한 행 — 과거 반즈케 학습(History·LowerTable)의 입력.
 * <br>banzuke_entry の一行 — 過去の番付の学習（History・LowerTable）の入力。
 *
 * @param bashoId   대회 'YYYYMM' / 場所
 * @param rikishiId 선수 번호 / 力士番号
 * @param division  단 (문자열 그대로) / 段（文字列のまま）
 * @param kind      지위 종류 / 地位の種類
 * @param num       매수 (없으면 null) / 枚数
 * @param side      동서 / 東西
 * @param wins      승 / 勝
 * @param losses    패 / 敗
 * @param absences  휴 / 休
 */
public record EntryRow(String bashoId, long rikishiId, String division, String kind, Integer num,
                       String side, int wins, int losses, int absences) {

    /**
     * 지위로 바꾼다. 이상한 지위(마쿠우치인데 번호 지위 등)는 null — 학습에서 건너뛴다.
     * <br>地位に変換する。おかしな地位は null — 学習で飛ばす。
     * 매수가 없거나 0 이면 1 (파이썬의 'num or 1') / 枚数がないか 0 なら 1
     */
    public Rank rank() {
        try {
            int n = num == null || num == 0 ? 1 : num;
            return new Rank(Division.valueOf(division), RankKind.valueOf(kind), n, "W".equals(side) ? Side.W : Side.E);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
