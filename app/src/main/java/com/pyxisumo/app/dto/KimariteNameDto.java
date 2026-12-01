package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.KimariteNameRow;

/**
 * 결정수 이름표 (세 언어).
 * <br>決まり手の名前（三言語）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param code 결정수 코드 / 決まり手コード
 * @param nameKo 한국어 이름 / 韓国語名
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 */
public record KimariteNameDto(
        String code,
        String nameKo,
        String nameJa,
        String nameEn) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static KimariteNameDto from(KimariteNameRow r) {
        return new KimariteNameDto(
            r.getCode(),
            r.getNameKo(),
            r.getNameJa(),
            r.getNameEn());
    }
}
