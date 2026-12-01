package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.BashoAward;
import com.pyxisumo.app.entity.BashoAwardId;
import com.pyxisumo.app.repository.row.AwardRow;
import com.pyxisumo.app.repository.row.BashoAwardLineRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 우승·삼상(basho_award).
 * <br>優勝・三賞（basho_award）。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface BashoAwardRepository extends JpaRepository<BashoAward, BashoAwardId> {

    /**
     * 한 대회의 우승·삼상 (그 대회 지위·성적 포함).
     * <br>一場所の優勝・三賞（その場所の地位・成績付き）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: AWARDS_FOR_BASHO · 화면용 주소 / 画面用アドレス: /api/basho/{bashoId}/awards
     */
    @Query(nativeQuery = true, value = """
            SELECT a.award AS "award",
                   CAST(a.division AS text) AS "division",
                   a.rikishi_id AS "rikishiId",
                   COALESCE(s.name_ko, s.name_ja, s.name_en, '?') AS "name",
                   s.name_ja AS "nameJa",
                   s.name_en AS "nameEn",
                   be.wins AS "wins",
                   be.losses AS "losses",
                   be.absences AS "absences",
                   CAST(be.rank_kind AS text) AS "rankKind",
                   be.rank_num AS "rankNum",
                   CAST(be.division AS text) AS "rankDivision"
            FROM basho_award a
            LEFT JOIN LATERAL (
              SELECT * FROM shikona sk WHERE sk.rikishi_id = a.rikishi_id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) s ON true
            LEFT JOIN banzuke_entry be ON be.basho_id = a.basho_id AND be.rikishi_id = a.rikishi_id
            WHERE a.basho_id = :bashoId
            """)
    List<BashoAwardLineRow> findForBasho(@Param("bashoId") String bashoId);

    /**
     * 우승·삼상 전부.
     * <br>優勝・三賞すべて。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: AWARDS_ALL · 화면용 주소 / 画面用アドレス: /api/rikishi/awards
     */
    @Query(nativeQuery = true, value = """
            SELECT rikishi_id AS "rikishiId",
                   CAST(basho_id AS text) AS "bashoId",
                   award AS "award",
                   CAST(division AS text) AS "division"
            FROM basho_award
            """)
    List<AwardRow> findAllAwards();
}
