package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.OpponentRow;

/**
 * 선수마다 많이 붙은 상대 20명 (2번 이상).
 * <br>力士ごとに多く対戦した相手20人（2回以上）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiId 선수 번호 / 力士番号
 * @param opponentId 상대 선수 번호 / 相手の力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param bouts 역대 대전 수 / 通算の対戦数
 * @param wins 승 / 勝
 * @param losses 패 / 敗
 */
public record OpponentDto(
        Long rikishiId,
        Long opponentId,
        String name,
        String nameJa,
        String nameEn,
        Long bouts,
        Long wins,
        Long losses) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static OpponentDto from(OpponentRow r) {
        return new OpponentDto(
            r.getRikishiId(),
            r.getOpponentId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getBouts(),
            r.getWins(),
            r.getLosses());
    }
}
