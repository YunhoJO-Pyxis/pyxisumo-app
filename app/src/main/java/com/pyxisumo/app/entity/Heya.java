package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 헤야(相撲部屋) — 표 {@code heya}.
 * <br>相撲部屋 — テーブル {@code heya}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "heya")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Heya {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** 주소용 이름 (예: nishonoseki) / URL 用の名前 */
    @Column(name = "slug")
    private String slug;

    /** 일본어 이름 / 日本語名 */
    @Column(name = "name_ja")
    private String nameJa;

    /** 가나 읽기 / かな読み */
    @Column(name = "name_kana")
    private String nameKana;

    /** 영어 이름 / 英語名 */
    @Column(name = "name_en")
    private String nameEn;

    /** 한국어 이름 / 韓国語名 */
    @Column(name = "name_ko")
    private String nameKo;

    /** 일문 (지금은 화면이 ichimon 표로 정한다) / 一門 */
    @Column(name = "ichimon")
    private String ichimon;

    /** YouTube 채널 / YouTube チャンネル */
    @Column(name = "youtube_channel_id")
    private String youtubeChannelId;

    /** YouTube 업로드 목록 / YouTube アップロード一覧 */
    @Column(name = "youtube_uploads_id")
    private String youtubeUploadsId;

    /** X(트위터) 계정 / X アカウント */
    @Column(name = "x_handle")
    private String twitterHandle;

    /** Instagram 계정 / Instagram アカウント */
    @Column(name = "instagram")
    private String instagram;

    /** 공식 홈페이지 / 公式サイト */
    @Column(name = "official_url")
    private String officialUrl;

    /** 없어진 날 / 閉鎖日 */
    @Column(name = "closed_on")
    private LocalDate closedOn;

    /** 고친 시각 / 更新時刻 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
