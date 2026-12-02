package com.pyxisumo.core.predict;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

/**
 * 대회 날짜를 DB 에 아직 없을 때 어림한다 — 자동 갱신이 '언제 무엇을 할지' 정하는 데만 쓴다.
 * <br>場所の日付が DB にまだないときに見積もる — 自動更新が「いつ何をするか」決めるためだけに使う。
 *
 * <ul>
 *   <li>초일: 홀수 달의 둘째 일요일 (2026년 6개 대회 모두 그랬다)
 *       <br>初日: 奇数月の第2日曜日（2026年の6場所すべてそうだった）</li>
 *   <li>센슈라쿠: 초일 + 14일 / 千秋楽: 初日 + 14日</li>
 *   <li>반즈케 발표: 보통 초일 13일 전 월요일. 1월(하츠)은 연말연시 때문에 더 이르다
 *       (2026년 1월: 12월 22일 = 20일 전) — 그래서 1월은 20일 전부터 살핀다.
 *       <br>番付発表: 通常は初日13日前の月曜日。1月（初場所）は年末年始のため早い（20日前から見る）。</li>
 * </ul>
 * 실제 날짜가 DB 에 들어오면(대회 정보·발표 확인) 그쪽을 쓴다.
 * <br>実際の日付が DB に入れば（場所情報・発表の確認）そちらを使う。
 */
public final class BashoCalendar {

    private BashoCalendar() {}

    /** 어림 초일 — 그 달의 둘째 일요일 / 見積もりの初日 — その月の第2日曜日 */
    public static LocalDate estimateStart(String bashoId) {
        LocalDate first = LocalDate.of(Integer.parseInt(bashoId.substring(0, 4)), Integer.parseInt(bashoId.substring(4)), 1);
        return first.with(TemporalAdjusters.dayOfWeekInMonth(2, DayOfWeek.SUNDAY));
    }

    /** 반즈케를 살피기 시작할 날 / 番付を見に行き始める日 */
    public static LocalDate watchFrom(String bashoId, LocalDate start) {
        LocalDate s = start != null ? start : estimateStart(bashoId);
        return s.minusDays(bashoId.endsWith("01") ? 20 : 13);
    }
}
