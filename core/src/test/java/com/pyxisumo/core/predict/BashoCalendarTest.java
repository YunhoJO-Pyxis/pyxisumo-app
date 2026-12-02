package com.pyxisumo.core.predict;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 대회 날짜 어림 — 2026년 실제 날짜(V2__seed_reference.sql)와 맞춰 본다 / 2026年の実際の日付と照合する */
class BashoCalendarTest {

    @Test
    void startIsSecondSunday() {
        String[][] real = {
            {"202601", "2026-01-11", "2025-12-22"}, {"202603", "2026-03-08", "2026-02-24"},
            {"202605", "2026-05-10", "2026-04-27"}, {"202607", "2026-07-12", "2026-06-29"},
            {"202609", "2026-09-13", "2026-08-31"}, {"202611", "2026-11-08", "2026-10-26"}};
        for (String[] r : real) {
            LocalDate start = LocalDate.parse(r[1]);
            assertEquals(start, BashoCalendar.estimateStart(r[0]), r[0]);
            // 살피기 시작하는 날은 실제 발표일과 같거나 앞이어야 한다 / 見始める日は実際の発表日以前であること
            LocalDate from = BashoCalendar.watchFrom(r[0], null);
            assertTrue(!from.isAfter(LocalDate.parse(r[2])), r[0] + " " + from);
        }
        assertEquals(LocalDate.parse("2027-01-10"), BashoCalendar.estimateStart("202701"));
        assertEquals(LocalDate.parse("2026-12-21"), BashoCalendar.watchFrom("202701", null));
    }

    @Test
    void bashoIds() {
        assertEquals("202611", BashoIds.prev("202701", 1));
        assertEquals("202609", BashoIds.prev("202701", 2));
        assertEquals("202701", BashoIds.next("202611"));
        assertEquals("201611", BashoIds.yearsBefore("202611", 10));
    }
}
