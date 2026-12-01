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
 * 대전(取組) 한 판 — 표 {@code torikumi}.
 * <br>取組一番 — テーブル {@code torikumi}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 * <p>열쇠가 여러 칸이라 {@link TorikumiId} 로 묶는다 / 主キーが複数列なので TorikumiId でまとめる。
 */
@Entity
@Immutable
@Table(name = "torikumi")
@IdClass(TorikumiId.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Torikumi {

    /** 대회 번호 / 場所番号 */
    @Id
    @Column(name = "basho_id")
    private String bashoId;

    /** 며칠째 (1~15) / 何日目 */
    @Id
    @Column(name = "day")
    private Integer day;

    /** 단 / 段 */
    @Id
    @Column(name = "division")
    private String division;

    /** 그날 그 단의 순서 / その日その段の順番 */
    @Id
    @Column(name = "match_no")
    private Integer matchNo;

    /** 동(東) 선수 번호 / 東の力士番号 */
    @Column(name = "east_id")
    private Long eastId;

    /** 서(西) 선수 번호 / 西の力士番号 */
    @Column(name = "west_id")
    private Long westId;

    /** 이긴 선수 번호 (아직이면 null) / 勝った力士の番号（未了なら null） */
    @Column(name = "winner_id")
    private Long winnerId;

    /** 결정수 코드 (kimarite.code) / 決まり手コード */
    @Column(name = "kimarite")
    private String kimarite;

    /** 부전(不戦)인가 / 不戦か */
    @Column(name = "is_fusen")
    private Boolean fusen;
}
