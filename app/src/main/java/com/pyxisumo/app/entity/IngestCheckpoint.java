package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 자료 받기 진행 기록 (끊겼을 때 이어 받기용) — 표 {@code ingest_checkpoint}.
 * <br>データ取得の進行記録（中断時の再開用） — テーブル {@code ingest_checkpoint}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 * <p>열쇠가 여러 칸이라 {@link IngestCheckpointId} 로 묶는다 / 主キーが複数列なので IngestCheckpointId でまとめる。
 */
@Entity
@Immutable
@Table(name = "ingest_checkpoint")
@IdClass(IngestCheckpointId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IngestCheckpoint {

    /** 작업 이름 / 作業名 */
    @Id
    @Column(name = "task")
    private String task;

    /** 대상 (예: 대회 번호) / 対象（例: 場所番号） */
    @Id
    @Column(name = "item")
    private String item;

    /** done / failed / running / 状態 */
    @Column(name = "status")
    private String status;

    /** 쓴 줄 수 / 書いた行数 */
    @Column(name = "rows_affected")
    private Integer rowsAffected;

    /** 실패 이유 / 失敗理由 */
    @Column(name = "error")
    private String error;

    /** 시작 시각 / 開始時刻 */
    @Column(name = "started_at")
    private OffsetDateTime startedAt;

    /** 고친 시각 / 更新時刻 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
