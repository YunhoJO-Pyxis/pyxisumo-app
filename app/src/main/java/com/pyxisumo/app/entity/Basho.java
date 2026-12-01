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
 * 대회(本場所) — 번호는 YYYYMM — 표 {@code basho}.
 * <br>本場所 — 番号は YYYYMM — テーブル {@code basho}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "basho")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Basho {

    /** 대회 번호 (예: 202611) / 場所番号 */
    @Id
    @Column(name = "id")
    private String id;

    /** 일본어 이름 (예: 九州場所) / 日本語名 */
    @Column(name = "name_ja")
    private String nameJa;

    /** 한국어 이름 / 韓国語名 */
    @Column(name = "name_ko")
    private String nameKo;

    /** 개최지 / 開催地 */
    @Column(name = "venue")
    private String venue;

    /** 도시 / 都市 */
    @Column(name = "city")
    private String city;

    /** 반즈케 발표일 / 番付発表日 */
    @Column(name = "banzuke_released_on")
    private LocalDate banzukeReleasedOn;

    /** 초일 / 初日 */
    @Column(name = "start_date")
    private LocalDate startDate;

    /** 센슈라쿠 / 千秋楽 */
    @Column(name = "end_date")
    private LocalDate endDate;

    /** 고친 시각 / 更新時刻 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
