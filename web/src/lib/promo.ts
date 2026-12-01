/**
 * 마쿠시타 1~15매목 → 쥬료 승진 조건 (파이썬판 promo.py).
 * 幕下1〜15枚目 → 十両昇進の条件（Python 版 promo.py）。
 */
import type { PromoRateDto } from "./api";
import { i } from "./util";

export const TOP = 15;
const WINS = [4, 5, 6, 7];
const LIKELY = 0.5;
const SURE = 0.9;
const MIN_N = 3;

export type Cond = [number, number, "likely" | "sure"];

export class PromoTable {
  cells = new Map<string, [number, number]>();
  rate = new Map<string, number>();

  /** 그 매수의 조건 — [(승수, 비율, 'likely'|'sure')] (최대 두 개) */
  condition(num: number | null): Cond[] {
    if (!num || num > TOP) return [];
    let likely: Cond | null = null;
    let sure: Cond | null = null;
    for (const w of WINS) {
      const r = this.rate.get(`${num}|${w}`);
      if (r === undefined) continue;
      if (likely === null && r >= LIKELY) likely = [w, r, "likely"];
      if (sure === null && r >= SURE) sure = [w, r, "sure"];
    }
    if (sure && likely && likely[0] < sure[0]) return [likely, sure];
    if (sure) return [sure];
    return likely ? [likely] : [];
  }
}

/** (매수, 승수, 오른 수, 전체 수) 목록 → 표 / （枚数, 勝数, 上がった数, 全体数）の一覧 → 表 */
export function fromRates(rows: PromoRateDto[]): PromoTable {
  const tab = new PromoTable();
  for (const r of rows) {
    const num = i(r.rankNum, NaN), wins = i(r.wins, NaN);
    if (Number.isNaN(num) || Number.isNaN(wins)) continue;
    tab.cells.set(`${num}|${wins}`, [i(r.up), i(r.n)]);
  }
  const raw = new Map<string, number>();
  for (const [k, [up, n]] of tab.cells) if (n >= MIN_N) raw.set(k, up / n);
  const pooled = new Map<string, number>();
  for (const w of WINS) {
    let upSum = 0, nSum = 0;
    for (let num = TOP; num >= 1; num--) {
      const [up, n] = tab.cells.get(`${num}|${w}`) ?? [0, 0];
      upSum += up;
      nSum += n;
      if (nSum >= MIN_N) pooled.set(`${num}|${w}`, upSum / nSum);
    }
  }
  let up7 = 0, n7 = 0;
  for (let k = 1; k <= TOP; k++) {
    const c = tab.cells.get(`${k}|7`) ?? [0, 0];
    up7 += c[0];
    n7 += c[1];
  }
  if (n7 >= MIN_N) {
    for (let num = 1; num <= TOP; num++) {
      pooled.set(`${num}|7`, Math.max(pooled.get(`${num}|7`) ?? 0, up7 / n7));
    }
  }
  for (let num = 1; num <= TOP; num++) {
    for (const w of WINS) {
      const got: number[] = [];
      for (const src of [raw, pooled]) {
        for (let n2 = num; n2 <= TOP; n2++) {
          for (const w2 of WINS) {
            const v = src.get(`${n2}|${w2}`);
            if (w2 <= w && v !== undefined) got.push(v);
          }
        }
      }
      if (got.length) tab.rate.set(`${num}|${w}`, Math.max(...got));
    }
  }
  return tab;
}
