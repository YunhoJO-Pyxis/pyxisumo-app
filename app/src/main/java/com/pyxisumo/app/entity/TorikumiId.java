package com.pyxisumo.app.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Torikumi 의 열쇠 (bashoId, day, division, matchNo).
 * <br>Torikumi の主キー。
 *
 * <p>JPA 규칙: 필드 이름이 Torikumi 의 @Id 필드와 같아야 하고, equals·hashCode 가 있어야 한다.
 * <br>JPA の決まり: フィールド名が Torikumi の @Id と同じで、equals・hashCode が必要。
 */
public class TorikumiId implements Serializable {

    /** 대회 번호 / 場所番号 */
    private String bashoId;

    /** 며칠째 (1~15) / 何日目 */
    private Integer day;

    /** 단 / 段 */
    private String division;

    /** 그날 그 단의 순서 / その日その段の順番 */
    private Integer matchNo;

    /** JPA 가 쓰는 빈 생성자 / JPA が使う空のコンストラクタ */
    public TorikumiId() {
    }

    public TorikumiId(String bashoId, Integer day, String division, Integer matchNo) {
        this.bashoId = bashoId;
        this.day = day;
        this.division = division;
        this.matchNo = matchNo;
    }

    public String getBashoId() {
        return bashoId;
    }

    public Integer getDay() {
        return day;
    }

    public String getDivision() {
        return division;
    }

    public Integer getMatchNo() {
        return matchNo;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof TorikumiId o)) return false;
        return Objects.equals(bashoId, o.bashoId) && Objects.equals(day, o.day) && Objects.equals(division, o.division) && Objects.equals(matchNo, o.matchNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bashoId, day, division, matchNo);
    }
}
