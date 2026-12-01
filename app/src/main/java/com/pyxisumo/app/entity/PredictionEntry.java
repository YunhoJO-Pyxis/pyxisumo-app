package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 예측 한 줄 — 한 선수의 예상 지위 — 표 {@code prediction_entry}.
 * <br>予想一行 — 一力士の予想地位 — テーブル {@code prediction_entry}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 * <p>열쇠가 여러 칸이라 {@link PredictionEntryId} 로 묶는다 / 主キーが複数列なので PredictionEntryId でまとめる。
 */
@Entity
@Immutable
@Table(name = "prediction_entry")
@IdClass(PredictionEntryId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PredictionEntry {

    /** 예측 번호 (prediction_run.id) / 予想番号 */
    @Id
    @Column(name = "run_id")
    private Long runId;

    /** 선수 번호 / 力士番号 */
    @Id
    @Column(name = "rikishi_id")
    private Long rikishiId;

    /** 예상 단 / 予想の段 */
    @Column(name = "division")
    private String division;

    /** 예상 지위 / 予想の地位 */
    @Column(name = "rank_kind")
    private String rankKind;

    /** 예상 매수 / 予想の枚数 */
    @Column(name = "rank_num")
    private Integer rankNum;

    /** 예상 동서 / 予想の東西 */
    @Column(name = "side")
    private String side;

    /** 예상 서열 숫자 — DB 가 계산 / 予想の序列数値 — DB が計算 */
    @Column(name = "pred_rank_value", insertable = false, updatable = false)
    private Integer predRankValue;

    /** 확신도 0~1 / 確信度 */
    @Column(name = "confidence")
    private BigDecimal confidence;

    /** 근거 코드 / 根拠コード */
    @Column(name = "basis")
    private String basis;
}
