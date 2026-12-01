/**
 * 대전 기록 묶기 — 파이썬판 build.py 의 bouts_by_rikishi_basho · bouts_by_rikishi · day_bouts · tag_bouts.
 * 取組記録のまとめ — Python 版 build.py の同名関数を移したもの。
 */
import { Api, type BanzukeLineDto, type LatestShikonaDto } from "./api";
import { rankShort, shikonaOnly } from "./format";
import { nameLang, pick, type Lang } from "./i18n";
import { i, tf, type Cell } from "./util";

/**
 * 한 선수의 한 판 (선수 쪽에서 본 것).
 * 一人の一番（力士の側から見たもの）。
 */
export type PBout = {
  /** 며칠째 / 何日目 */ day: number | null;
  /** 상대 번호 / 相手の番号 */ oppId: number | null;
  /** 상대 이름 한·일·영 / 相手の名前 韓・日・英 */ oppName: Cell; oppJa: Cell; oppEn: Cell;
  /** 이겼나·졌나 (둘 다 false 면 아직) / 勝ったか・負けたか（両方 false なら未了） */ won: boolean; lost: boolean;
  /** 부전 / 不戦 */ fusen: boolean | null;
  /** 결정수 한·일·영 / 決まり手 韓・日・英 */ kimKo: Cell; kimJa: Cell; kimEn: Cell;
};

let memo: Map<string, PBout[]> | null = null;

/**
 * (선수, 대회) → 그 대회 대전 목록 (날짜순). 키는 "선수id|대회id".
 * （力士, 場所）→ その場所の取組（日付順）。キーは "力士id|場所id"。
 */
export function boutsByRikishiBasho(): Map<string, PBout[]> {
  if (memo) return memo;
  // 선수 번호 → 가장 최근 이름 / 力士番号 → 最新の名前
  const names = new Map<string, LatestShikonaDto>();
  for (const r of Api.findLatestAll()) names.set(String(r.rikishiId), r);
  const out = new Map<string, PBout[]>();
  const rng = Api.findRange();
  const lo = rng && rng.firstBasho ? String(rng.firstBasho) : null;
  const hi = rng ? String(rng.lastBasho) : null;
  if (lo && hi) {
    // 한 해씩 읽는다 (Java 가 한 해씩 내보낸다) / 一年ずつ読む（Java が一年ずつ書き出す）
    for (let y = parseInt(lo.slice(0, 4), 10); y <= parseInt(hi.slice(0, 4), 10); y++) {
      for (const r of Api.findBoutsOfYear(y)) {
        for (const [me, opp] of [[r.eastId, r.westId], [r.westId, r.eastId]]) {
          const nm = names.get(String(opp));
          const won = r.winnerId !== null && String(r.winnerId) === String(me);
          const lost = r.winnerId !== null && String(r.winnerId) !== String(me);
          const key = `${me}|${r.bashoId}`;
          const arr = out.get(key) ?? [];
          arr.push({
            day: r.day, oppId: opp, oppName: nm ? nm.name : "?", oppJa: nm ? nm.nameJa : null, oppEn: nm ? nm.nameEn : null,
            won, lost, fusen: r.isFusen, kimKo: r.kimariteKo, kimJa: r.kimariteJa, kimEn: r.kimariteEn,
          });
          out.set(key, arr);
        }
      }
    }
  }
  for (const v of out.values()) v.sort((a, b) => i(a.day) - i(b.day));
  memo = out;
  return out;
}

let lastDays: Map<string, number> | null = null;

/** 그 대회에서 결과가 들어온 마지막 날 / その場所で結果が入った最後の日 */
export function lastResultDay(bid: string): number {
  if (!lastDays) {
    // 대회마다 한 번에 세어 둔다 (대회 페이지가 수백 장이라 매번 전부 훑으면 느리다)
    // 場所ごとに一度に数えておく（場所ページが数百枚あり、毎回全部見ると遅い）
    lastDays = new Map();
    for (const [key, lst] of boutsByRikishiBasho()) {
      const b = key.slice(key.indexOf("|") + 1);
      for (const x of lst) if (x.won || x.lost) lastDays.set(b, Math.max(lastDays.get(b) ?? 0, i(x.day)));
    }
  }
  return lastDays.get(bid) ?? 0;
}

