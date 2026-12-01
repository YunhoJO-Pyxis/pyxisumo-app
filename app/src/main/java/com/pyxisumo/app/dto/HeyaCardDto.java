package com.pyxisumo.app.dto;

import com.pyxisumo.app.repository.row.HeyaCardRow;

/**
 * 헤야 디렉토리 (세키토리 수·SNS).
 * <br>部屋ディレクトリ（関取数・SNS）。
 *
 * <p>화면(web)이 받는 JSON 한 줄이자 REST API 응답의 모양이다 (필드 이름이 그대로 JSON 키가 된다).
 * <br>画面（web）が受け取る JSON 一行であり、REST API 応答の形でもある（フィールド名がそのまま JSON のキーになる）。
 *
 * @param slug 헤야 주소용 이름 / 部屋の URL 用の名前
 * @param name 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語）
 * @param nameJa 일본어 이름 / 日本語名
 * @param nameEn 영어(로마자) 이름 / 英語（ローマ字）名
 * @param youtubeChannelId YouTube 채널 / YouTube チャンネル
 * @param twitterHandle X(트위터) 계정 / X（Twitter）アカウント
 * @param instagram Instagram 계정 / Instagram アカウント
 * @param officialUrl 공식 홈페이지 / 公式サイト
 * @param activeCount 현역 소속 수 / 現役の所属数
 * @param sekitoriCount 관취 인원 / 関取の人数
 * @param onBanzukeCount 이번 반즈케에 오른 소속 수 / 今回の番付に載った所属数
 */
public record HeyaCardDto(
        String slug,
        String name,
        String nameJa,
        String nameEn,
        String youtubeChannelId,
        String twitterHandle,
        String instagram,
        String officialUrl,
        Long activeCount,
        Long sekitoriCount,
        Long onBanzukeCount) {

    /** 조회 결과 한 줄 → DTO / クエリ結果一行 → DTO */
    public static HeyaCardDto from(HeyaCardRow r) {
        return new HeyaCardDto(
            r.getSlug(),
            r.getName(),
            r.getNameJa(),
            r.getNameEn(),
            r.getYoutubeChannelId(),
            r.getTwitterHandle(),
            r.getInstagram(),
            r.getOfficialUrl(),
            r.getActiveCount(),
            r.getSekitoriCount(),
            r.getOnBanzukeCount());
    }
}
