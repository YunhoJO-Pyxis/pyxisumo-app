package com.pyxisumo.app.repository.jdbc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * DB 에 쓰지 않고 '무엇을 쓰려 했는지' 만 모아 두는 저장소. 읽기 전용 비교(check-live)와 시험에 쓴다.
 * <br>DB に書かず「何を書こうとしたか」だけを集めるリポジトリ。読み取り専用の比較（check-live）とテストで使う。
 */
public class CapturingWriter implements IngestWriter {

    /** 쓰려 했던 것 하나 / 書こうとしたもの一つ */
    public record Call(IngestSql sql, List<List<Object>> rows) {}

    public final List<Call> calls = new ArrayList<>();

    @Override
    public int batch(IngestSql sql, List<List<Object>> rows) {
        if (rows.isEmpty()) return 0;
        calls.add(new Call(sql, List.copyOf(rows.stream().map(r -> (List<Object>) new ArrayList<>(r)).toList())));
        return rows.size();
    }

    @Override
    public void execute(IngestSql sql, Object... params) {
        calls.add(new Call(sql, List.of(new ArrayList<>(Arrays.asList(params)))));
    }

    @Override
    public void inTransaction(Runnable work) {
        work.run();
    }

    /** 그 SQL 로 쓰려 했던 줄 전부 / その SQL で書こうとした行すべて */
    public List<List<Object>> rowsOf(IngestSql sql) {
        List<List<Object>> out = new ArrayList<>();
        for (Call c : calls) if (c.sql() == sql) out.addAll(c.rows());
        return out;
    }
}
