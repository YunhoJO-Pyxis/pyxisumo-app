package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Torikumi;
import com.pyxisumo.app.entity.TorikumiId;
import com.pyxisumo.app.repository.row.BashoRangeRow;
import com.pyxisumo.app.repository.row.BoutRow;
import com.pyxisumo.app.repository.row.DayBoutRow;
import com.pyxisumo.app.repository.row.DayNumberRow;
import com.pyxisumo.app.repository.row.H2hBoutRow;
import com.pyxisumo.app.repository.row.KinboshiRow;
import com.pyxisumo.app.repository.row.OpponentRow;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 대전(torikumi) — 날짜별 대전·역대 전적·금성.
 * <br>取組（torikumi）— 日別の取組・対戦成績・金星。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface TorikumiRepository extends JpaRepository<Torikumi, TorikumiId> {

    /**
     * 대전이 들어와 있는 모든 날.
     * <br>取組が入っているすべての日。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: TORIKUMI_DAYS_ALL · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/torikumi/days
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT day AS "day"
            FROM torikumi WHERE basho_id = :bashoId ORDER BY day
            """)
    List<DayNumberRow> findDays(@Param("bashoId") String bashoId);

    /**
     * 대전이 들어와 있는 최근 두 날.
     * <br>取組が入っている直近の二日。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: TORIKUMI_RECENT_DAYS · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/torikumi/recent-days
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT day AS "day"
            FROM torikumi
            WHERE basho_id = :bashoId
            ORDER BY day DESC
            LIMIT 2
            """)
    List<DayNumberRow> findRecentDays(@Param("bashoId") String bashoId);

    /**
     * 하루치 관취 대전 (두 선수의 그때 지위·역대 전적 포함).
     * <br>一日分の関取の取組（両力士の当時の地位・対戦成績付き）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: TORIKUMI_DAY · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/torikumi/days/{day}
     */
    @Query(nativeQuery = true, value = """
            WITH h2h AS (
              SELECT least(east_id, west_id)  AS lo,
                     greatest(east_id, west_id) AS hi,
                     count(*) FILTER (WHERE winner_id IS NOT NULL) AS bouts,
                     count(*) FILTER (WHERE winner_id = least(east_id, west_id))    AS lo_wins,
                     count(*) FILTER (WHERE winner_id = greatest(east_id, west_id)) AS hi_wins
              FROM torikumi
              WHERE east_id IS NOT NULL AND west_id IS NOT NULL
              GROUP BY 1, 2
            )
            SELECT CAST(t.division AS text) AS "division",
                   t.match_no AS "matchNo",
                   t.east_id AS "eastId",
                   es.name AS "eastName",
                   es.ja AS "eastNameJa",
                   es.en AS "eastNameEn",
                   CAST(eb.division AS text) AS "eastDivision",
                   CAST(eb.rank_kind AS text) AS "eastKind",
                   eb.rank_num AS "eastNum",
                   CAST(eb.side AS text) AS "eastSide",
                   t.west_id AS "westId",
                   ws.name AS "westName",
                   ws.ja AS "westNameJa",
                   ws.en AS "westNameEn",
                   CAST(wb.division AS text) AS "westDivision",
                   CAST(wb.rank_kind AS text) AS "westKind",
                   wb.rank_num AS "westNum",
                   CAST(wb.side AS text) AS "westSide",
                   t.winner_id AS "winnerId",
                   COALESCE(NULLIF(k.name_ko, ''), t.kimarite) AS "kimariteKo",
                   COALESCE(NULLIF(k.name_ja, ''), t.kimarite) AS "kimariteJa",
                   COALESCE(NULLIF(k.name_en, ''), t.kimarite) AS "kimariteEn",
                   t.is_fusen AS "isFusen",
                   COALESCE(h.bouts, 0) AS "bouts",
                   CASE WHEN t.east_id < t.west_id
                        THEN COALESCE(h.lo_wins, 0) ELSE COALESCE(h.hi_wins, 0) END AS "eastWins",
                   CASE WHEN t.east_id < t.west_id
                        THEN COALESCE(h.hi_wins, 0) ELSE COALESCE(h.lo_wins, 0) END AS "westWins",
                   (SELECT r.sumo_api_id FROM rikishi r WHERE r.id = t.east_id) AS "eastApiId",
                   (SELECT r.sumo_api_id FROM rikishi r WHERE r.id = t.west_id) AS "westApiId"
            FROM torikumi t
            LEFT JOIN LATERAL (
              SELECT COALESCE(sk.name_ko, sk.name_ja, sk.name_en, '?') AS name,
                     sk.name_ja AS ja, sk.name_en AS en
              FROM shikona sk WHERE sk.rikishi_id = t.east_id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) es ON true
            LEFT JOIN LATERAL (
              SELECT COALESCE(sk.name_ko, sk.name_ja, sk.name_en, '?') AS name,
                     sk.name_ja AS ja, sk.name_en AS en
              FROM shikona sk WHERE sk.rikishi_id = t.west_id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) ws ON true
            LEFT JOIN banzuke_entry eb
                   ON eb.basho_id = t.basho_id AND eb.rikishi_id = t.east_id
            LEFT JOIN banzuke_entry wb
                   ON wb.basho_id = t.basho_id AND wb.rikishi_id = t.west_id
            LEFT JOIN kimarite k ON k.code = t.kimarite
            LEFT JOIN h2h h ON h.lo = least(t.east_id, t.west_id)
                           AND h.hi = greatest(t.east_id, t.west_id)
            WHERE t.basho_id = :bashoId AND t.day = :day
              AND t.division IN ('Makuuchi','Juryo')
            ORDER BY least(COALESCE(eb.rank_value, 999999),
                           COALESCE(wb.rank_value, 999999)), t.match_no
            """)
    List<DayBoutRow> findDay(@Param("bashoId") String bashoId, @Param("day") Integer day);

    /**
     * 지금 반즈케 선수끼리의 대전 전부 (맞대결 검색용).
     * <br>今の番付の力士同士の取組すべて（対戦検索用）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: H2H_CURRENT · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/h2h
     */
    @Query(nativeQuery = true, value = """
            WITH cur AS (
              SELECT rikishi_id FROM banzuke_entry
              WHERE basho_id = :bashoId AND division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            )
            SELECT CAST(t.basho_id AS text) AS "bashoId",
                   t.day AS "day",
                   t.east_id AS "eastId",
                   t.west_id AS "westId",
                   t.winner_id AS "winnerId",
                   t.is_fusen AS "isFusen",
                   t.kimarite AS "kimarite",
                   k.name_ko AS "kimariteKo",
                   k.name_ja AS "kimariteJa",
                   k.name_en AS "kimariteEn",
                   eb.rank_value AS "eastRankValue",
                   CAST(eb.rank_kind AS text) AS "eastKind",
                   eb.rank_num AS "eastNum",
                   CAST(eb.division AS text) AS "eastDivision",
                   wb.rank_value AS "westRankValue",
                   CAST(wb.rank_kind AS text) AS "westKind",
                   wb.rank_num AS "westNum",
                   CAST(wb.division AS text) AS "westDivision"
            FROM torikumi t
            JOIN cur ce ON ce.rikishi_id = t.east_id
            JOIN cur cw ON cw.rikishi_id = t.west_id
            LEFT JOIN kimarite k ON k.code = t.kimarite
            LEFT JOIN banzuke_entry eb ON eb.basho_id = t.basho_id AND eb.rikishi_id = t.east_id
            LEFT JOIN banzuke_entry wb ON wb.basho_id = t.basho_id AND wb.rikishi_id = t.west_id
            ORDER BY t.basho_id DESC, t.day DESC, t.east_id
            """)
    List<H2hBoutRow> findH2hAmongCurrent(@Param("bashoId") String bashoId);

    /**
     * 대전 기록이 들어 있는 범위.
     * <br>取組記録が入っている範囲。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: TORIKUMI_RANGE · 화면용 주소 / 画面用アドレス: /api/torikumi/range
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(min(basho_id) AS text) AS "firstBasho",
                   CAST(max(basho_id) AS text) AS "lastBasho"
            FROM torikumi
            """)
    Optional<BashoRangeRow> findRange();

    /**
     * 한 해의 대전 (선수 페이지의 '이 대회 대전'·승패 줄 재료).
     * <br>一年分の取組（力士ページの「この場所の取組」・星取の材料）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: BOUTS_RANGE · 화면용 주소 / 画面用アドレス: /api/torikumi/year/{year}
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(t.basho_id AS text) AS "bashoId",
                   t.day AS "day",
                   t.east_id AS "eastId",
                   t.west_id AS "westId",
                   t.winner_id AS "winnerId",
                   t.is_fusen AS "isFusen",
                   k.name_ko AS "kimariteKo",
                   k.name_ja AS "kimariteJa",
                   k.name_en AS "kimariteEn"
            FROM torikumi t
            LEFT JOIN kimarite k ON k.code = t.kimarite
            WHERE t.basho_id BETWEEN :fromBasho AND :toBasho
              AND t.east_id IS NOT NULL AND t.west_id IS NOT NULL
            """)
    List<BoutRow> findBoutsBetween(@Param("fromBasho") String fromBasho, @Param("toBasho") String toBasho);

    /**
     * 선수마다 많이 붙은 상대 20명 (2번 이상).
     * <br>力士ごとに多く対戦した相手20人（2回以上）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: RIKISHI_OPPONENTS_ALL · 화면용 주소 / 画面用アドレス: /api/rikishi/opponents
     */
    @Query(nativeQuery = true, value = """
            WITH pair AS (
              SELECT east_id AS me, west_id AS opp, winner_id FROM torikumi
              WHERE east_id IS NOT NULL AND west_id IS NOT NULL
              UNION ALL
              SELECT west_id AS me, east_id AS opp, winner_id FROM torikumi
              WHERE east_id IS NOT NULL AND west_id IS NOT NULL
            ),
            agg AS (
              SELECT me, opp, count(*) AS bouts,
                     count(*) FILTER (WHERE winner_id = me)  AS wins,
                     count(*) FILTER (WHERE winner_id = opp) AS losses
              FROM pair GROUP BY me, opp HAVING count(*) >= 2
            ),
            top AS (
              SELECT *, row_number() OVER (PARTITION BY me ORDER BY bouts DESC, opp) AS k FROM agg
            )
            SELECT t.me AS "rikishiId",
                   t.opp AS "opponentId",
                   COALESCE(s.name_ko, s.name_ja, s.name_en, '?') AS "name",
                   s.name_ja AS "nameJa",
                   s.name_en AS "nameEn",
                   t.bouts AS "bouts",
                   t.wins AS "wins",
                   t.losses AS "losses"
            FROM top t
            LEFT JOIN LATERAL (
              SELECT * FROM shikona sk WHERE sk.rikishi_id = t.opp
              ORDER BY sk.from_basho DESC LIMIT 1
            ) s ON true
            WHERE t.k <= 20
            ORDER BY t.me, t.bouts DESC, t.opp
            """)
    List<OpponentRow> findTopOpponentsAll();

    /**
     * 금성 수 (마에가시라가 요코즈나를 이긴 것, 부전승 제외).
     * <br>金星の数（前頭が横綱に勝ったもの、不戦勝除く）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: KINBOSHI_ALL · 화면용 주소 / 画面用アドレス: /api/rikishi/kinboshi
     */
    @Query(nativeQuery = true, value = """
            SELECT w.rikishi_id AS "rikishiId",
                   CAST(t.basho_id AS text) AS "bashoId",
                   count(*) AS "count"
            FROM torikumi t
            JOIN banzuke_entry w ON w.basho_id = t.basho_id AND w.rikishi_id = t.winner_id
            JOIN banzuke_entry l ON l.basho_id = t.basho_id
             AND l.rikishi_id = CASE WHEN t.winner_id = t.east_id THEN t.west_id ELSE t.east_id END
            WHERE t.winner_id IS NOT NULL AND NOT t.is_fusen
              AND w.rank_kind = 'Maegashira' AND l.rank_kind = 'Yokozuna'
            GROUP BY w.rikishi_id, t.basho_id
            """)
    List<KinboshiRow> findKinboshiAll();
}
