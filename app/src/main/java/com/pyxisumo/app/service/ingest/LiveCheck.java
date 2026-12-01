package com.pyxisumo.app.service.ingest;

import com.pyxisumo.app.repository.jdbc.CapturingWriter;
import com.pyxisumo.app.repository.jdbc.IngestSql;
import com.pyxisumo.app.repository.jdbc.LiveCompareReader;
import com.pyxisumo.app.client.sumoapi.SumoApi;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * <b>읽기 전용 비교</b> — Java 수집이 'DB 에 무엇을 쓰려 하는지' 를 만든 뒤, 실제로 DB 에 들어 있는 것(파이썬판이
 * 넣은 것)과 맞춰 본다. DB 에는 아무것도 쓰지 않으므로 운영 중인 사이트에 영향이 없다.
 * <br><b>読み取り専用の比較</b> — Java の収集が「DB に何を書こうとするか」を作り、実際に DB に入っているもの
 * （Python 版が入れたもの）と照らし合わせる。DB には何も書かないので運用中のサイトに影響しない。
 */
@Component
@RequiredArgsConstructor
public class LiveCheck {

    /** Sumo-API (읽기만) / Sumo-API（読むだけ） */
    private final SumoApi api;
    /** DB 에 들어 있는 것 (읽기만) / DB に入っているもの（読むだけ） */
    private final LiveCompareReader read;

    /** 결과 요약 / 結果のまとめ */
    public record Report(String what, int same, List<String> diffs, int onlyApi, int onlyDb) {
        public boolean ok() {
            return diffs.isEmpty() && onlyApi == 0;
        }

        @Override
        public String toString() {
            StringBuilder b = new StringBuilder();
            b.append(String.format("[%s] 같음/同じ %d건 · 다름/違い %d건 · API에만/APIのみ %d건 · DB에만/DBのみ %d건%n",
                what, same, diffs.size(), onlyApi, onlyDb));
            diffs.stream().limit(20).forEach(d -> b.append("    ").append(d).append('\n'));
            if (diffs.size() > 20) b.append("    … 외 ").append(diffs.size() - 20).append("건\n");
            return b.toString();
        }
    }

    public List<Report> run(String bashoId, List<Integer> days) {
        CapturingWriter cap = new CapturingWriter();
        IngestService svc = new IngestService(api, cap);
        svc.bashoMeta(bashoId);
        svc.banzuke(bashoId, IngestService.FULL, null);
        svc.torikumi(bashoId, days, IngestService.FULL);
        svc.lower(bashoId);

        List<Report> out = new ArrayList<>();

        // 반즈케: (api id) → (단, 종류, 매수, 동서, 승, 패, 휴) / 番付
        Map<Object, List<Object>> want = new LinkedHashMap<>();
        for (List<Object> r : cap.rowsOf(IngestSql.UPSERT_BANZUKE)) {
            want.put(r.get(1), Arrays.asList(r.get(2), r.get(3), r.get(4), r.get(5), r.get(7), r.get(8), r.get(9)));
        }
        Map<Object, List<Object>> have = new LinkedHashMap<>();
        for (List<Object> r : read.banzukeByApiId(bashoId)) have.put(r.get(0), r.subList(1, r.size()));
        out.add(compare("반즈케/番付", want, have));

        // 대전: (날, 단, 번호) → (동, 서, 승자, 결정수, 부전) / 取組
        Map<Object, List<Object>> wantT = new LinkedHashMap<>();
        for (List<Object> r : cap.rowsOf(IngestSql.UPSERT_TORIKUMI)) {
            int day = ((Number) r.get(1)).intValue();
            boolean lower = IngestService.LOWER.contains(String.valueOf(r.get(2)));
            if (!lower && !days.contains(day)) continue;
            wantT.put(Arrays.asList(day, r.get(2), ((Number) r.get(3)).longValue()),
                Arrays.asList(r.get(4), r.get(5), r.get(6), r.get(7), r.get(8)));
        }
        Map<Object, List<Object>> haveT = new LinkedHashMap<>();
        for (List<Object> r : read.torikumiByApiId(bashoId, 1, 15)) {
            boolean lower = IngestService.LOWER.contains(String.valueOf(r.get(1)));
            if (!lower && !days.contains((Integer) r.get(0))) continue;
            haveT.put(Arrays.asList(r.get(0), r.get(1), r.get(2)), r.subList(3, r.size()));
        }
        out.add(compare("대전/取組", wantT, haveT));
        return out;
    }

    static Report compare(String what, Map<Object, List<Object>> want, Map<Object, List<Object>> have) {
        int same = 0;
        int onlyApi = 0;
        List<String> diffs = new ArrayList<>();
        for (Map.Entry<Object, List<Object>> e : want.entrySet()) {
            List<Object> h = have.get(e.getKey());
            if (h == null) {
                onlyApi++;
                diffs.add(e.getKey() + ": DB에 없음/DBになし (API " + e.getValue() + ")");
            } else if (sameRow(e.getValue(), h)) {
                same++;
            } else {
                diffs.add(e.getKey() + ": API " + e.getValue() + " ≠ DB " + h);
            }
        }
        int onlyDb = 0;
        for (Object k : have.keySet()) if (!want.containsKey(k)) onlyDb++;
        return new Report(what, same, diffs, onlyApi, onlyDb);
    }

    /** 숫자는 값으로 비교 (Long 3 = Integer 3) / 数値は値で比較 */
    private static boolean sameRow(List<Object> a, List<Object> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Object x = a.get(i);
            Object y = b.get(i);
            if (x instanceof Number nx && y instanceof Number ny) {
                if (nx.doubleValue() != ny.doubleValue()) return false;
            } else if (!Objects.equals(x, y)) {
                return false;
            }
        }
        return true;
    }
}
