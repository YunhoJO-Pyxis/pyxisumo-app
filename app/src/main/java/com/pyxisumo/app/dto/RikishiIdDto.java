package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.RikishiIdRow;

/**
 * 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람).
 * <br>力士ページが作られる id（番付に載ったことがある人）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param id 번호 / 番号
 */
public record RikishiIdDto(
        Long id) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static RikishiIdDto from(RikishiIdRow r) {
        return new RikishiIdDto(
            r.getId());
    }
}
