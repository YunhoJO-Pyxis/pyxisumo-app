package com.pyxisumo.core.rank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 지위 해석이 파이썬과 같은지 — testdata/ranks.tsv (파이썬 parse_rank 가 만든 정답).
 * <br>地位の解釈が Python と同じか — testdata/ranks.tsv（Python の parse_rank が作った正解）。
 */
class RankParserTest {

    @Test
    void sameAsPython() throws IOException {
        List<String> diffs = new ArrayList<>();
        int n = 0;
        for (String line : Files.readAllLines(Path.of("src/test/resources/testdata/ranks.tsv"), StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.isEmpty()) continue;
            String[] f = line.split("\t", -1);
            String raw = f[0];
            String hint = f[1].isEmpty() ? null : f[1];
            String got;
            try {
                Rank r = RankParser.parse(raw, hint);
                got = r.division() + "\t" + r.kind() + "\t" + (r.num() == null ? "" : r.num())
                    + "\t" + r.side() + "\t" + r.value();
            } catch (RankParseException e) {
                got = "ERROR\t\t\t\t";
            }
            String want = String.join("\t", f[2], f[3], f[4], f[5], f[6]);
            if (!got.equals(want)) diffs.add("'" + raw + "' (hint " + hint + "): " + got + " ≠ " + want);
            n++;
        }
        assertTrue(n > 100, "확인한 줄이 너무 적습니다 / 確認した行が少なすぎます: " + n);
        if (!diffs.isEmpty()) fail(String.join("\n", diffs));
    }

    @Test
    void valueOrder() {
        // 요코즈나 < 오제키 < … < 쥬료 < 마쿠시타 (위가 작다) / 上位ほど小さい
        Rank y = RankParser.parse("Yokozuna 1 East", null);
        Rank m17 = RankParser.parse("Maegashira 17 West", null);
        Rank j1 = RankParser.parse("Juryo 1 East", null);
        assertTrue(y.value() < m17.value() && m17.value() < j1.value());
        assertEquals(10_000, j1.value());
    }

    @Test
    void rejectsMissingSide() {
        assertThrows(RankParseException.class, () -> RankParser.parse("Maegashira 3", null));
    }
}
