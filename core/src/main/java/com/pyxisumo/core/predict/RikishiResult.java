package com.pyxisumo.core.predict;

import com.pyxisumo.core.rank.Rank;

/**
 * 근거 대회에서 한 리키시의 지위와 성적 — 예측 엔진의 입력.
 * <br>根拠の場所での力士一人の地位と成績 — 予想エンジンの入力。
 *
 * @param rikishiId    선수 번호 / 力士番号
 * @param rank         근거 대회의 지위 / 根拠場所の地位
 * @param wins         승 / 勝
 * @param losses       패 / 敗
 * @param absences     휴 / 休
 * @param ozekiState   오제키 상태 (番付編成要領 8조) / 大関の状態（番付編成要領第8条）
 * @param sanyaku3Wins 직전 3대회 합계 승수 (없으면 null) / 直近3場所の合計勝ち数（なければ null）
 * @param sanyaku3All  3대회 연속 산야쿠였나 / 3場所連続で三役だったか
 * @param yusho        이번 대회 마쿠우치 우승 / 今場所の幕内優勝
 * @param retired      은퇴 — 반즈케에서 뺀다 / 引退 — 番付から外す
 *
 * <p>파이썬 원본: pyxisumo/predict.py 의 RikishiResult
 */
public record RikishiResult(long rikishiId, Rank rank, int wins, int losses, int absences,
                            OzekiState ozekiState, Integer sanyaku3Wins, boolean sanyaku3All,
                            boolean yusho, boolean retired) {

    /** 오제키 상태 / 大関の状態 */
    public enum OzekiState {
        /** 보통 / 通常 */
        NORMAL,
        /** 카도반 — 직전 대회를 마케코시로 마친 오제키 / 角番 — 前の場所を負け越した大関 */
        KADOBAN,
        /** 직전 대회에 오제키에서 내려온 세키와케 (10승이면 복귀) / 前場所に大関から落ちた関脇（10勝で復帰） */
        RETURNING
    }

    /** 성적만 있는 간단한 입력 (하위 단용) / 成績だけの簡単な入力（下位の段用） */
    public static RikishiResult simple(long id, Rank rank, int w, int l, int a, boolean retired) {
        return new RikishiResult(id, rank, w, l, a, OzekiState.NORMAL, null, false, false, retired);
    }

    /** 勝ち越し点 — 휴장은 패로 센다 (공상 제도는 2004년 폐지) / 休場は負けとして数える */
    public int net() {
        return wins - (losses + absences);
    }

    /** 전휴 / 全休 */
    public boolean fullKyujo() {
        return wins == 0 && absences >= 15;
    }

    /** 카치코시 / 勝ち越し */
    public boolean kachikoshi() {
        return net() > 0;
    }

    /** 매수 (없으면 99 — 파이썬의 'num or 99') / 枚数（なければ 99） */
    int numOr99() {
        return rank.num() == null ? 99 : rank.num();
    }
}
