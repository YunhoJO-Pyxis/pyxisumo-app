package com.pyxisumo.app.service.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pyxisumo.app.repository.jdbc.CapturingWriter;
import com.pyxisumo.app.repository.jdbc.IngestSql;
import com.pyxisumo.app.repository.jdbc.LiveCompareReader;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 읽기 전용 비교(check-live) — DB 가 같으면 '같음', 한 경기 결과가 다르면 그 한 건만 '다름'.
 * <br>読み取り専用の比較（check-live）— DB が同じなら「同じ」、一番の結果が違えばその一件だけ「違い」。
 */
class LiveCheckTest {

    private static final Path API = Path.of("src/test/resources/fixtures/api_202609.json");

    /** Java 수집이 쓰려는 것을 그대로 담은 가짜 DB / Java の収集が書こうとする内容をそのまま持つ偽 DB */
    private static LiveCompareReader dbLike(CapturingWriter cap, boolean breakOne) {
        List<List<Object>> banzuke = new ArrayList<>();
        for (List<Object> r : cap.rowsOf(IngestSql.UPSERT_BANZUKE)) {
            banzuke.add(Arrays.asList(r.get(1), r.get(2), r.get(3), r.get(4), r.get(5), r.get(7), r.get(8), r.get(9)));
        }
        List<List<Object>> torikumi = new ArrayList<>();
        for (List<Object> r : cap.rowsOf(IngestSql.UPSERT_TORIKUMI)) {
            torikumi.add(new ArrayList<>(Arrays.asList(((Number) r.get(1)).intValue(), r.get(2),
                ((Number) r.get(3)).longValue(), r.get(4), r.get(5), r.get(6), r.get(7), r.get(8))));
        }
        if (breakOne) torikumi.get(0).set(5, null);          // 첫 경기의 승자를 지운다 / 最初の取組の勝者を消す
        return new LiveCompareReader(null) {
            @Override
            public List<List<Object>> banzukeByApiId(String bashoId) {
                return banzuke;
            }

            @Override
            public List<List<Object>> torikumiByApiId(String bashoId, int fromDay, int toDay) {
                return torikumi;
            }
        };
    }

    @Test
    void sameWhenDbHasWhatJavaWouldWrite() throws IOException {
        CapturingWriter cap = new CapturingWriter();
        FakeSumoApi api = new FakeSumoApi(API);
        new IngestService(api, cap).live("202609", List.of(5, 6));

        List<LiveCheck.Report> ok = new LiveCheck(api, dbLike(cap, false)).run("202609", List.of(5, 6));
        assertTrue(ok.get(0).ok() && ok.get(1).ok(), ok.toString());
        assertTrue(ok.get(0).same() > 100, "반즈케 비교 건수 / 番付の比較件数: " + ok.get(0).same());

        List<LiveCheck.Report> bad = new LiveCheck(api, dbLike(cap, true)).run("202609", List.of(5, 6));
        assertEquals(1, bad.get(1).diffs().size(), bad.get(1).toString());
    }
}
