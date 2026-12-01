package com.pyxisumo.core.site;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * CNAME · ads.txt 값 다듬기 — 파이썬판과 같은지.
 * <br>CNAME · ads.txt の値の整え方 — Python 版と同じか。
 * 정답 파일: testdata/root_files.tsv
 */
class SiteRootFilesTest {

    @Test
    void sameAsPython() throws IOException {
        Path p = Path.of("src/test/resources/testdata/root_files.tsv");
        int n = 0;
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] r = line.split("\t", -1);
            String got = switch (r[0]) {
                case "domain" -> SiteRootFiles.domain(r[1]);
                case "pub" -> SiteRootFiles.adsensePub(r[1]);
                case "adstxt" -> SiteRootFiles.adsTxt(r[1]).stripTrailing();
                default -> throw new IllegalStateException(r[0]);
            };
            assertEquals(r[2], got, r[0] + " [" + r[1] + "]");
            n++;
        }
        assertEquals(20, n, "확인한 줄 수 / 確認した行数");
    }
}
