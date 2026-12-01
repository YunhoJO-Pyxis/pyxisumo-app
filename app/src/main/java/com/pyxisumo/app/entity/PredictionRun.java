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
 * 반즈케 예측 한 번 — 표 {@code prediction_run}.
 * <br>番付予想の一回分 — テーブル {@code prediction_run}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "prediction_run")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PredictionRun {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** 예측한 대회 / 予想した場所 */
    @Column(name = "target_basho_id")
    private String targetBashoId;

    /** 근거로 쓴 대회 / 根拠にした場所 */
    @Column(name = "source_basho_id")
    private String sourceBashoId;

    /** 예측 엔진 판 / 予想エンジンの版 */
    @Column(name = "model_version")
    private String modelVersion;

    /** 엔진 설정 (JSONB — 글자로 읽는다) / エンジン設定（JSONB — 文字列で読む） */
    @Column(name = "params")
    private String params;

    /** 만든 시각 / 作成時刻 */
    @Column(name = "created_at")
    private OffsetDateTime createdAt;
}
