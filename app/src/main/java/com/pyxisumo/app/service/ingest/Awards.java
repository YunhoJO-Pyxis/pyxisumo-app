package com.pyxisumo.app.service.ingest;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 대회 정보 응답에서 우승·삼상을 뽑는다.
 * <br>場所情報のレスポンスから優勝・三賞を取り出す。
 *
 * <p>센슈라쿠 저녁이면 API 에 벌써 실린다. 예상 반즈케가 오제키·요코즈나 승진을 판단할 때
 * 우승 여부를 보므로, 이것이 없으면 우승한 선수도 '우승 없음' 으로 계산된다.
 * <br>千秋楽の夜には API に載る。予想番付は大関・横綱昇進の判断で優勝の有無を見るため、
 * これがないと優勝した力士も「優勝なし」と計算される。
 *
 * <p>파이썬 원본: pyxisumo/ingest.py 의 parse_awards
 */
public final class Awards {

    private Awards() {}

    /** (상, 단, API 선수 번호) / （賞、段、API の力士番号） */
    public record Award(String award, String division, long rikishiApiId) {}

    /** API 의 삼상 이름 → 표에 적는 이름 / API の三賞名 → 表に書く名前 */
    private static final Map<String, String> PRIZE_CODES = Map.of(
        "shukun-sho", "shukun", "kanto-sho", "kanto", "gino-sho", "gino");

    private static final Set<String> DIVISIONS = Set.of(
        "Makuuchi", "Juryo", "Makushita", "Sandanme", "Jonidan", "Jonokuchi");

    public static List<Award> parse(JsonNode data) {
        List<Award> out = new ArrayList<>();
        if (data == null || !data.isObject()) return out;
        JsonNode yusho = data.get("yusho");
        if (yusho != null && yusho.isArray()) {
            for (JsonNode y : yusho) {
                if (!y.isObject()) continue;
                String div = text(y.get("type"));
                Long rid = Values.asInt(y.get("rikishiId"), null);
                if (DIVISIONS.contains(div) && rid != null && rid != 0) out.add(new Award("yusho", div, rid));
            }
        }
        JsonNode prizes = data.get("specialPrizes");
        if (prizes != null && prizes.isArray()) {
            for (JsonNode p : prizes) {
                if (!p.isObject()) continue;
                String code = PRIZE_CODES.get(text(p.get("type")).toLowerCase(Locale.ROOT));
                Long rid = Values.asInt(p.get("rikishiId"), null);
                if (code != null && rid != null && rid != 0) out.add(new Award(code, "Makuuchi", rid));
            }
        }
        return out;
    }

    private static String text(JsonNode v) {
        return v == null || v.isNull() ? "" : v.asText();
    }
}
