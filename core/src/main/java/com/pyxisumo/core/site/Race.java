package com.pyxisumo.core.site;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 우승 경쟁 — '선두 12승 1패 · 1패 차 … · 2패 차 …'.
 * <br>優勝争い — トップ・1差・2差のグループ分け。
 * 파이썬 원본: pyxisumo/site/build.py 의 race_groups (화면은 race_section)
 *
 * <ul>
 *   <li>휴장은 패로 센다 (우승 경쟁에서 쉰 날은 진 것과 같다).</li>
 *   <li>선두의 패 수 + k 인 사람들을 한 무리로 (k = 0, 1, 2 … maxGroups-1).</li>
 *   <li>남은 날(15 - doneDay)보다 패 차가 큰 무리는 따라잡을 수 없으므로 넣지 않는다.</li>
 *   <li>무리 안은 지위 순 (rankValue 가 작을수록 높다). 같으면 원래 순서 (안정 정렬).</li>
 *   <li>무리 전원이 같은 성적이면 '12승 1패' 로, 아니면 '1패' 처럼 패 수만 보인다
 *       (same = true / false).</li>
 * </ul>
 */
public final class Race {

    /** 반즈케 한 줄: 선수 번호, 지위 순서값, 승, 패, 휴 */
    public record Entry(String id, int rankValue, int wins, int losses, int absences) {}

    /** 한 무리: 선두와 k 패 차, 패 수(휴 포함), 모두 같은 성적인가, 선수들 */
    public record Group(int k, int lossCount, boolean same, List<Entry> people) {}

    public static List<Group> groups(List<Entry> people, int doneDay, int maxGroups) {
        List<Group> out = new ArrayList<>();
        if (people.isEmpty()) return out;
        int remaining = Math.max(0, 15 - doneDay);

        Map<String, Integer> lossOf = new HashMap<>();
        int best = Integer.MAX_VALUE;
        for (Entry r : people) {
            int lv = r.losses() + r.absences();
            lossOf.put(r.id(), lv);
            best = Math.min(best, lv);
        }

        for (int k = 0; k < maxGroups; k++) {
            int lv = best + k;
            if (k > 0 && k > remaining) break;
            List<Entry> grp = new ArrayList<>();
            for (Entry r : people) {
                if (lossOf.get(r.id()) == lv) grp.add(r);
            }
            if (grp.isEmpty()) continue;
            grp.sort((a, b) -> Integer.compare(a.rankValue(), b.rankValue()));  // 안정 정렬
            int w = grp.get(0).wins();
            boolean same = true;
            for (Entry g : grp) {
                if (g.wins() != w || g.losses() + g.absences() != lv) same = false;
            }
            out.add(new Group(k, lv, same, grp));
        }
        return out;
    }
}
