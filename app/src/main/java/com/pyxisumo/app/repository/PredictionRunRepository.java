package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.PredictionRun;
import com.pyxisumo.app.repository.row.AccuracyRow;
import com.pyxisumo.app.repository.row.PredictionRunRow;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 예측 실행(prediction_run)·적중률(prediction_accuracy).
 * <br>予想の実行（prediction_run）・的中率（prediction_accuracy）。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface PredictionRunRepository extends JpaRepository<PredictionRun, Long> {

    /**
     * 가장 최근의 예측 실행.
     * <br>最新の予想の実行。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: LATEST_PREDICTION · 화면용 주소 / 画面用アドレス: /api/prediction/latest
     */
    @Query(nativeQuery = true, value = """
            SELECT id AS "id",
                   CAST(target_basho_id AS text) AS "targetBashoId",
                   CAST(source_basho_id AS text) AS "sourceBashoId",
                   model_version AS "modelVersion",
                   CAST(CAST(created_at AS date) AS text) AS "createdOn",
                   CAST(params AS text) AS "params"
            FROM prediction_run
            ORDER BY id DESC
            LIMIT 1
            """)
    Optional<PredictionRunRow> findLatest();

    /**
     * 예측 적중률 기록.
     * <br>予想の的中率の記録。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: ACCURACY_HISTORY · 화면용 주소 / 画面用アドレス: /api/prediction/accuracy
     */
    @Query(nativeQuery = true, value = """
            SELECT CAST(pr.target_basho_id AS text) AS "targetBashoId",
                   pr.model_version AS "modelVersion",
                   pa.n_rikishi AS "gradedCount",
                   pa.exact_rate AS "exactRate",
                   pa.within1_rate AS "within1Rate",
                   pa.mae_ranks AS "maeRanks",
                   pa.division_correct AS "divisionCorrect",
                   CAST(CAST(pa.evaluated_at AS date) AS text) AS "evaluatedOn"
            FROM prediction_accuracy pa
            JOIN prediction_run pr ON pr.id = pa.run_id
            ORDER BY pr.target_basho_id DESC
            """)
    List<AccuracyRow> findAccuracyHistory();
}
