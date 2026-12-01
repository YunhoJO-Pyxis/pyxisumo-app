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
 * 뉴스 한 건 (제목과 링크만) — 표 {@code news_item}.
 * <br>ニュース一件（見出しとリンクのみ） — テーブル {@code news_item}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "news_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NewsItem {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** 출처 번호 / 出典番号 */
    @Column(name = "source_id")
    private Long sourceId;

    /** 주소 / アドレス */
    @Column(name = "url")
    private String url;

    /** 원래 제목 / 元の見出し */
    @Column(name = "title_orig")
    private String titleOrig;

    /** 언어 / 言語 */
    @Column(name = "lang")
    private String lang;

    /** 게시 시각 / 公開時刻 */
    @Column(name = "published_at")
    private OffsetDateTime publishedAt;

    /** 받은 시각 / 取得時刻 */
    @Column(name = "fetched_at")
    private OffsetDateTime fetchedAt;

    /** 관련 선수 번호 / 関連力士番号 */
    @Column(name = "rikishi_id")
    private Long rikishiId;
}
