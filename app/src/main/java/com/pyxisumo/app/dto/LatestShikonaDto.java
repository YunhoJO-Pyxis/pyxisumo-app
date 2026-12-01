package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.LatestShikonaRow;

/**
 * 선수마다 가장 최근 시코나.
 * <br>力士ごとの最新の四股名。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param rikishiId 선수 번호 / 力士番号
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 */
public record LatestShikonaDto(
        Long rikishiId,
        String name,
        String nameJa,
        String nameEn) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static LatestShikonaDto from(LatestShikonaRow r) {
        return new LatestShikonaDto(
            r.getRikishiId(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn());
    }
}
