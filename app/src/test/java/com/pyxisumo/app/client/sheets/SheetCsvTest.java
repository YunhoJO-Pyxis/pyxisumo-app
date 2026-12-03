package com.pyxisumo.app.client.sheets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** CSV 읽기 — 파이썬 csv.DictReader 와 같은 결과 / Python csv.DictReader と同じ結果 */
class SheetCsvTest {

    @Test
    void likePythonDictReader() {
        String t = "\"name_ja\",\"name_ko\"\r\n\"大の里\",\"오노사토\"\r\n\"a,b\",\"say \"\"hi\"\"\nx\"\r\n\r\n\"only\"\r\n";
        List<Map<String, String>> rows = SheetCsv.parse(t);
        assertEquals(3, rows.size());
        assertEquals("大の里", rows.get(0).get("name_ja"));
        assertEquals("오노사토", rows.get(0).get("name_ko"));
        assertEquals("a,b", rows.get(1).get("name_ja"));
        assertEquals("say \"hi\"\nx", rows.get(1).get("name_ko"));
        assertEquals("only", rows.get(2).get("name_ja"));
        assertNull(rows.get(2).get("name_ko"));
    }

    @Test
    void bomAndNoTrailingNewline() {
        List<Map<String, String>> rows = SheetCsv.parse("﻿code,name_ko\nyorikiri,요리키리");
        assertEquals(1, rows.size());
        assertEquals("요리키리", rows.get(0).get("name_ko"));
    }
}
