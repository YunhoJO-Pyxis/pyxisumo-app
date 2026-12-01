package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 헤야 YouTube 영상 — 표 {@code heya_video}.
 * <br>部屋の YouTube 動画 — テーブル {@code heya_video}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "heya_video")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class HeyaVideo {

    /** 영상 번호 / 動画番号 */
    @Id
    @Column(name = "video_id")
    private String videoId;

    /** 헤야 번호 / 部屋番号 */
    @Column(name = "heya_id")
    private Long heyaId;

    /** 제목 / タイトル */
    @Column(name = "title")
    private String title;

    /** 게시 시각 / 公開時刻 */
    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    /** 미리보기 그림 / サムネイル */
    @Column(name = "thumbnail_url")
    private String thumbnailUrl;

    /** 길이 (초) / 長さ（秒） */
    @Column(name = "duration_s")
    private Integer durationS;

    /** 받은 시각 / 取得時刻 */
    @Column(name = "fetched_at")
    private OffsetDateTime fetchedAt;
}
