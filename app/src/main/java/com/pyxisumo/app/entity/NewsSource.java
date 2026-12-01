package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 뉴스 출처 (아직 화면에 쓰지 않음) — 표 {@code news_source}.
 * <br>ニュースの出典（まだ画面では使わない） — テーブル {@code news_source}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "news_source")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NewsSource {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** 이름표 / 識別名 */
    @Column(name = "slug")
    private String slug;

    /** 이름 / 名前 */
    @Column(name = "name")
    private String name;

    /** RSS 주소 / RSS アドレス */
    @Column(name = "rss_url")
    private String rssUrl;

    /** 사이트 / サイト */
    @Column(name = "site_url")
    private String siteUrl;

    /** 언어 / 言語 */
    @Column(name = "lang")
    private String lang;

    /** 써도 되는가 (저작권 확인) / 使ってよいか（著作権確認） */
    @Column(name = "allowed")
    private Boolean allowed;

    /** 이용 조건 메모 / 利用条件のメモ */
    @Column(name = "license_note")
    private String licenseNote;

    /** 확인한 날 / 確認日 */
    @Column(name = "checked_on")
    private LocalDate checkedOn;
}
