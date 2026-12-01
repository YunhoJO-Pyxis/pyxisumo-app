package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 예측 채점 결과 (실제 반즈케 발표 뒤) — 표 {@code prediction_accuracy}.
 * <br>予想の採点結果（実際の番付発表後） — テーブル {@code prediction_accuracy}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "prediction_accuracy")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PredictionAccuracy {

    /** 예측 번호 / 予想番号 */
    @Id
    @Column(name = "run_id")
    private Long runId;

    /** 채점한 시각 / 採点時刻 */
    @Column(name = "evaluated_at")
    private OffsetDateTime evaluatedAt;

    /** 채점한 인원 / 採点人数 */
    @Column(name = "n_rikishi")
    private Integer nRikishi;

    /** 완전 일치 비율 / 完全一致の割合 */
    @Column(name = "exact_rate")
    private BigDecimal exactRate;

    /** ±1매 이내 비율 / ±1枚以内の割合 */
    @Column(name = "within1_rate")
    private BigDecimal within1Rate;

    /** 평균 오차 (매) / 平均誤差（枚） */
    @Column(name = "mae_ranks")
    private BigDecimal maeRanks;

    /** 단 일치 비율 / 段の一致割合 */
    @Column(name = "division_correct")
    private BigDecimal divisionCorrect;
}
