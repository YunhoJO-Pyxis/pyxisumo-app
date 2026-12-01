package com.pyxisumo.app.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * IngestCheckpoint 의 열쇠 (task, item).
 * <br>IngestCheckpoint の主キー。
 *
 * <p>JPA 규칙: 필드 이름이 IngestCheckpoint 의 @Id 필드와 같아야 하고, equals·hashCode 가 있어야 한다.
 * <br>JPA の決まり: フィールド名が IngestCheckpoint の @Id と同じで、equals・hashCode が必要。
 */
public class IngestCheckpointId implements Serializable {

    /** 작업 이름 / 作業名 */
    private String task;

    /** 대상 (예: 대회 번호) / 対象（例: 場所番号） */
    private String item;

    /** JPA 가 쓰는 빈 생성자 / JPA が使う空のコンストラクタ */
    public IngestCheckpointId() {
    }

    public IngestCheckpointId(String task, String item) {
        this.task = task;
        this.item = item;
    }

    public String getTask() {
        return task;
    }

    public String getItem() {
        return item;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof IngestCheckpointId o)) return false;
        return Objects.equals(task, o.task) && Objects.equals(item, o.item);
    }

    @Override
    public int hashCode() {
        return Objects.hash(task, item);
    }
}
