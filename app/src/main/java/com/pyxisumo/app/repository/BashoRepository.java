package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Basho;
import com.pyxisumo.app.repository.row.ActiveBashoRow;
import com.pyxisumo.app.repository.row.BashoSummaryRow;
import com.pyxisumo.app.repository.row.FingerprintRow;
import com.pyxisumo.app.repository.row.LastDayDoneRow;
import com.pyxisumo.app.repository.row.SiteStatsRow;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 대회(basho) — 목록·상태·사이트 통계.
 * <br>場所（basho）— 一覧・状態・サイト統計。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface BashoRepository extends JpaRepository<Basho, String> {

    /**
     * 반즈케가 있는 대회 목록 (최신순).
     * <br>番付がある場所の一覧（新しい順）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: BASHO_LIST · 화면용 주소 / 画面用アドレス: /api/basho
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(b.id AS text) AS "id",
                   COALESCE(b.name_ko, b.name_ja, b.id) AS "name",
                   b.name_ja AS "nameJa",
                   b.venue AS "venue",
                   CAST(b.start_date AS text) AS "startDate",
                   CAST(b.end_date AS text) AS "endDate",
                   basho_status(b.*, CAST((CURRENT_TIMESTAMP AT TIME ZONE 'Asia/Tokyo') AS date)) AS "status",
                   COALESCE(c.n, 0) AS "entryCount",
                   COALESCE(c.played, 0) AS "played",
                   COALESCE(c.n_sekitori, 0) AS "sekitoriCount"
            FROM basho b
            LEFT JOIN (
              SELECT basho_id,
                     count(*) AS n,
                     sum(wins + losses + absences) AS played,
                     count(*) FILTER (WHERE division IN ('Makuuchi','Juryo')) AS n_sekitori
              FROM banzuke_entry
              WHERE division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
              GROUP BY basho_id
            ) c ON c.basho_id = b.id
            WHERE COALESCE(c.n_sekitori, 0) > 0
            ORDER BY b.id DESC
            """)
    List<BashoSummaryRow> findBashoList();

    /**
     * 센슈라쿠 관취 대전 수와 결과가 난 수.
     * <br>千秋楽の関取の取組数と決着数。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: LAST_DAY_DONE · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/last-day
     */
    @Query(nativeQuery = true, value = """
            SELECT count(t.*) AS "n",
                   count(t.winner_id) AS "decided"
            FROM basho b
            JOIN torikumi t
              ON t.basho_id = b.id
             AND t.day = b.end_date - b.start_date + 1
             AND t.division IN ('Makuuchi','Juryo')
            WHERE b.id = :bashoId
            """)
    Optional<LastDayDoneRow> findLastDayDone(@Param("bashoId") String bashoId);

    /**
     * 그 대회 자료의 지문 (바뀌면 달라진다).
     * <br>その場所のデータの指紋（変われば変わる）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: LIVE_FINGERPRINT · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/fingerprint
     */
    @Query(nativeQuery = true, value = """
            SELECT md5(
              coalesce((SELECT string_agg(
                  be.rikishi_id || ':' || be.wins || '-' || be.losses || '-' || be.absences,
                  ',' ORDER BY be.rikishi_id)
                FROM banzuke_entry be WHERE be.basho_id = :bashoId), '')
              || '|' ||
              coalesce((SELECT string_agg(
                  t.day || ':' || t.division || ':' || t.match_no || ':' ||
                  coalesce(CAST(t.east_id AS text), '') || '-' || coalesce(CAST(t.west_id AS text), '') ||
                  '>' || coalesce(CAST(t.winner_id AS text), '') || coalesce(t.kimarite, ''),
                  ',' ORDER BY t.day, t.division, t.match_no)
                FROM torikumi t WHERE t.basho_id = :bashoId), '')
              || '|' || coalesce((SELECT CAST(max(id) AS text) FROM prediction_run), '')
              || '|' || coalesce((SELECT CAST(count(*) AS text) FROM prediction_accuracy), '')
            ) AS "stamp"
            
            """)
    Optional<FingerprintRow> findFingerprint(@Param("bashoId") String bashoId);

    /**
     * 사이트 전체 수록 현황.
     * <br>サイト全体の収録状況。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: SITE_STATS · 화면용 주소 / 画面用アドレス: /api/site/stats
     */
    @Query(nativeQuery = true, value = """
            SELECT (SELECT count(*) FROM rikishi) AS "rikishiCount",
                   (SELECT count(*) FROM banzuke_entry) AS "banzukeCount",
                   (SELECT count(*) FROM torikumi) AS "torikumiCount",
                   (SELECT count(DISTINCT basho_id) FROM banzuke_entry) AS "bashoCount",
                   CAST((SELECT min(basho_id) FROM banzuke_entry) AS text) AS "firstBasho",
                   CAST((SELECT max(basho_id) FROM banzuke_entry) AS text) AS "lastBasho"
            
            """)
    Optional<SiteStatsRow> findSiteStats();

    /**
     * 지금 열리는 대회와 며칠째인지 — 초일 <b>전날</b>부터 센슈라쿠까지를 '열리는 중' 으로 본다
     * (초일·2일째 대진표는 이틀 전에 나온다). 날짜는 일본 날짜로 넘긴다.
     * <br>開催中の場所と何日目か — 初日の<b>前日</b>から千秋楽までを「開催中」とみなす。日付は日本の日付で渡す。
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(id AS text) AS "id",
                   (CAST(:today AS date) - start_date) + 1 AS "day"
            FROM basho
            WHERE CAST(:today AS date) BETWEEN start_date - 1 AND end_date
            ORDER BY start_date
            LIMIT 1
            """)
    Optional<ActiveBashoRow> findActive(@Param("today") String todayJst);

    /** 반즈케가 발표된 가장 최근 대회 / 番付が発表された最新の場所 */
    @Query(nativeQuery = true, value = """
            SELECT CAST(id AS text) FROM basho
            WHERE banzuke_released_on IS NOT NULL AND banzuke_released_on <= CAST(:today AS date)
            ORDER BY id DESC LIMIT 1
            """)
    Optional<String> findLatestReleasedId(@Param("today") String todayJst);
}
