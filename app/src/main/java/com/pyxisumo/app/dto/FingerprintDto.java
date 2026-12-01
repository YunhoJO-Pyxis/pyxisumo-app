package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.FingerprintRow;

/**
 * 그 대회 자료의 지문 (바뀌면 달라진다).
 * <br>その場所のデータの指紋（変われば変わる）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param stamp 자료 지문 (md5) / データの指紋（md5）
 */
public record FingerprintDto(
        String stamp) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static FingerprintDto from(FingerprintRow r) {
        return new FingerprintDto(
            r.getStamp());
    }
}
