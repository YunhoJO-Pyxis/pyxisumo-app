package com.pyxisumo.app.batch;

import java.util.ArrayList;
import java.util.List;

/** '13-14' 또는 '5' → [13, 14] / [5] */
public final class DayRange {

    private DayRange() {}

    public static List<Integer> parse(String s) {
        List<Integer> out = new ArrayList<>();
        String t = s.strip();
        if (t.contains("-")) {
            int lo = Integer.parseInt(t.substring(0, t.indexOf('-')).strip());
            int hi = Integer.parseInt(t.substring(t.indexOf('-') + 1).strip());
            for (int d = lo; d <= hi; d++) out.add(d);
        } else {
            out.add(Integer.parseInt(t));
        }
        return out;
    }

    /** 오늘과 내일 (내일 대진표는 전날 오후에 나온다) / 今日と明日（翌日の取組は前日の午後に出る） */
    public static List<Integer> todayAndTomorrow(int day) {
        List<Integer> out = new ArrayList<>();
        for (int d = day; d <= Math.min(15, day + 1); d++) out.add(d);
        return out;
    }
}
