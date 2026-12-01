/**
 * 승패 줄 (星取 — ○ 승 · ● 패 · □ 부전승 · ■ 부전패 · － 휴 · ・ 예정).
 * 星取（○ 勝 · ● 負 · □ 不戦勝 · ■ 不戦敗 · － 休 · ・ 予定）。
 * 파이썬판 build.py 의 hoshi_cells · hoshi_tip · hoshi_for_basho 를 옮긴 것.
 */
import { boutsByRikishiBasho, lastResultDay, type PBout } from "./bouts";
import { pick, t, type Lang } from "./i18n";
import type { BanzukeLineDto } from "./api";
import { i, tf } from "./util";

export const WIN = "○", LOSS = "●", FWIN = "□", FLOSS = "■", REST = "－", PENDING = "・";

/** 칸 하나: [표시, 날(모르면 null), 그날 대전(없으면 null)] / マス一つ */
export type Cell = [string, number | null, PBout | null];

/**
 * 한 선수·한 대회의 승패 줄을 5칸 묶음으로.
 * 一人・一場所の星取を5マスずつに。
 * 세키토리는 15칸을 날짜대로, 마쿠시타 아래는 치른 순서대로 (휴장은 끝에).
 */
export function hoshiCells(bouts: PBout[], sekitori: boolean, lastDay: number, absences = 0): Cell[][] {
  const byDay = new Map<number, [string, PBout]>();
  for (const b of bouts) {
    const day = i(b.day);
    const won = b.won, lost = b.lost, fusen = tf(b.fusen);
    if (won) byDay.set(day, [fusen ? FWIN : WIN, b]);
    else if (lost) byDay.set(day, [fusen ? FLOSS : LOSS, b]);
    else byDay.set(day, [PENDING, b]);
  }
  if (!byDay.size && !absences) return [];
  if (sekitori) {
    const cells: Cell[] = [];
    for (let d = 1; d <= 15; d++) {
      const got = byDay.get(d);
      if (got) cells.push([got[0], d, got[1]]);
      else if (d <= lastDay) cells.push([REST, d, null]);
      else cells.push(["", d, null]);
    }
    while (cells.length && !cells[cells.length - 1][0]) cells.pop();   // 뒤쪽 빈칸 / 後ろの空き
    const groups: Cell[][] = [];
    for (let k = 0; k < cells.length; k += 5) groups.push(cells.slice(k, k + 5));
    return groups;
  }
  const row: Cell[] = [...byDay.keys()].sort((a, b) => a - b).map((d) => [byDay.get(d)![0], d, byDay.get(d)![1]]);
  const rest = Math.max(0, Math.min(absences, 7 - row.length));
  for (let k = 0; k < rest; k++) row.push([REST, null, null]);
  return [row];
}

/** 칸 하나에 마우스를 올렸을 때 — '3일째 ○ 오노사토 · 요리키리' */
export function hoshiTip(mark: string, day: number | null, b: PBout | null, lg: Lang): string {
  const head = day ? t("{d}일째", lg, { d: day }) + " " : "";
  if (!mark) return "";
  if (b === null) return `${head}${mark} ${t("휴장", lg)}`;
  const opp = pick(lg, b.oppName, b.oppJa, b.oppEn) || "?";
  if (mark === PENDING) return `${head}${mark} ${opp} (${t("예정", lg)})`;
  const how = mark === FWIN ? t("부전승", lg) : mark === FLOSS ? t("부전패", lg) : pick(lg, b.kimKo, b.kimJa, b.kimEn);
  return `${head}${mark} ${opp}` + (how ? ` · ${how}` : "");
}

/** 그 대회 반즈케의 사람마다 승패 줄 / その場所の番付の力士ごとの星取 */
export function hoshiForBasho(bid: string, rows: BanzukeLineDto[]): Map<string, Cell[][]> {
  const bouts = boutsByRikishiBasho();
  const last = lastResultDay(bid);
  const out = new Map<string, Cell[][]>();
  for (const r of rows) {
    const rid = String(r.rikishiId), division = String(r.division), absences = i(r.absences);
    const got = bouts.get(`${rid}|${bid}`) ?? [];
    if (!got.length && !(absences && last)) continue;   // 대전 기록이 없는 대회 / 取組記録がない場所
    out.set(rid, hoshiCells(got, division === "Makuuchi" || division === "Juryo", last, absences));
  }
  return out;
}
