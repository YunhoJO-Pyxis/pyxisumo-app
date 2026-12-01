package com.pyxisumo.app.repository.jdbc;

import java.util.List;

/**
 * 수집이 DB 에 쓰는 통로. 실제 DB 는 {@code JdbcIngestWriter}, 미리 보기·시험은 {@link CapturingWriter}.
 * <br>収集が DB に書く窓口。実 DB は {@code JdbcIngestWriter}、プレビュー・テストは {@link CapturingWriter}。
 */
public interface IngestWriter {

    /** 같은 SQL 을 여러 줄에 (줄이 없으면 아무것도 안 한다) / 同じ SQL を複数行に（行がなければ何もしない） */
    int batch(IngestSql sql, List<List<Object>> rows);

    /** SQL 한 번 / SQL を一回 */
    void execute(IngestSql sql, Object... params);

    /** 안의 일을 한 덩어리(트랜잭션)로 — 중간에 실패하면 모두 되돌린다 / 中の処理を一つのトランザクションに */
    void inTransaction(Runnable work);
}
