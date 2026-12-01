package com.pyxisumo.app.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * PredictionEntry 의 열쇠 (runId, rikishiId).
 * <br>PredictionEntry の主キー。
 *
 * <p>JPA 규칙: 필드 이름이 PredictionEntry 의 @Id 필드와 같아야 하고, equals·hashCode 가 있어야 한다.
 * <br>JPA の決まり: フィールド名が PredictionEntry の @Id と同じで、equals・hashCode が必要。
 */
public class PredictionEntryId implements Serializable {

    /** 예측 번호 (prediction_run.id) / 予想番号 */
    private Long runId;

    /** 선수 번호 / 力士番号 */
    private Long rikishiId;

    /** JPA 가 쓰는 빈 생성자 / JPA が使う空のコンストラクタ */
    public PredictionEntryId() {
    }

    public PredictionEntryId(Long runId, Long rikishiId) {
        this.runId = runId;
        this.rikishiId = rikishiId;
    }

    public Long getRunId() {
        return runId;
    }

    public Long getRikishiId() {
        return rikishiId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof PredictionEntryId o)) return false;
        return Objects.equals(runId, o.runId) && Objects.equals(rikishiId, o.rikishiId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(runId, rikishiId);
    }
}
