package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 시코나(四股名) — 선수 이름의 역사 (바뀌면 한 줄씩 늘어난다) — 표 {@code shikona}.
 * <br>四股名 — 力士名の履歴（変わると一行ずつ増える） — テーブル {@code shikona}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "shikona")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Shikona {

    /** 번호 / 番号 */
    @Id
    @Column(name = "id")
    private Long id;

    /** 선수 번호 (rikishi.id) / 力士番号 */
    @Column(name = "rikishi_id")
    private Long rikishiId;

    /** 이 이름을 쓰기 시작한 대회 / この名前を使い始めた場所 */
    @Column(name = "from_basho")
    private String fromBasho;

    /** 이 이름을 마지막으로 쓴 대회 / この名前を最後に使った場所 */
    @Column(name = "to_basho")
    private String toBasho;

    /** 일본어 / 日本語 */
    @Column(name = "name_ja")
    private String nameJa;

    /** 가나 / かな */
    @Column(name = "name_kana")
    private String nameKana;

    /** 로마자 / ローマ字 */
    @Column(name = "name_en")
    private String nameEn;

    /** 한국어 / 韓国語 */
    @Column(name = "name_ko")
    private String nameKo;
}
