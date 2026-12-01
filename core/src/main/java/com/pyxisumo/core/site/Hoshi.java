package com.pyxisumo.core.site;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * 승패 줄 (星取) — ○ 승 · ● 패 · □ 부전승 · ■ 부전패 · － 휴 · ・ 예정.
 * <br>星取（○●□■－・）の並び。関取は15日を5日ごとに区切る。
 * 파이썬 원본: pyxisumo/site/build.py 의 hoshi_marks
 *
 * <ul>
 *   <li>세키토리(마쿠우치·쥬료)는 15칸을 날짜대로 늘어놓는다. 대전이 없는 날은 휴(－),
 *       아직 오지 않은 날은 비운다. 5일마다 한 칸 띄운다 ("○●○●○ ■○●○● ○●○●○").</li>
 *   <li>마쿠시타 아래는 15일 중 7번만 싸우므로 치른 순서대로만 늘어놓고, 휴장은 끝에 붙인다.</li>
 *   <li>칸마다 마우스를 올리면(휴대폰은 누르면) 그날 상대가 보인다 — {@link #tip}
 *       (파이썬 hoshi_tip · hoshi_html). 화면에는 &lt;i title="3일째 ○ 오노사토 · 요리키리"&gt;○&lt;/i&gt;
 *       처럼 들어간다.</li>
 * </ul>
 */
public final class Hoshi {

    public static final String WIN = "○", LOSS = "●", FWIN = "□", FLOSS = "■";
    public static final String REST = "－", PENDING = "・";
    /** 비어 있는 날 (5칸 묶음 중간) — 전각 공백 */
    private static final String BLANK = "　";

    /** 대전 한 번: 날짜, 이겼나, 졌나, 부전인가. 둘 다 false 면 아직 안 싸웠다(예정). */
    public record Bout(int day, boolean won, boolean lost, boolean fusen) {}

    public static String marks(List<Bout> bouts, boolean sekitori, int lastDay, int absences) {
        // 날짜 → 표시 (같은 날이 두 번 오면 나중 것으로 — 파이썬 dict 와 같게)
        Map<Integer, String> byDay = new TreeMap<>();
        for (Bout b : bouts) {
            String m;
            if (b.won()) m = b.fusen() ? FWIN : WIN;
            else if (b.lost()) m = b.fusen() ? FLOSS : LOSS;
            else m = PENDING;
            byDay.put(b.day(), m);
        }
        if (byDay.isEmpty() && absences == 0) return "";

        if (sekitori) {
            List<String> cells = new ArrayList<>();
            for (int d = 1; d <= 15; d++) {
                if (byDay.containsKey(d)) cells.add(byDay.get(d));
                else if (d <= lastDay) cells.add(REST);
                else cells.add("");
            }
            // 뒤쪽 빈칸은 잘라 낸다 (대회 중)
            while (!cells.isEmpty() && cells.get(cells.size() - 1).isEmpty()) {
                cells.remove(cells.size() - 1);
            }
            List<String> groups = new ArrayList<>();
            for (int k = 0; k < cells.size(); k += 5) {
                StringBuilder g = new StringBuilder();
                for (int j = k; j < Math.min(k + 5, cells.size()); j++) {
                    String c = cells.get(j);
                    g.append(c.isEmpty() ? BLANK : c);
                }
                groups.add(g.toString());
            }
            return String.join(" ", groups);
        }

        // 하위 단: 치른 순서대로 (TreeMap 이라 날짜 순) + 휴장은 7번을 넘지 않게 끝에
        StringBuilder sb = new StringBuilder();
        for (String m : byDay.values()) sb.append(m);
        int rest = Math.max(0, Math.min(absences, 7 - byDay.size()));
        sb.append(REST.repeat(rest));
        return sb.toString();
    }

    /**
     * 칸 하나의 설명 (한국어 화면 기준) — '3일째 ○ 오노사토 · 요리키리'.
     * day 를 모르면(하위 단의 휴장) 날을 빼고, 부전은 결정수 대신 '부전승/부전패',
     * 예정은 '(예정)', 휴장은 상대 없이 '휴장'.
     */
    public static String tip(String mark, Integer day, String opponent, String kimarite) {
        if (mark.isEmpty()) return "";
        String head = day != null ? day + "일째 " : "";
        if (mark.equals(REST)) return head + mark + " 휴장";
        String opp = opponent == null || opponent.isEmpty() ? "?" : opponent;
        if (mark.equals(PENDING)) return head + mark + " " + opp + " (예정)";
        String how;
        if (mark.equals(FWIN)) how = "부전승";
        else if (mark.equals(FLOSS)) how = "부전패";
        else how = kimarite == null ? "" : kimarite;
        return head + mark + " " + opp + (how.isEmpty() ? "" : " · " + how);
    }
}
