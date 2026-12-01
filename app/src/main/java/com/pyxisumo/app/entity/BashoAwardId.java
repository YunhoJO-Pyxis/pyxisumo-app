package com.pyxisumo.app.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * BashoAward 의 열쇠 (bashoId, rikishiId, award, division).
 * <br>BashoAward の主キー。
 *
 * <p>JPA 규칙: 필드 이름이 BashoAward 의 @Id 필드와 같아야 하고, equals·hashCode 가 있어야 한다.
 * <br>JPA の決まり: フィールド名が BashoAward の @Id と同じで、equals・hashCode が必要。
 */
public class BashoAwardId implements Serializable {

    /** 대회 번호 / 場所番号 */
    private String bashoId;

    /** 선수 번호 / 力士番号 */
    private Long rikishiId;

    /** 상 (yusho / jun_yusho / shukun / kanto / gino) / 賞 */
    private String award;

    /** 단 (우승은 단마다 있다) / 段（優勝は段ごと） */
    private String division;

    /** JPA 가 쓰는 빈 생성자 / JPA が使う空のコンストラクタ */
    public BashoAwardId() {
    }

    public BashoAwardId(String bashoId, Long rikishiId, String award, String division) {
        this.bashoId = bashoId;
        this.rikishiId = rikishiId;
        this.award = award;
        this.division = division;
    }

    public String getBashoId() {
        return bashoId;
    }

    public Long getRikishiId() {
        return rikishiId;
    }

    public String getAward() {
        return award;
    }

    public String getDivision() {
        return division;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof BashoAwardId o)) return false;
        return Objects.equals(bashoId, o.bashoId) && Objects.equals(rikishiId, o.rikishiId) && Objects.equals(award, o.award) && Objects.equals(division, o.division);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bashoId, rikishiId, award, division);
    }
}
