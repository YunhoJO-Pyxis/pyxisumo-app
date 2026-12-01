package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Rikishi;
import com.pyxisumo.app.repository.row.RikishiIdRow;
import com.pyxisumo.app.repository.row.RikishiProfileRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 선수(rikishi) — 프로필.
 * <br>力士（rikishi）— プロフィール。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface RikishiRepository extends JpaRepository<Rikishi, Long> {

    /**
     * 선수 페이지가 만들어지는 id (반즈케에 오른 적 있는 사람).
     * <br>力士ページが作られる id（番付に載ったことがある人）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: RIKISHI_HAS_PAGE · 화면용 주소 / 画面用アドレス: /api/rikishi/with-page
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT r.id AS "id"
            FROM rikishi r
            JOIN banzuke_entry be ON be.rikishi_id = r.id
            WHERE be.division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            """)
    List<RikishiIdRow> findIdsWithPage();

    /**
     * 선수 프로필 (최고 지위·통산 성적 포함).
     * <br>力士プロフィール（最高位・通算成績付き）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: PROFILE_RIKISHI · 화면용 주소 / 画面用アドレス: /api/rikishi/profiles
     */
    @Query(nativeQuery = true, value = """
            SELECT r.id AS "id",
                   COALESCE(s.name_ko, s.name_ja, s.name_en, '?') AS "name",
                   s.name_ja AS "nameJa",
                   s.name_en AS "nameEn",
                   s.name_kana AS "nameKana",
                   COALESCE(h.name_ko, h.name_ja, h.name_en, '') AS "heya",
                   h.name_ja AS "heyaJa",
                   h.name_en AS "heyaEn",
                   h.slug AS "heyaSlug",
                   r.shusshin AS "shusshin",
                   CAST(r.height_cm AS text) AS "heightCm",
                   CAST(r.weight_kg AS text) AS "weightKg",
                   CAST(r.birth_date AS text) AS "birthDate",
                   CAST(r.debut_basho AS text) AS "debutBasho",
                   CAST(r.retired_basho AS text) AS "retiredBasho",
                   hi.n_basho AS "careerBasho",
                   hi.best_rank_value AS "bestRankValue",
                   hi.best_rank_label AS "bestRankLabel",
                   hi.best_kind AS "bestKind",
                   hi.best_num AS "bestNum",
                   hi.best_side AS "bestSide",
                   hi.best_div AS "bestDivision",
                   hi.total_wins AS "totalWins",
                   hi.total_losses AS "totalLosses",
                   hi.total_absences AS "totalAbsences",
                   CAST(hi.last_basho AS text) AS "lastBasho"
            FROM rikishi r
            JOIN LATERAL (
              SELECT count(*) AS n_basho,
                     min(rank_value) AS best_rank_value,
                     (array_agg(rank_label ORDER BY rank_value))[1] AS best_rank_label,
                     (array_agg(CAST(rank_kind AS text) ORDER BY rank_value))[1] AS best_kind,
                     (array_agg(rank_num ORDER BY rank_value))[1] AS best_num,
                     (array_agg(CAST(side AS text) ORDER BY rank_value))[1] AS best_side,
                     (array_agg(CAST(division AS text) ORDER BY rank_value))[1] AS best_div,
                     sum(wins) AS total_wins,
                     sum(losses) AS total_losses,
                     sum(absences) AS total_absences,
                     max(basho_id) AS last_basho
              FROM banzuke_entry be
              WHERE be.rikishi_id = r.id AND be.division IN ('Makuuchi','Juryo','Makushita','Sandanme','Jonidan','Jonokuchi')
            ) hi ON hi.n_basho > 0
            LEFT JOIN LATERAL (
              SELECT * FROM shikona sk WHERE sk.rikishi_id = r.id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) s ON true
            LEFT JOIN heya h ON h.id = r.heya_id
            ORDER BY hi.best_rank_value, r.id
            """)
    List<RikishiProfileRow> findProfiles();
}
