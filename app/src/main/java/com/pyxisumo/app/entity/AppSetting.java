package com.pyxisumo.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

/**
 * 프로그램 설정 (필드맵 등) — 표 {@code app_setting}.
 * <br>プログラム設定（フィールドマップ等） — テーブル {@code app_setting}。
 *
 * <p><b>읽기 전용</b>({@code @Immutable}). 표 구조는 src/main/resources/db/migration/V1__schema.sql 이 정한다.
 * 쓰기(자료 받기)는 SQL 로 한다 — repository.jdbc.IngestWriter.
 * <br><b>読み取り専用</b>。テーブル構造は V1__schema.sql が決める。書き込みは SQL で行う（IngestWriter）。
 */
@Entity
@Immutable
@Table(name = "app_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppSetting {

    /** 이름 / 名前 */
    @Id
    @Column(name = "key")
    private String key;

    /** 값 (JSONB — 글자로 읽는다) / 値（JSONB — 文字列で読む） */
    @Column(name = "value")
    private String value;

    /** 메모 / メモ */
    @Column(name = "note")
    private String note;

    /** 고친 시각 / 更新時刻 */
    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
