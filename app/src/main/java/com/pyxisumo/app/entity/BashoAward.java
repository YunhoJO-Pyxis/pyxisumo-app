package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 우승·삼상 — 표 {@code basho_award}.
 * <br>優勝・三賞 — テーブル {@code basho_award}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 * <p>열쇠가 여러 칸이라 {@link BashoAwardId} 로 묶는다 / 主キーが複数列なので BashoAwardId でまとめる。
 */
@Entity
@Immutable
@Table(name = "basho_award")
@IdClass(BashoAwardId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BashoAward {

    /** 대회 번호 / 場所番号 */
    @Id
    @Column(name = "basho_id")
    private String bashoId;

    /** 선수 번호 / 力士番号 */
    @Id
    @Column(name = "rikishi_id")
    private Long rikishiId;

    /** 상 (yusho / jun_yusho / shukun / kanto / gino) / 賞 */
    @Id
    @Column(name = "award")
    private String award;

    /** 단 (우승은 단마다 있다) / 段（優勝は段ごと） */
    @Id
    @Column(name = "division")
    private String division;
}
