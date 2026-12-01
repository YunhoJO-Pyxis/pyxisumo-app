package com.pyxisumo.app.service.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pyxisumo.app.repository.jdbc.CapturingWriter;
import com.pyxisumo.app.repository.jdbc.IngestSql;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

/**
 * <b>파이썬판과 같은가</b> — 같은 API 응답(fixtures/api_202609.json)을 Java 수집에 넣고, DB 에 쓰려 한
 * SQL·값을 파이썬판이 쓴 것(fixtures/expected_202609.json)과 한 줄씩 비교한다.
 * <br><b>Python 版と同じか</b> — 同じ API レスポンスを Java の収集に入れ、DB に書こうとした SQL・値を
 * Python 版が書いたもの（fixtures/expected_202609.json）と一行ずつ比較する。
 *
 * <p>응답에는 실제 Sumo-API 모양 그대로의 자료와, 일부러 넣은 이상한 경우(동서 없는 지위, 같은 자리 두 명,
 * 승자 0, 부전, 번호 없음, 읽는 법 괄호 …)가 들어 있다.
 * <br>レスポンスには実際の Sumo-API の形そのままの資料と、わざと入れた異常なケースが含まれている。
 */
class IngestParityTest {

    private static final Path DIR = Path.of("src/test/resources/fixtures");
    private static final String B = "202609";

    @Test
    void live() throws IOException {
        check("live", svc -> svc.live(B, List.of(5, 6)));
    }

    @Test
    void basho() throws IOException {
        check("basho", svc -> svc.basho(B));
    }

    @Test
    void kimarite() throws IOException {
        check("kimarite", IngestService::kimarite);
    }

    @Test
    void rikishis() throws IOException {
        check("rikishis", IngestService::rikishis);
    }

    private void check(String scenario, Consumer<IngestService> work) throws IOException {
        CapturingWriter cap = new CapturingWriter();
        work.accept(new IngestService(new FakeSumoApi(DIR.resolve("api_202609.json")), cap));
        JsonNode want = new ObjectMapper().readTree(DIR.resolve("expected_202609.json").toFile()).get(scenario);

        List<String> diffs = new ArrayList<>();
        int n = Math.max(want.size(), cap.calls.size());
        for (int i = 0; i < n; i++) {
            if (i >= cap.calls.size()) { diffs.add("#" + i + " Java 에 없음: " + want.get(i).get("sql")); continue; }
            if (i >= want.size()) { diffs.add("#" + i + " 파이썬에 없음: " + cap.calls.get(i).sql()); continue; }
            CapturingWriter.Call c = cap.calls.get(i);
            JsonNode w = want.get(i);
            if (!c.sql().name().equals(w.get("sql").asText())) {
                diffs.add("#" + i + " SQL: " + c.sql() + " ≠ " + w.get("sql").asText());
                continue;
            }
            JsonNode wr = w.get("rows");
            if (wr.size() != c.rows().size()) {
                diffs.add("#" + i + " " + c.sql() + " 줄 수: " + c.rows().size() + " ≠ " + wr.size());
                continue;
            }
            for (int r = 0; r < wr.size(); r++) {
                String got = canon(c.rows().get(r));
                String exp = canonJson(wr.get(r));
                if (!got.equals(exp)) diffs.add("#" + i + " " + c.sql() + " 줄 " + r + ": " + got + " ≠ " + exp);
            }
        }
        if (!diffs.isEmpty()) fail(scenario + " — 파이썬과 다름 / Python と違い " + diffs.size() + "건\n"
            + String.join("\n", diffs.subList(0, Math.min(30, diffs.size()))));
        assertEquals(want.size(), cap.calls.size());
    }

    /** 숫자는 값만 (3 = 3.0), 나머지는 글자 그대로 / 数値は値のみ、残りは文字のまま */
    private static String canon(List<Object> row) {
        List<String> out = new ArrayList<>();
        for (Object v : row) {
            if (v == null) out.add("null");
            else if (v instanceof Number num) out.add(new BigDecimal(num.toString()).stripTrailingZeros().toPlainString());
            else if (v instanceof Boolean b) out.add(b.toString());
            else out.add("'" + v + "'");
        }
        return out.toString();
    }

    private static String canonJson(JsonNode row) {
        List<String> out = new ArrayList<>();
        for (JsonNode v : row) {
            if (v.isNull()) out.add("null");
            else if (v.isNumber()) out.add(v.decimalValue().stripTrailingZeros().toPlainString());
            else if (v.isBoolean()) out.add(String.valueOf(v.asBoolean()));
            else out.add("'" + v.asText() + "'");
        }
        return out.toString();
    }
}
