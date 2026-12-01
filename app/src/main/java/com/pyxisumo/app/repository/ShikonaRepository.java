package com.pyxisumo.app.repository;

import com.pyxisumo.app.entity.Shikona;
import com.pyxisumo.app.repository.row.LatestShikonaRow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * 시코나(shikona) — 선수 이름의 역사.
 * <br>四股名（shikona）— 力士名の履歴。
 *
 * <p>읽기 전용이다. 화면용 조회는 파이썬판과 결과를 똑같이 맞추려고 SQL 을 그대로 쓴다
 * ({@code nativeQuery = true}). 결과는 {@code repository.row} 의 인터페이스로 받는다.
 * <br>読み取り専用。画面用のクエリは Python 版と結果を同じにするため SQL をそのまま使う。
 * 結果は {@code repository.row} のインターフェースで受け取る。
 * <p>쓰기(자료 받기)는 {@code repository.jdbc.IngestWriter} 가 한다 / 書き込み（データ取得）は IngestWriter が行う。
 */
@Repository
public interface ShikonaRepository extends JpaRepository<Shikona, Long> {

    /**
     * 선수마다 가장 최근 시코나.
     * <br>力士ごとの最新の四股名。
     * <p>파이썬판 조회 이름 / Python 版のクエリ名: LATEST_SHIKONA_ALL · 화면용 주소 / 画面用アドレス: /api/rikishi/shikona
     */
    @Query(nativeQuery = true, value = """
            SELECT DISTINCT ON (rikishi_id) rikishi_id AS "rikishiId",
                   COALESCE(name_ko, name_ja, name_en, '?') AS "name",
                   name_ja AS "nameJa",
                   name_en AS "nameEn"
            FROM shikona
            ORDER BY rikishi_id, from_basho DESC
            """)
    List<LatestShikonaRow> findLatestAll();
}
