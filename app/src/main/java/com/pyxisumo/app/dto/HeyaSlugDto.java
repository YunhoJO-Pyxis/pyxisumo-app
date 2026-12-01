package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.HeyaSlugRow;

/**
 * 최신 예측에 선수가 있는 헤야.
 * <br>最新の予想に力士がいる部屋。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param slug 헤야 주소용 이름 / 部屋の URL 用の名前
 */
public record HeyaSlugDto(
        String slug) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static HeyaSlugDto from(HeyaSlugRow r) {
        return new HeyaSlugDto(
            r.getSlug());
    }
}
