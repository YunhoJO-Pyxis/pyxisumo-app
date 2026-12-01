package com.pyxisumo.app.repository.row;

/**
 * 조회 결과 한 줄의 모양 — 헤야 디렉토리 (세키토리 수·SNS).
 * <br>クエリ結果一行の形 — 部屋ディレクトリ（関取数・SNS）。
 *
 * <p>Spring Data JPA 가 SQL 의 별칭(AS "rikishiId" 등)과 같은 이름의 getter 에 값을 넣어 준다.
 * <br>Spring Data JPA が SQL の別名（AS "rikishiId" など）と同じ名前の getter に値を入れる。
 * <p>쓰는 조회 / 使うクエリ: HEYA_LIST (파이썬판 site/queries.py 와 같은 이름 / Python 版と同じ名前)
 */
public interface HeyaCardRow {

    /** 헤야 주소용 이름 / 部屋の URL 用の名前 */
    String getSlug();

    /** 이름 (한국어 → 없으면 일본어·영어) / 名前（韓国語 → なければ日本語・英語） */
    String getName();

    /** 일본어 이름 / 日本語名 */
    String getNameJa();

    /** 영어(로마자) 이름 / 英語（ローマ字）名 */
    String getNameEn();

    /** YouTube 채널 / YouTube チャンネル */
    String getYoutubeChannelId();

    /** X(트위터) 계정 / X（Twitter）アカウント */
    String getTwitterHandle();

    /** Instagram 계정 / Instagram アカウント */
    String getInstagram();

    /** 공식 홈페이지 / 公式サイト */
    String getOfficialUrl();

    /** 현역 소속 수 / 現役の所属数 */
    Long getActiveCount();

    /** 관취 인원 / 関取の人数 */
    Long getSekitoriCount();

    /** 이번 반즈케에 오른 소속 수 / 今回の番付に載った所属数 */
    Long getOnBanzukeCount();
}
