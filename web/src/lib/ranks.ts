/**
 * 지위 → 숫자 (파이썬판 ranks.rank_value, predict._slot_ladder).
 * 地位 → 数値（Python 版 ranks.rank_value、predict._slot_ladder）。
 */
import data from "../content/ranks.json";
import { i } from "./util";

const DIVISION_BASE = data.DIVISION_BASE as Record<string, number>;
const RANK_KIND_OFFSET = data.RANK_KIND_OFFSET as Record<string, number>;

/** 전 서열을 정수로 (낮을수록 위). 이상한 값이면 null. / 全序列を整数に（小さいほど上）。不正なら null。 */
export function rankValue(division: string, kind: string, num: unknown, side: string): number | null {
  if (!(division in DIVISION_BASE) || !(kind in RANK_KIND_OFFSET)) return null;
  if (side !== "E" && side !== "W") return null;
  if (division === "Makuuchi" && kind === "Numbered") return null;
  if (division !== "Makuuchi" && kind !== "Numbered") return null;
  return DIVISION_BASE[division] + RANK_KIND_OFFSET[kind] + (Math.max(i(num, 1) || 1, 1) - 1) * 2 + (side === "E" ? 0 : 1);
}

const LADDER_ORDER: [string, string][] = [
  ["Makuuchi", "Yokozuna"], ["Makuuchi", "Ozeki"], ["Makuuchi", "Sekiwake"],
  ["Makuuchi", "Komusubi"], ["Makuuchi", "Maegashira"], ["Juryo", "Numbered"],
  ["Makushita", "Numbered"], ["Sandanme", "Numbered"], ["Jonidan", "Numbered"],
  ["Jonokuchi", "Numbered"],
];

export type RankKey = { division: string; kind: string; num: number; side: string };

/**
 * 나온 지위들로 빈틈 없는 사다리를 만들어 칸 번호를 준다 (1매 = 東西 2칸).
 * 出てきた地位で隙間のない梯子を作り、マス番号を付ける（1枚 = 東西 2マス）。
 */
export function slotLadder(ranks: RankKey[]): Map<string, number> {
  const maxNum = new Map<string, number>();
  for (const r of ranks) {
    const k = `${r.division}|${r.kind}`;
    maxNum.set(k, Math.max(maxNum.get(k) ?? 0, r.num || 1));
  }
  const ladder = new Map<string, number>();
  let n = 0;
  for (const [div, kind] of LADDER_ORDER) {
    const top = maxNum.get(`${div}|${kind}`);
    if (!top) continue;
    for (let num = 1; num <= top; num++) {
      for (const side of ["E", "W"]) ladder.set(`${div}|${kind}|${num}|${side}`, n++);
    }
  }
  return ladder;
}
