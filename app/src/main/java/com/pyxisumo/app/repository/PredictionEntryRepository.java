package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.PredictionEntry;
import com.pyxisumo.app.entity.PredictionEntryId;
import com.pyxisumo.app.repository.row.HeyaSlugRow;
import com.pyxisumo.app.repository.row.PredictionLineRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 예측 한 줄씩(prediction_entry).
 * <br>予想一行ずつ（prediction_entry）。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface PredictionEntryRepository extends JpaRepository<PredictionEntry, PredictionEntryId> {

    /**
     * 예측 한 줄씩 (직전 지위·성적, 발표 뒤에는 실제 지위).
     * <br>予想一行ずつ（直前の地位・成績、発表後は実際の地位）。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: PREDICTION_ENTRIES · 화면용 주소 / 画面用アドレス: /api/prediction/{runId}/entries
     */
    @Query(nativeQuery = true, value = """
            SELECT pe.pred_rank_value AS "predRankValue",
                   CAST(pe.division AS text) AS "division",
                   CAST(pe.rank_kind AS text) AS "rankKind",
                   pe.rank_num AS "rankNum",
                   CAST(pe.side AS text) AS "side",
                   pe.confidence AS "confidence",
                   pe.basis AS "basis",
                   pe.rikishi_id AS "rikishiId",
                   COALESCE(s.name_ko, s.name_ja, s.name_en, '?') AS "name",
                   s.name_ja AS "nameJa",
                   s.name_en AS "nameEn",
                   COALESCE(h.name_ko, h.name_ja, h.name_en, '') AS "heya",
                   h.name_ja AS "heyaJa",
                   h.name_en AS "heyaEn",
                   be.rank_label AS "prevRankLabel",
                   be.wins AS "wins",
                   be.losses AS "losses",
                   be.absences AS "absences",
                   CAST(be.rank_kind AS text) AS "prevKind",
                   be.rank_num AS "prevNum",
                   CAST(be.side AS text) AS "prevSide",
                   CAST(be.division AS text) AS "prevDivision",
                   CAST(ab.rank_kind AS text) AS "actKind",
                   ab.rank_num AS "actNum",
                   CAST(ab.side AS text) AS "actSide",
                   CAST(ab.division AS text) AS "actDivision",
                   ab.rank_label AS "actLabel",
                   h.slug AS "heyaSlug"
            FROM prediction_entry pe
            JOIN rikishi r ON r.id = pe.rikishi_id
            LEFT JOIN LATERAL (
              SELECT * FROM shikona sk WHERE sk.rikishi_id = r.id
              ORDER BY sk.from_basho DESC LIMIT 1
            ) s ON true
            LEFT JOIN heya h ON h.id = r.heya_id
            LEFT JOIN prediction_run pr ON pr.id = pe.run_id
            LEFT JOIN banzuke_entry be
                   ON be.rikishi_id = pe.rikishi_id AND be.basho_id = pr.source_basho_id
            LEFT JOIN banzuke_entry ab
                   ON ab.rikishi_id = pe.rikishi_id AND ab.basho_id = pr.target_basho_id
            WHERE pe.run_id = :runId
            ORDER BY pe.pred_rank_value
            """)
    List<PredictionLineRow> findEntries(@Param("runId") Long runId);

    /**
     * 최신 예측에 선수가 있는 헤야.
     * <br>最新の予想に力士がいる部屋。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: PREDICTED_HEYA · 화면용 주소 / 画面用アドレス: /api/prediction/heya
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT h.slug AS "slug"
            FROM prediction_entry pe
            JOIN rikishi r ON r.id = pe.rikishi_id
            JOIN heya h ON h.id = r.heya_id
            WHERE pe.run_id = (SELECT max(id) FROM prediction_run)
            """)
    List<HeyaSlugRow> findPredictedHeyaSlugs();
}
