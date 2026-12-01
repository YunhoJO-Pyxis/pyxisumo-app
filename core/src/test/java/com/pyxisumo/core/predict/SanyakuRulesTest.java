package com.pyxisumo.core.predict;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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
 * 산야쿠 채우기 규칙이 파이썬과 같은지 — 지난 10년 칸(sanyaku_cells.tsv)으로 비율(sanyaku_rate.tsv) 576건.
 * <br>三役の補充ルールが Python と同じか — 過去10年のマスから割合 576 件。
 */
class SanyakuRulesTest {

    private static final Path DIR = Path.of("src/test/resources/testdata");

    private static SanyakuRules load() throws IOException {
        SanyakuRules r = new SanyakuRules();
        for (String line : Files.readAllLines(DIR.resolve("sanyaku_cells.tsv"), StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.isEmpty()) continue;
            String[] f = line.split("\t");
            r.put(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                new SanyakuRules.Cell(Integer.parseInt(f[3]), Integer.parseInt(f[4]), Integer.parseInt(f[5])));
        }
        return r;
    }

    @Test
    void rateSameAsPython() throws IOException {
        SanyakuRules r = load();
        List<String> diffs = new ArrayList<>();
        int n = 0;
        for (String line : Files.readAllLines(DIR.resolve("sanyaku_rate.tsv"), StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.isEmpty()) continue;
            String[] f = line.split("\t");
            double got = r.rate(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]), f[3]);
            double want = Double.parseDouble(f[4]);
            if (Math.abs(got - want) > 1e-12) diffs.add(line + " → Java " + got);
            n++;
        }
        assertEquals(576, n);
        if (!diffs.isEmpty()) fail(String.join("\n", diffs));
    }

    @Test
    void wakamotoharuCase() throws IOException {
        SanyakuRules r = load();
        // 마에가시라 7매목 13승: 세키와케로 바로 간 예 없음, 코무스비는 있음 / 関脇直行の例なし、小結はあり
        assertEquals(0.0, r.rate("Maegashira", 7, 13, "Sekiwake"), 0.0);
        assertTrue(r.rate("Maegashira", 7, 13, "Komusubi") > 0);
        // 마에가시라 1매목 10승(아사노야마)은 세키와케 후보 / 前頭筆頭10勝は関脇の候補
        assertTrue(r.rate("Maegashira", 1, 10, "Sekiwake") > 0);
        // 세키와케 7-8(후지노카와)은 코무스비로 / 関脇7勝8敗は小結へ
        assertTrue(SanyakuRules.sekiwakeToKomusubi("Sekiwake", 7, false));
        assertFalse(SanyakuRules.sekiwakeToKomusubi("Sekiwake", 6, false));
    }
}
