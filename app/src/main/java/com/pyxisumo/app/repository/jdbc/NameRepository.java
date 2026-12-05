package com.pyxisumo.app.repository.jdbc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * 한국어·일본어 표기 읽기·쓰기 — 이름 채우기와 시트 동기화가 쓴다.
 * <br>韓国語・日本語表記の読み書き — 名前の補完とシート同期が使う。
 *
 * <p>파이썬 원본: pyxisumo/fill_names.py, pyxisumo/sync_sheets.py (SQL 을 그대로 옮겼다).
 * <br>Python 原本: fill_names.py, sync_sheets.py（SQL をそのまま移した）。
 */
@Repository
@RequiredArgsConstructor
public class NameRepository {

    private final JdbcTemplate jdbc;

    /** 한 줄: (id, 값...) / 一行: (id, 値...) */
    public record Row(long id, String a, String b, String c) {}

    // 괄호 안이 가나(ぁ-ゖ, ァ-ヺ, ー, ・, 공백)일 때만 — 다른 괄호는 건드리지 않는다
    // 括弧の中が仮名のときだけ — 他の括弧は触らない
    static final String READING = "[(（]([ぁ-ゖァ-ヺー・ 　]+)[)）][[:space:]]*$";

    /** '旭富士(あさひふじ)' 처럼 읽는 법이 붙은 한자 이름 수 / 読みが付いた漢字名の数 */
    public int countReading() {
        Integer n = jdbc.queryForObject("SELECT count(*) FROM shikona WHERE name_ja ~ ?", Integer.class, READING);
        return n == null ? 0 : n;
    }

    /** 읽는 법을 name_kana 로 옮기고 한자만 남긴다 (kana 가 이미 있으면 그것을 둔다) / 読みを name_kana へ移す */
    public int stripReading() {
        return jdbc.update("""
            UPDATE shikona SET
              name_kana = COALESCE(NULLIF(name_kana, ''), substring(name_ja from ?)),
              name_ja   = btrim(regexp_replace(name_ja, ?, ''))
            WHERE name_ja ~ ?
              AND btrim(regexp_replace(name_ja, ?, '')) <> ''
            """, READING, "[[:space:]]*" + READING, READING, "[[:space:]]*" + READING);
    }

    /** 한국어가 빈 시코나 (id, name_en, name_kana) / 韓国語が空の四股名 */
    public List<Row> shikonaWithoutKo() {
        return jdbc.query("""
            SELECT id, name_en, name_kana FROM shikona
            WHERE name_ko IS NULL AND name_en IS NOT NULL AND name_en <> ''
            """, (rs, i) -> new Row(rs.getLong(1), rs.getString(2), rs.getString(3), null));
    }

    /** 한국어에 공백이 든 시코나 = 본명이 붙었을 수 있다 (id, name_en, name_ko) / 本名付きかもしれない */
    public List<Row> shikonaSpaced() {
        return jdbc.query("""
            SELECT id, name_en, name_ko FROM shikona
            WHERE name_ko LIKE '% %' AND name_en IS NOT NULL AND name_en <> ''
            """, (rs, i) -> new Row(rs.getLong(1), rs.getString(2), rs.getString(3), null));
    }

