package com.pyxisumo.core.site;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 오늘의 대전 꼬리표 — '주목할 대전' 에 올릴지 정한다.
 * <br>今日の取組の札（優勝争い・トップ登場・金星チャンス・7勝7敗・三役対決）。
 * 파이썬 원본: pyxisumo/site/build.py 의 bout_tags (모으는 쪽은 tag_bouts)
 *
 * <p>성적은 모두 <b>그날 대전 전</b>의 것이다. 세키토리는 날마다 싸우므로
 * 패 = (지난 날 수) - (이긴 수) — 쉰 날도 패로 센다.
 *
 * <ul>
 *   <li>race 우승 경쟁 — 8일째부터, 두 사람 다 그 단 선두와 1패 차 이내</li>
 *   <li>lead 선두 출전 — 8일째부터, 한 사람이 선두 (다른 한 사람은 경쟁 밖)</li>
 *   <li>kinboshi 금성 기회 — 마에가시라 대 요코즈나</li>
 *   <li>decider 7승 7패 — 한 사람이라도 7승 7패 (이기면 카치코시, 지면 마케코시)</li>
 *   <li>sanyaku 산야쿠 대결 — 둘 다 코무스비 이상</li>
 * </ul>
 * 위 다섯 중 하나라도 있으면 '주목할 대전' 칸에 한 번 더 모아 보인다.
 */
public final class Badges {

    public static final Set<String> SANYAKU = Set.of("Yokozuna", "Ozeki", "Sekiwake", "Komusubi");
    public static final Set<String> FEATURED = Set.of("race", "lead", "kinboshi", "decider", "sanyaku");

    /**
     * @param d     날 (1~15)
     * @param we    동쪽 선수의 그날 전 승 / le 패
     * @param ww    서쪽 선수의 그날 전 승 / lw 패
     * @param lead  단 → 그 단 선두의 패 수 (그 단 반즈케를 모르면 들어 있지 않다)
     */
    public static List<String> tags(int d, int we, int le, int ww, int lw,
                                    String divE, String divW, String kindE, String kindW,
                                    Map<String, Integer> lead) {
        // 그 단의 반즈케를 모르면(선두를 셀 수 없으면) 우승 경쟁 꼬리표는 달지 않는다
        boolean inE = d >= 8 && lead.containsKey(divE) && le <= lead.get(divE) + 1;
        boolean inW = d >= 8 && lead.containsKey(divW) && lw <= lead.get(divW) + 1;
        List<String> tags = new ArrayList<>();
        if (inE && inW) {
            tags.add("race");
        } else if (d >= 8 && ((lead.containsKey(divE) && le == lead.get(divE))
                              || (lead.containsKey(divW) && lw == lead.get(divW)))) {
            tags.add("lead");
        }
        if ((kindE.equals("Maegashira") && kindW.equals("Yokozuna"))
                || (kindE.equals("Yokozuna") && kindW.equals("Maegashira"))) {
            tags.add("kinboshi");
        }
        if ((we == 7 && le == 7) || (ww == 7 && lw == 7)) tags.add("decider");
        if (SANYAKU.contains(kindE) && SANYAKU.contains(kindW)) tags.add("sanyaku");
        return tags;
    }

    public static boolean featured(List<String> tags) {
        for (String t : tags) if (FEATURED.contains(t)) return true;
        return false;
    }
}
