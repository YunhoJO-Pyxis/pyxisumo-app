package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Heya;
import com.pyxisumo.app.repository.row.HeyaCardRow;
import com.pyxisumo.app.repository.row.HeyaMemberRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 헤야(heya) — 디렉토리·소속 세키토리.
 * <br>部屋（heya）— ディレクトリ・所属関取。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface HeyaRepository extends JpaRepository<Heya, Long> {

    /**
     * 헤야 디렉토리 (세키토리 수·SNS).
     * <br>部屋ディレクトリ（関取数・SNS）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: HEYA_LIST · 화면용 주소 / 画面用アドレス: /api/heya
     */
    @Query(nativeQuery = true, value = """
            WITH cur AS (SELECT max(basho_id) AS bid FROM banzuke_entry)
            SELECT h.slug AS "slug",
                   COALESCE(h.name_ko, h.name_ja, h.name_en, h.slug) AS "name",
                   h.name_ja AS "nameJa",
                   h.name_en AS "nameEn",
                   h.youtube_channel_id AS "youtubeChannelId",
                   h.x_handle AS "twitterHandle",
                   h.instagram AS "instagram",
                   h.official_url AS "officialUrl",
                   COALESCE(m.n_active, 0) AS "activeCount",
                   COALESCE(m.n_sekitori, 0) AS "sekitoriCount",
                   COALESCE(m.n_banzuke, 0) AS "onBanzukeCount"
            FROM heya h
            LEFT JOIN (
              SELECT r.heya_id,
                     count(*) AS n_active,
                     count(*) FILTER (WHERE EXISTS (
                       SELECT 1 FROM banzuke_entry be
                       WHERE be.rikishi_id = r.id
                         AND be.basho_id = (SELECT bid FROM cur)
                     )) AS n_banzuke,
                     count(*) FILTER (WHERE EXISTS (
                       SELECT 1 FROM banzuke_entry be
                       WHERE be.rikishi_id = r.id
                         AND be.basho_id = (SELECT bid FROM cur)
                         AND be.division IN ('Makuuchi','Juryo')
                     )) AS n_sekitori
              FROM rikishi r
              WHERE r.retired_basho IS NULL
              GROUP BY r.heya_id
            ) m ON m.heya_id = h.id
            ORDER BY m.n_sekitori DESC NULLS LAST, h.slug
            """)
    List<HeyaCardRow> findDirectory();

    /**
     * 헤야마다 지금의 세키토리.
     * <br>部屋ごとの現在の関取。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: HEYA_MEMBERS_ALL · 화면용 주소 / 画面用アドレス: /api/heya/members
     */
    @Query(nativeQuery = true, value = """
            SELECT h.slug AS "slug",
                   r.id AS "rikishiId",
                   COALESCE(s.name_ko, s.name_ja, s.name_en, '?') AS "name",
                   s.name_ja AS "nameJa",
                   s.name_en AS "nameEn",
                   be.rank_label AS "rankLabel",
                   be.rank_value AS "rankValue",
                   CAST(be.basho_id AS text) AS "bashoId",
                   CAST(be.rank_kind AS text) AS "rankKind",
                   be.rank_num AS "rankNum",
                   CAST(be.side AS text) AS "side",
                   CAST(be.division AS text) AS "division"
            FROM rikishi r
            JOIN heya h ON h.id = r.heya_id
            JOIN banzuke_entry be
              ON be.rikishi_id = r.id
             AND be.basho_id = (SELECT max(basho_id) FROM banzuke_entry)
             AND be.division IN ('Makuuchi','Juryo')
            LEFT JOIN LATERAL (
              SELECT * FROM shikona sk WHERE sk.rikishi_id = r.id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) s ON true
            WHERE r.retired_basho IS NULL
            ORDER BY h.slug, be.rank_value
            """)
    List<HeyaMemberRow> findSekitoriMembersAll();
}
