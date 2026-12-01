package com.pyxisumo.core.predict;

import java.util.HashMap;
import java.util.Map;

/**
 * 빈 산야쿠(세키와케·코무스비)를 채울 때의 규칙 두 가지 — 2027년 1월 예측 의견으로 고쳤다.
 * <br>空いた三役（関脇・小結）を埋めるときのルール二つ — 2027年1月の予想への意見で修正した。
 *
 * <ol>
 *   <li><b>세키와케 7승은 코무스비로 한 칸만</b> — 2016~2026년 실제 15번 모두 그랬다 (7-8, 7-7-1, 7-6-2).
 *       <br><b>関脇の7勝は小結へ半枚だけ</b> — 2016〜2026年の実例15回すべてそうだった。</li>
 *   <li><b>실제로 오른 예가 있는 사람만 후보</b> — '이 자리·이 승수에서 그 지위까지 오른 예' 가 지난 10년에
 *       있어야 빈자리 후보가 된다. 표본이 얇으므로 '더 아래 자리에서 더 적게 이기고도 오른 예' 까지 본다.
 *       마에가시라 7매목 13승은 7매목 아래에서 세키와케로 바로 오른 예가 0 이므로 세키와케 후보가 아니다.
 *       <br><b>実際に上がった例がある力士だけが候補</b> — 「この地位・この勝ち数でその地位まで上がった例」が
 *       過去10年にあること。前頭7枚目13勝は、7枚目以下から関脇へ直行した例が0なので関脇の候補にならない。</li>
 * </ol>
 * 과거 검증(2018~2026): 세키와케·코무스비 맞힘 173 → 185 / 223, 잘못 넣음 39 → 28.
 * <br>파이썬 원본: pyxisumo/predict.py 의 _assign_sanyaku · _fill_rate, pyxisumo/history.py 의 sanyaku_rate
 */
public final class SanyakuRules {

    /** 칸 하나: 세키와케 이상으로 간 수, 코무스비 이상으로 간 수, 전체 / 一マス: 関脇以上、小結以上、全体 */
    public record Cell(int toSekiwake, int toKomusubi, int total) {}

    /** (지위 종류, 매수, 승) → 칸. 코무스비는 매수 1 로 모은다 / （地位の種類, 枚数, 勝ち数）→ マス */
    private final Map<String, Cell> cells = new HashMap<>();

    public void put(String kind, int num, int wins, Cell c) {
        cells.put(kind + "|" + num + "|" + wins, c);
    }

    /** 세키와케 7승(마케코시) → 코무스비로 / 関脇7勝（負け越し）→ 小結へ */
    public static boolean sekiwakeToKomusubi(String kind, int wins, boolean kachikoshi) {
        return "Sekiwake".equals(kind) && wins == 7 && !kachikoshi;
    }

    /**
     * 이 자리·승수에서 target(Sekiwake | Komusubi) 이상으로 오른 비율 — 0 이면 후보가 아니다.
     * (매수 ≥ num, 승 ≤ wins) 인 칸들 중 가장 높은 비율. 코무스비 → 세키와케는 승수만 본다.
     * <br>この地位・勝ち数で target 以上に上がった割合 — 0 なら候補ではない。
     */
    public double rate(String kind, int num, int wins, String target) {
        double best = 0.0;
        for (Map.Entry<String, Cell> e : cells.entrySet()) {
            String[] k = e.getKey().split("\\|");
            Cell c = e.getValue();
            if (!k[0].equals(kind) || Integer.parseInt(k[2]) > wins || c.total() == 0) continue;
            if (kind.equals("Maegashira") && Integer.parseInt(k[1]) < num) continue;
            int hit = target.equals("Sekiwake") ? c.toSekiwake() : c.toKomusubi();
            best = Math.max(best, (double) hit / c.total());
        }
        return best;
    }
}
