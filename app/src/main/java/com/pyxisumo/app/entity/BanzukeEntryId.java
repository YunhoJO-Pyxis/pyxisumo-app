package com.pyxisumo.app.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * BanzukeEntry 의 열쇠 (bashoId, rikishiId).
 * <br>BanzukeEntry の主キー。
 *
 * <p>JPA 규칙: 필드 이름이 BanzukeEntry 의 @Id 필드와 같아야 하고, equals·hashCode 가 있어야 한다.
 * <br>JPA の決まり: フィールド名が BanzukeEntry の @Id と同じで、equals・hashCode が必要。
 */
public class BanzukeEntryId implements Serializable {

    /** 대회 번호 / 場所番号 */
    private String bashoId;

    /** 선수 번호 / 力士番号 */
    private Long rikishiId;

    /** JPA 가 쓰는 빈 생성자 / JPA が使う空のコンストラクタ */
    public BanzukeEntryId() {
    }

    public BanzukeEntryId(String bashoId, Long rikishiId) {
        this.bashoId = bashoId;
        this.rikishiId = rikishiId;
    }

    public String getBashoId() {
        return bashoId;
    }

    public Long getRikishiId() {
        return rikishiId;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof BanzukeEntryId o)) return false;
        return Objects.equals(bashoId, o.bashoId) && Objects.equals(rikishiId, o.rikishiId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bashoId, rikishiId);
    }
}
