package com.pyxisumo.core;

import com.pyxisumo.core.name.Romaji;
import com.pyxisumo.core.predict.PredictPlan;
import com.pyxisumo.core.promo.Promo;
import com.pyxisumo.core.site.Badges;
import com.pyxisumo.core.site.Hoshi;
import com.pyxisumo.core.site.Race;
import com.pyxisumo.core.site.RankChart;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Java 판이 파이썬 판과 <b>같은 결과</b>를 내는지 확인한다.
 * <br>Java 版が Python 版と<b>同じ結果</b>を出すか確認する。
 *
 * <p>정답 파일(src/test/resources/testdata/*.tsv)은 파이썬 코드가 만들었다. 같은 입력을
 * Java 코드에 넣고, 한 줄이라도 다르면 무엇이 다른지 찍고 실패한다.
 * <br>正解ファイルは Python のコードが作った。同じ入力を Java に入れ、一行でも違えば何が違うか表示して失敗する。
 */
class ParityWithPythonTest {

    private static int fails = 0;
    private static int checks = 0;

    private static void check(boolean ok, String what) {
        checks++;
        if (!ok) {
            fails++;
            System.out.println("  다름: " + what);
        }
    }

    private static List<String[]> tsv(Path p) throws IOException {
        List<String[]> out = new ArrayList<>();
        for (String line : Files.readAllLines(p, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("#")) continue;
            out.add(line.split("\t", -1));
        }
        return out;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    @Test
    void sameAsPython() throws IOException {
        fails = 0;
        checks = 0;
        Path dir = Path.of("src/test/resources/testdata");

        // 1) 이름: 괄호 떼기 · 시코나만 · 한글 음역 (읽는 법 있을 때/없을 때/KNOWN 끔)
        System.out.println("[이름] testdata/names.tsv");
        int n = 0;
        for (String[] r : tsv(dir.resolve("names.tsv"))) {
            String en = r[0], jp = r[1];
            String[] split = Romaji.splitReading(jp);
            check(Romaji.shikonaOnly(jp).equals(r[2]), en + " 시코나만: " + Romaji.shikonaOnly(jp) + " ≠ " + r[2]);
            check(nz(split[1]).equals(r[3]), en + " 읽는 법: " + split[1] + " ≠ " + r[3]);
            String a = Romaji.toHangul(en);
            String b = Romaji.toHangul(Romaji.shikonaOnly(en), true, split[1]);
            String c = Romaji.toHangul(en, false, null);
            check(a.equals(r[4]), en + " 로마자만: " + a + " ≠ " + r[4]);
            check(b.equals(r[5]), en + " 읽는 법 사용: " + b + " ≠ " + r[5]);
            check(c.equals(r[6]), en + " KNOWN 끔: " + c + " ≠ " + r[6]);
            n++;
        }
        System.out.println("  " + n + "명 확인");

        // 2) 쥬료 승진 조건: 같은 (매수, 승수, 오른 수, 전체 수) → 같은 조건
        System.out.println("[승진 조건] testdata/promo_rows.tsv → promo_expected.tsv");
        List<int[]> rows = new ArrayList<>();
        for (String[] r : tsv(dir.resolve("promo_rows.tsv"))) {
            rows.add(new int[] {Integer.parseInt(r[0]), Integer.parseInt(r[1]),
                                Integer.parseInt(r[2]), Integer.parseInt(r[3])});
        }
        Promo tab = Promo.fromRows(rows);
        for (String[] r : tsv(dir.resolve("promo_expected.tsv"))) {
            int num = Integer.parseInt(r[0]);
            List<Promo.Cond> got = tab.condition(num);
            String[] want = r[1].isEmpty() ? new String[0] : r[1].split(";");
            boolean same = got.size() == want.length;
            for (int k = 0; same && k < want.length; k++) {
                String[] f = want[k].split(":");
                Promo.Cond g = got.get(k);
                same = g.wins() == Integer.parseInt(f[0])
                    && Math.abs(g.rate() - Double.parseDouble(f[1])) < 1e-6
                    && g.level().equals(f[2]);
            }
            check(same, num + "매목: " + got + " ≠ " + r[1]);
            check(Promo.text(got).equals(r.length > 2 ? r[2] : ""),
                  num + "매목 문구: " + Promo.text(got) + " ≠ " + (r.length > 2 ? r[2] : ""));
            System.out.println("  " + num + "매목  " + Promo.text(got));
        }

        // 3) 화면 문구의 반올림 (파이썬 '{:.0%}' 와 같은지)
        for (String[] r : tsv(dir.resolve("promo_text.tsv"))) {
            List<Promo.Cond> cs = new ArrayList<>();
            for (String part : r[0].split(";")) {
                String[] f = part.split(":");
                cs.add(new Promo.Cond(Integer.parseInt(f[0]), Double.parseDouble(f[1]), f[2]));
            }
            check(Promo.text(cs).equals(r[1]), "문구 " + r[0] + ": " + Promo.text(cs) + " ≠ " + r[1]);
        }

        // 4) 승패 줄
        System.out.println("[승패 줄] testdata/hoshi.tsv");
        n = 0;
        for (String[] r : tsv(dir.resolve("hoshi.tsv"))) {
            List<Hoshi.Bout> bouts = new ArrayList<>();
            if (!r[3].isEmpty()) {
                for (String b : r[3].split(",")) {
                    String[] f = b.split(":");
                    bouts.add(new Hoshi.Bout(Integer.parseInt(f[0]), f[1].equals("W"),
                                             f[1].equals("L"), f[2].equals("1")));
                }
            }
            String got = Hoshi.marks(bouts, r[0].equals("1"), Integer.parseInt(r[1]),
                                     Integer.parseInt(r[2]));
            String want = r.length > 4 ? r[4] : "";
            check(got.equals(want), "승패 줄 " + String.join(" ", r) + ": [" + got + "] ≠ [" + want + "]");
            n++;
        }
        System.out.println("  " + n + "건 확인  예) " + Hoshi.marks(List.of(
            new Hoshi.Bout(1, true, false, false), new Hoshi.Bout(2, false, true, false),
            new Hoshi.Bout(4, true, false, true), new Hoshi.Bout(6, false, false, false)), true, 5, 0));

        // 4-2) 승패 줄 칸의 설명 (마우스를 올렸을 때)
        n = 0;
        for (String[] r : tsv(dir.resolve("hoshi_tip.tsv"))) {
            Integer day = r[1].isEmpty() ? null : Integer.parseInt(r[1]);
            String got = Hoshi.tip(r[0], day, r[2], r[3]);
            check(got.equals(r[4]), "칸 설명 " + String.join(" ", r) + ": " + got + " ≠ " + r[4]);
            n++;
        }
        System.out.println("  칸 설명 " + n + "건 확인  예) " + Hoshi.tip("○", 3, "오노사토", "요리키리"));

        // 5) 우승 경쟁 무리
        System.out.println("[우승 경쟁] testdata/race.tsv");
        n = 0;
        for (String[] r : tsv(dir.resolve("race.tsv"))) {
            List<Race.Entry> people = new ArrayList<>();
            for (String p : r[2].split(";")) {
                String[] f = p.split(":");
                people.add(new Race.Entry(f[0], Integer.parseInt(f[1]), Integer.parseInt(f[2]),
                                          Integer.parseInt(f[3]), Integer.parseInt(f[4])));
            }
            List<String> parts = new ArrayList<>();
            for (Race.Group g : Race.groups(people, Integer.parseInt(r[0]), Integer.parseInt(r[1]))) {
                List<String> ids = new ArrayList<>();
                for (Race.Entry e : g.people()) ids.add(e.id());
                parts.add(g.k() + ":" + g.lossCount() + ":" + (g.same() ? 1 : 0) + ":" + String.join(",", ids));
            }
            String got = String.join("|", parts);
            String want = r.length > 3 ? r[3] : "";
            check(got.equals(want), "우승 경쟁 " + r[0] + "일째: " + got + " ≠ " + want);
            n++;
        }
        System.out.println("  " + n + "건 확인");

        // 6) 대전 꼬리표
        System.out.println("[주목할 대전] testdata/badges.tsv");
        n = 0;
        for (String[] r : tsv(dir.resolve("badges.tsv"))) {
            java.util.Map<String, Integer> lead = new java.util.HashMap<>();
            if (!r[9].isEmpty()) {
                for (String p : r[9].split(",")) {
                    String[] f = p.split(":");
                    lead.put(f[0], Integer.parseInt(f[1]));
                }
            }
            List<String> tags = Badges.tags(Integer.parseInt(r[0]), Integer.parseInt(r[1]),
                Integer.parseInt(r[2]), Integer.parseInt(r[3]), Integer.parseInt(r[4]),
                r[5], r[6], r[7], r[8], lead);
            String got = String.join(",", tags);
            String want = r.length > 10 ? r[10] : "";
            check(got.equals(want), "꼬리표 " + String.join(" ", r) + ": " + got + " ≠ " + want);
            n++;
        }
        System.out.println("  " + n + "건 확인");

        // 7) 지위 그래프 높이
        System.out.println("[지위 그래프] testdata/chart_y.tsv");
        n = 0;
        for (String[] r : tsv(dir.resolve("chart_y.tsv"))) {
            Double got = RankChart.y(r[0], r[1], Integer.parseInt(r[2]), r[3]);
            String want = r.length > 4 ? r[4] : "";
            boolean ok = want.isEmpty() ? got == null
                : got != null && Math.abs(got - Double.parseDouble(want)) < 1e-9;
            check(ok, "그래프 " + String.join(" ", r) + ": " + got + " ≠ " + want);
            n++;
        }
        System.out.println("  " + n + "건 확인");

        // 8) 예상 반즈케를 만들 때 (파이썬 tests/check_predict_plan.py 의 장면들)
        System.out.println("[예측 시점] 센슈라쿠 저녁 · 다음 날 아침");
        check(PredictPlan.evening(false, 12, 6, 0, false, 31).action().equals("none"), "판이 덜 끝남 → 기다림");
        check(PredictPlan.evening(false, 12, 12, 22, false, 31).action().equals("none"), "관취 성적 미완 → 기다림");
        check(PredictPlan.evening(false, 12, 12, 0, false, 31).action().equals("none"), "우승자 없음 → 기다림");
        check(PredictPlan.evening(false, 12, 12, 0, true, 31).action().equals("none"), "하위 단 31명 미완 → 기다림");
        check(PredictPlan.evening(false, 12, 12, 0, true, 2).action().equals("predict"), "하위 단 2명만 미완 → 만든다");
        check(PredictPlan.evening(true, 12, 12, 0, true, 0).action().equals("none"), "이미 있음 → 안 만든다");
        check(PredictPlan.morning(false, 31, 1).action().equals("none"), "아침 1일째, 하위 단 미완 → 기다림");
        check(PredictPlan.morning(false, 31, 2).action().equals("predict"), "아침 2일째 → 그래도 만든다");
        System.out.println("  8건 확인  예) " + PredictPlan.evening(false, 12, 12, 0, true, 31).why());

        System.out.println();
        if (fails > 0) {
            fail("실패 " + fails + "건 / 확인 " + checks + "건 — 위에 찍힌 '다름' 줄을 보세요");
        }
        System.out.println("전부 같음 — 확인 " + checks + "건 (자바판 = 파이썬판)");
    }
}
