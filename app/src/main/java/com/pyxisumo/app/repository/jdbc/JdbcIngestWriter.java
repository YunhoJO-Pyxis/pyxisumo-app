package com.pyxisumo.app.repository.jdbc;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * 실제 DB(PostgreSQL)에 쓰는 저장소 — Spring 의 JdbcTemplate 사용.
 * <br>実際の DB（PostgreSQL）に書くリポジトリ — Spring の JdbcTemplate を使用。
 *
 * <p>각 SQL 은 따로 바로 확정(자동 커밋)된다. 모든 SQL 이 '여러 번 해도 같은 결과' 라서 중간에 끊겨도
 * 다음 실행이 이어서 채운다. 한 덩어리여야 하는 곳(하위 단 지우고 다시 넣기)만 {@link #inTransaction} 을 쓴다.
 * <br>各 SQL は個別にすぐ確定（自動コミット）される。すべての SQL が「何度やっても同じ結果」なので
 * 途中で切れても次の実行が続きを埋める。一塊であるべき所（下位の段の削除と再挿入）だけ {@link #inTransaction} を使う。
 */
@Repository
@RequiredArgsConstructor
public class JdbcIngestWriter implements IngestWriter {

    private final JdbcTemplate jdbc;
    private final TransactionTemplate tx;

    @Override
    public int batch(IngestSql sql, List<List<Object>> rows) {
        if (rows.isEmpty()) return 0;
        List<Object[]> args = new ArrayList<>(rows.size());
        for (List<Object> r : rows) args.add(r.toArray());
        jdbc.batchUpdate(sql.text, args);
        return rows.size();
    }

    @Override
    public void execute(IngestSql sql, Object... params) {
        jdbc.update(sql.text, params);
    }

    @Override
    public void inTransaction(Runnable work) {
        tx.executeWithoutResult(status -> work.run());
    }
}
