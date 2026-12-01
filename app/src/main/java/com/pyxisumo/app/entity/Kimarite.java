package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 결정수(決まり手) — 표 {@code kimarite}.
 * <br>決まり手 — テーブル {@code kimarite}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "kimarite")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Kimarite {

    /** 코드 (예: yorikiri) / コード */
    @Id
    @Column(name = "code")
    private String code;

    /** 일본어 / 日本語 */
    @Column(name = "name_ja")
    private String nameJa;

    /** 영어 / 英語 */
    @Column(name = "name_en")
    private String nameEn;

    /** 한국어 / 韓国語 */
    @Column(name = "name_ko")
    private String nameKo;

    /** 분류 / 分類 */
    @Column(name = "category")
    private String category;

    /** 설명 (일본어) / 説明（日本語） */
    @Column(name = "desc_ja")
    private String descJa;

    /** 설명 (영어) / 説明（英語） */
    @Column(name = "desc_en")
    private String descEn;

    /** 설명 (한국어) / 説明（韓国語） */
    @Column(name = "desc_ko")
    private String descKo;
}
