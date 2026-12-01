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
 * 반즈케 한 칸 — 한 대회의 한 선수의 지위와 성적 — 표 {@code banzuke_entry}.
 * <br>番付の一枠 — 一場所の一力士の地位と成績 — テーブル {@code banzuke_entry}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 * <p>열쇠가 여러 칸이라 {@link BanzukeEntryId} 로 묶는다 / 主キーが複数列なので BanzukeEntryId でまとめる。
 */
@Entity
@Immutable
@Table(name = "banzuke_entry")
@IdClass(BanzukeEntryId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BanzukeEntry {

    /** 대회 번호 / 場所番号 */
    @Id
    @Column(name = "basho_id")
    private String bashoId;

    /** 선수 번호 / 力士番号 */
    @Id
    @Column(name = "rikishi_id")
    private Long rikishiId;

    /** 단 (Makuuchi / Juryo / Makushita …) — DB 에서는 division_t / 段 */
    @Column(name = "division")
    private String division;

    /** 지위 (Yokozuna … Maegashira / Numbered) / 地位 */
    @Column(name = "rank_kind")
    private String rankKind;

    /** 매수 / 枚数 */
    @Column(name = "rank_num")
    private Integer rankNum;

    /** 동서 E / W / 東西 */
    @Column(name = "side")
    private String side;

    /** 지위 원문 (API) / 地位の原文 */
    @Column(name = "rank_label")
    private String rankLabel;

    /** 승 / 勝 */
    @Column(name = "wins")
    private Integer wins;

    /** 패 / 敗 */
    @Column(name = "losses")
    private Integer losses;

    /** 휴 / 休 */
    @Column(name = "absences")
    private Integer absences;

    /** 서열 숫자 — DB 가 계산한다 (작을수록 위) / 序列の数値 — DB が計算（小さいほど上） */
    @Column(name = "rank_value", insertable = false, updatable = false)
    private Integer rankValue;
}