    /** 읽는 법에 ん 이 있고 로마자에 'n+모음/y' 가 든 시코나 (id, name_en, name_ko, name_kana) / ん の切れ目を見直す対象 */
    public List<Row> shikonaWithKanaN() {
        return jdbc.query("""
            SELECT id, name_en, name_ko, name_kana FROM shikona
            WHERE name_kana IS NOT NULL AND name_kana <> '' AND name_ko IS NOT NULL
              AND name_en ~* 'n[aiueoy]'
              AND name_kana ~ '[んン]'
            """, (rs, i) -> new Row(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    /** 읽기표의 이름 (첫 낱말, 대소문자 없이) (id, name_en, name_ko) / 読み表の名前 */
    public List<Row> shikonaKnown(Collection<String> keys) {
        if (keys.isEmpty()) return List.of();
        String marks = String.join(", ", Collections.nCopies(keys.size(), "?"));
        return jdbc.query("SELECT id, name_en, name_ko FROM shikona "
                + "WHERE name_en IS NOT NULL AND name_ko IS NOT NULL "
                + "AND lower(split_part(name_en, ' ', 1)) IN (" + marks + ")",
            (rs, i) -> new Row(rs.getLong(1), rs.getString(2), rs.getString(3), null),
            keys.stream().map(k -> k.toLowerCase(Locale.ROOT)).toArray());
    }

    /** 한국어나 한자가 빈 헤야 (id, name_en, name_ja, name_ko) / 韓国語か漢字が空の部屋 */
    public List<Row> heyaMissing() {
        return jdbc.query("""
            SELECT id, name_en, name_ja, name_ko FROM heya
            WHERE name_ko IS NULL OR name_ja IS NULL
            """, (rs, i) -> new Row(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4)));
    }

    /** 빈 칸만 채운다 — 도는 사이에 사람이 넣은 값은 덮어쓰지 않는다 / 空欄だけ埋める */
    public int fillIfNull(String table, String column, List<Object[]> idVal) {
        if (!List.of("shikona", "heya").contains(table) || !List.of("name_ko", "name_ja").contains(column)) {
            throw new IllegalArgumentException(table + "." + column);
        }
        return sum(jdbc.batchUpdate("UPDATE " + table + " SET " + column + " = ? WHERE id = ? AND " + column + " IS NULL",
            swap(idVal)));
    }

    /**
     * 선수의 가장 최근 시코나에 한자가 비어 있으면 채운다 — (name_ja, sumo_api_id) 묶음.
     * <br>力士の最新の四股名に漢字が空なら埋める — (name_ja, sumo_api_id) の組。
     */
    public int fillLatestJa(List<Object[]> jaApiId) {
        if (jaApiId.isEmpty()) return 0;
        return sum(jdbc.batchUpdate("""
            UPDATE shikona s SET name_ja = ?
            FROM rikishi r
            WHERE r.sumo_api_id = ? AND s.rikishi_id = r.id
              AND (s.name_ja IS NULL OR s.name_ja = '')
              AND s.from_basho = (SELECT max(x.from_basho) FROM shikona x WHERE x.rikishi_id = r.id)
            """, jaApiId));
    }

    /** 이미 있는 시코나 한국어를 고쳐 쓴다 (기계가 넣은 값일 때만 부른다) / 既存の韓国語を書き直す */
    public int repairShikonaKo(List<Object[]> idVal) {
        return sum(jdbc.batchUpdate("UPDATE shikona SET name_ko = ? WHERE id = ?", swap(idVal)));
    }

    // ---- 시트 동기화 / シート同期 ----

    public int sheetShikona(List<Object[]> koJa) {
        List<Object[]> p = new ArrayList<>();
        for (Object[] r : koJa) p.add(new Object[] {r[0], r[1], r[0]});
        return sum(jdbc.batchUpdate("UPDATE shikona SET name_ko = ? WHERE name_ja = ? AND (name_ko IS DISTINCT FROM ?)", p));
    }

    public int sheetHeya(List<Object[]> koSlug) {
        List<Object[]> p = new ArrayList<>();
        for (Object[] r : koSlug) p.add(new Object[] {r[0], r[1], r[0]});
        return sum(jdbc.batchUpdate(
            "UPDATE heya SET name_ko = ?, updated_at = now() WHERE slug = ? AND name_ko IS DISTINCT FROM ?", p));
    }

    /** (ko, desc 또는 null, code) / (ko, desc か null, code) */
    public int sheetKimarite(List<Object[]> koDescCode) {
        List<Object[]> p = new ArrayList<>();
        for (Object[] r : koDescCode) p.add(new Object[] {r[0], r[1], r[2], r[0], r[1]});
        return sum(jdbc.batchUpdate("""
            UPDATE kimarite SET name_ko = ?, desc_ko = COALESCE(?::text, desc_ko)
            WHERE code = ? AND (name_ko IS DISTINCT FROM ? OR desc_ko IS DISTINCT FROM ?::text)
            """, p));
    }

    private static List<Object[]> swap(List<Object[]> idVal) {
        List<Object[]> p = new ArrayList<>(idVal.size());
        for (Object[] r : idVal) p.add(new Object[] {r[1], r[0]});
        return p;
    }

    private static int sum(int[] counts) {
        int n = 0;
        for (int c : counts) n += Math.max(c, 0);
        return n;
    }
}
