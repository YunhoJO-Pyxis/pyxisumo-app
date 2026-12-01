package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.BanzukeEntry;
import com.pyxisumo.app.entity.BanzukeEntryId;
import com.pyxisumo.app.repository.row.BanzukeLineRow;
import com.pyxisumo.app.repository.row.PromoRateRow;
import com.pyxisumo.app.repository.row.RikishiHistoryRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 반즈케(banzuke_entry) — 대회별 지위·성적.
 * <br>番付（banzuke_entry）— 場所別の地位・成績。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface BanzukeEntryRepository extends JpaRepository<BanzukeEntry, BanzukeEntryId> {

    /**
     * 한 대회의 반즈케 (마쿠시타 아래까지).
     * <br>一場所の番付（幕下以下まで）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: BANZUKE · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/banzuke
     */
    @Query(nativeQuery = true, value = """
            SELECT rank_value AS "rankValue",
                   CAST(division AS text) AS "division",
                   CAST(rank_kind AS text) AS "rankKind",
                   rank_num AS "rankNum",
                   CAST(side AS text) AS "side",
                   rank_label AS "rankLabel",
                   wins AS "wins",
                   losses AS "losses",
                   absences AS "absences",
                   net AS "net",
                   rikishi_id AS "rikishiId",
                   COALESCE(name_ko, name_ja, name_en, '?') AS "name",
                   name_ja AS "nameJa",
                   name_en AS "nameEn",
                   name_kana AS "nameKana",
                   COALESCE(heya_ko, heya_ja, heya_en, '') AS "heya",
                   heya_ja AS "heyaJa",
                   heya_en AS "heyaEn"
            FROM v_banzuke
            WHERE basho_id = :bashoId
              AND division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            ORDER BY rank_value
            """)
    List<BanzukeLineRow> findBanzuke(@Param("bashoId") String bashoId);

    /**
     * 한 대회의 반즈케 — 관취(마쿠우치·쥬료)만.
     * <br>一場所の番付 — 関取（幕内・十両）のみ。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: BANZUKE_SEKITORI · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/banzuke/sekitori
     */
    @Query(nativeQuery = true, value = """
            SELECT rank_value AS "rankValue",
                   CAST(division AS text) AS "division",
                   CAST(rank_kind AS text) AS "rankKind",
                   rank_num AS "rankNum",
                   CAST(side AS text) AS "side",
                   rank_label AS "rankLabel",
                   wins AS "wins",
                   losses AS "losses",
                   absences AS "absences",
                   net AS "net",
                   rikishi_id AS "rikishiId",
                   COALESCE(name_ko, name_ja, name_en, '?') AS "name",
                   name_ja AS "nameJa",
                   name_en AS "nameEn",
                   name_kana AS "nameKana",
                   COALESCE(heya_ko, heya_ja, heya_en, '') AS "heya",
                   heya_ja AS "heyaJa",
                   heya_en AS "heyaEn"
            FROM v_banzuke
            WHERE basho_id = :bashoId
              AND division IN ('Makuuchi','Juryo')
            ORDER BY rank_value
            """)
    List<BanzukeLineRow> findBanzukeSekitori(@Param("bashoId") String bashoId);

    /**
     * 모든 선수의 대회별 지위·성적 (선수별, 최신 대회부터).
     * <br>全力士の場所別の地位・成績（力士別、新しい場所から）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: RIKISHI_HISTORY_ALL · 화면용 주소 / 画面用アドレス: /api/rikishi/history
     */
    @Query(nativeQuery = true, value = """
            SELECT be.rikishi_id AS "rikishiId",
                   CAST(be.basho_id AS text) AS "bashoId",
                   COALESCE(b.name_ko, b.name_ja, be.basho_id) AS "bashoName",
                   be.rank_label AS "rankLabel",
                   be.rank_value AS "rankValue",
                   CAST(be.division AS text) AS "division",
                   be.wins AS "wins",
                   be.losses AS "losses",
                   be.absences AS "absences",
                   CAST(be.rank_kind AS text) AS "rankKind",
                   be.rank_num AS "rankNum",
                   CAST(be.side AS text) AS "side"
            FROM banzuke_entry be
            LEFT JOIN basho b ON b.id = be.basho_id
            WHERE be.division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            ORDER BY be.rikishi_id, be.basho_id DESC
            """)
    List<RikishiHistoryRow> findAllHistory();

    /**
     * 마쿠시타 1~15매목이 몇 승이면 다음 대회에 쥬료였나 (지난 10년).
     * <br>幕下1〜15枚目が何勝なら翌場所十両だったか（過去10年）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: PROMO_RATES · 화면용 주소 / 画面用アドレス: /api/prediction/promo-rates/{lo}-{hi}
     */
    @Query(nativeQuery = true, value = """
            WITH ms AS (
              SELECT basho_id FROM banzuke_entry
              WHERE basho_id BETWEEN :lo AND :hi AND division = 'Makushita'
              GROUP BY basho_id HAVING count(*) >= :minMs
            ),
            seq AS (
              SELECT basho_id, lead(basho_id) OVER (ORDER BY basho_id) AS nxt FROM ms
            )
            SELECT a.rank_num AS "rankNum",
                   a.wins AS "wins",
                   count(*) FILTER (WHERE n.division IN ('Makuuchi','Juryo')) AS "up",
                   count(*) AS "n"
            FROM seq
            JOIN banzuke_entry a ON a.basho_id = seq.basho_id
            JOIN banzuke_entry n ON n.basho_id = seq.nxt AND n.rikishi_id = a.rikishi_id
            WHERE seq.nxt IS NOT NULL
              AND (CAST(left(seq.nxt, 4) AS int) - CAST(left(seq.basho_id, 4) AS int)) * 12
                  + CAST(right(seq.nxt, 2) AS int) - CAST(right(seq.basho_id, 2) AS int) <= 4
              AND a.division = 'Makushita' AND a.rank_num <= 15
              AND a.absences = 0 AND a.wins >= 4
            GROUP BY a.rank_num, a.wins
            ORDER BY a.rank_num, a.wins
            """)
    List<PromoRateRow> findPromoRates(@Param("lo") String lo, @Param("hi") String hi, @Param("minMs") Integer minMs);
}
