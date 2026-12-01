package com.pyxisumo.core.site;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 광고 자리 — 파이썬판과 한 글자도 다르지 않은지.
 * <br>広告枠 — Python 版と一文字も違わないか。
 * 정답 파일: testdata/ad_slots.tsv (파이썬 build.py 의 ads_mode / ad_slot 이 만듦)
 */
class AdSlotsTest {

    @Test
    void sameAsPython() throws IOException {
        Path p = Path.of("src/test/resources/testdata/ad_slots.tsv");
        int n = 0;
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] r = line.split("\t", -1);
            assertEquals(r[3], AdSlots.mode(r[0]), "mode(" + r[0] + ")");
            assertEquals(r[4], AdSlots.html(r[1], r[0], r[2]), r[0] + "/" + r[1] + "/" + r[2]);
            n++;
        }
        assertEquals(54, n, "확인한 줄 수 / 確認した行数");
    }

    @Test
    void offIsEmptyAndUnknownSlotFails() {
        // off(또는 null) 면 아무것도 넣지 않는다 / off（または null）なら何も入れない
        assertEquals("", AdSlots.html("top", null, "ko"));
        assertEquals("", AdSlots.html("bottom", "off", "ja"));
        // 정해 둔 두 곳 말고는 받지 않는다 / 決めた2か所以外は受け付けない
        assertThrows(IllegalArgumentException.class, () -> AdSlots.html("side", "placeholder", "ko"));
    }
}