/** 반즈케 칸에 붙는 상대 한 명의 정보 / 番付欄に付く相手一人の情報 */
export type SideBout = {
  oppId: string; opp: string; oppRank: string; won: boolean; lost: boolean;
  kimarite: string; fusen: boolean; bouts: number; w: number; l: number;
};

/** 어느 하루의 대전을 선수별로 / ある一日の取組を力士別に */
export function boutsByRikishi(bid: string, day: number, lg: Lang): Map<string, SideBout> {
  const by = new Map<string, SideBout>();
  if (!day) return by;
  for (const r of Api.findDay(bid, day)) {
    const isFusen = tf(r.isFusen);
    const eWon = !!r.winnerId && String(r.winnerId) === String(r.eastId);
    const wWon = !!r.winnerId && String(r.winnerId) === String(r.westId);
    const kimarite = pick(lg, r.kimariteKo, r.kimariteJa, r.kimariteEn);
    const eRank = rankShort(r.eastKind, r.eastNum, r.eastDivision, lg);
    const wRank = rankShort(r.westKind, r.westNum, r.westDivision, lg);
    by.set(String(r.eastId), {
      oppId: String(r.westId), opp: pick(lg, r.westName, r.westNameJa, r.westNameEn), oppRank: wRank, won: eWon, lost: wWon,
      kimarite, fusen: isFusen, bouts: i(r.bouts), w: i(r.eastWins), l: i(r.westWins),
    });
    by.set(String(r.westId), {
      oppId: String(r.eastId), opp: pick(lg, r.eastName, r.eastNameJa, r.eastNameEn), oppRank: eRank, won: wWon, lost: eWon,
      kimarite, fusen: isFusen, bouts: i(r.bouts), w: i(r.westWins), l: i(r.eastWins),
    });
  }
  return by;
}

/** 자료가 들어온 최근 두 날 (이른 날부터) / データが入った直近の二日（早い日から） */
export function recentBoutLines(bid: string, lg: Lang): [number, Map<string, SideBout>][] {
  const days = Api.findRecentDays(bid).filter((r) => r && r.day).map((r) => i(r.day));
  const out: [number, Map<string, SideBout>][] = [];
  for (const d of [...days].sort((a, b) => a - b)) {
    const got = boutsByRikishi(bid, d, lg);
    if (got.size) out.push([d, got]);
  }
  return out;
}

/** 오늘의 대전 한 줄의 한쪽 / 今日の取組一行の片側 */
export type Person = { id: string; name: string; ja: string; rank: string; kind: string; div: string };

/** 오늘의 대전 한 줄 / 今日の取組一行 */
export type DayBout = {
  div: string; no: number; ea: string; wa: string; e: Person; w: Person;
  won: "" | "e" | "w"; kim: string; fusen: boolean; bouts: number; ew: number; ww: number;
  badges?: string[]; feat?: boolean;
};

