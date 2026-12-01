package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 선수(力士) — 이름은 shikona 표에 따로 있다 — 표 {@code rikishi}.
 * <br>力士 — 名前は shikona 表に別にある — テーブル {@code rikishi}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "rikishi")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Rikishi {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** Sumo-API 의 선수 번호 / Sumo-API の力士番号 */
    @Column(name = "sumo_api_id")
    private Integer sumoApiId;

    /** 협회 번호 / 協会の番号 */
    @Column(name = "nsk_id")
    private String nskId;

    /** 생년월일 / 生年月日 */
    @Column(name = "birth_date")
    private LocalDate birthDate;

    /** 출신지 / 出身地 */
    @Column(name = "shusshin")
    private String shusshin;

    /** 출신지 (한국어) / 出身地（韓国語） */
    @Column(name = "shusshin_ko")
    private String shusshinKo;

    /** 키 cm / 身長 cm */
    @Column(name = "height_cm")
    private BigDecimal heightCm;

    /** 몸무게 kg / 体重 kg */
    @Column(name = "weight_kg")
    private BigDecimal weightKg;

    /** 소속 헤야 번호 (heya.id) / 所属部屋の番号 */
    @Column(name = "heya_id")
    private Long heyaId;

    /** 첫 대회 (YYYYMM) / 初土俵の場所 */
    @Column(name = "debut_basho")
    private String debutBasho;

    /** 은퇴 대회 (현역이면 null) / 引退の場所（現役なら null） */
    @Column(name = "retired_basho")
    private String retiredBasho;

    /** 만든 시각 / 作成時刻 */
    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    /** 고친 시각 / 更新時刻 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