/** 하루치 대전을 대전 단위로 (마쿠우치 먼저) / 一日分の取組を取組単位で（幕内が先） */
export function dayBouts(bid: string, day: number, lg: Lang): DayBout[] {
  if (!day) return [];
  const out: DayBout[] = [];
  for (const r of Api.findDay(bid, day)) {
    const person = (rid: Cell, name: Cell, ja: Cell, en: Cell, d: Cell, k: Cell, n: Cell): Person => {
      let sub = "";
      let shown: string;
      const nl = nameLang(lg);   // 중국어는 한자, 나머지 더한 언어는 로마자 / 中国語は漢字、他はローマ字
      if (nl === "ko") {
        shown = pick("ko", name, ja, en);
        const j = shikonaOnly(String(ja ?? ""));
        sub = j && j !== shown ? j : "";
      } else if (nl === "ja") {
        shown = shikonaOnly(pick("ja", name, ja, en));
      } else {
        shown = pick("en", name, ja, en);
      }
      return { id: String(rid), name: shown, ja: sub, rank: rankShort(k, n, d, lg), kind: String(k ?? ""), div: String(d ?? "") };
    };
    const win = r.winnerId !== null ? String(r.winnerId) : "";
    out.push({
      div: String(r.division), no: i(r.matchNo),
      ea: r.eastApiId !== null ? String(r.eastApiId) : "",
      wa: r.westApiId !== null ? String(r.westApiId) : "",
      e: person(r.eastId, r.eastName, r.eastNameJa, r.eastNameEn, r.eastDivision, r.eastKind, r.eastNum),
      w: person(r.westId, r.westName, r.westNameJa, r.westNameEn, r.westDivision, r.westKind, r.westNum),
      won: win && win === String(r.eastId) ? "e" : win && win === String(r.westId) ? "w" : "",
      kim: pick(lg, r.kimariteKo, r.kimariteJa, r.kimariteEn),
      fusen: tf(r.isFusen),
      bouts: i(r.bouts), ew: i(r.eastWins), ww: i(r.westWins),
    });
  }
  const order: Record<string, number> = { Makuuchi: 0, Juryo: 1 };
  out.sort((a, b) => (order[a.div] ?? 9) - (order[b.div] ?? 9) || a.no - b.no);
  return out;
}

export const FEATURED = ["race", "lead", "kinboshi", "decider", "sanyaku"];
const SANYAKU_KINDS = ["Yokozuna", "Ozeki", "Sekiwake", "Komusubi"];

/** 한 대전의 꼬리표 (build.bout_tags) / 一番の札 */
export function boutTags(d: number, recE: [number, number], recW: [number, number], de: string, dw: string,
  kindE: string, kindW: string, lead: Map<string, number>): string[] {
  const [we, le] = recE;
  const [ww, lw] = recW;
  const inE = d >= 8 && lead.has(de) && le <= lead.get(de)! + 1;
  const inW = d >= 8 && lead.has(dw) && lw <= lead.get(dw)! + 1;
  const tags: string[] = [];
  if (inE && inW) tags.push("race");
  else if (d >= 8 && ((lead.has(de) && le === lead.get(de)) || (lead.has(dw) && lw === lead.get(dw)))) tags.push("lead");
  const pair = new Set([kindE, kindW]);
  if (pair.size === 2 && pair.has("Maegashira") && pair.has("Yokozuna")) tags.push("kinboshi");
  if ((we === 7 && le === 7) || (ww === 7 && lw === 7)) tags.push("decider");
  if (SANYAKU_KINDS.includes(kindE) && SANYAKU_KINDS.includes(kindW)) tags.push("sanyaku");
  return tags;
}

/** 대전마다 꼬리표와 '주목' 표시 — 그날 대전 전의 성적으로 (build.tag_bouts) */
export function tagBouts(bid: string, byDay: Map<number, DayBout[]>, rows: BanzukeLineDto[]): void {
  const bouts = boutsByRikishiBasho();
  const divOf = new Map<string, string>();
  for (const r of rows) divOf.set(String(r.rikishiId), String(r.division));
  const pre = (rid: string, d: number): [number, number] => {
    const w = (bouts.get(`${rid}|${bid}`) ?? []).filter((x) => i(x.day) < d && x.won).length;
    return [w, d - 1 - w];
  };
  for (const [d, lst] of byDay) {
    const lead = new Map<string, number>();
    for (const [rid, dv] of divOf) lead.set(dv, Math.min(lead.get(dv) ?? 99, pre(rid, d)[1]));
    for (const b of lst) {
      const de = divOf.get(b.e.id) ?? b.e.div;
      const dw = divOf.get(b.w.id) ?? b.w.div;
      const tags = boutTags(d, pre(b.e.id, d), pre(b.w.id, d), de, dw, b.e.kind, b.w.kind, lead);
      b.badges = tags;
      b.feat = tags.some((x) => FEATURED.includes(x));
    }
  }
}
