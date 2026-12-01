/**
 * 여러 페이지가 함께 쓰는 조각 — 반즈케 표, 승패 줄, 우승 경쟁 등.
 * 複数のページで共有する部品 — 番付表、星取、優勝争いなど。
 * 파이썬판 build.py 의 같은 이름 함수들을 React 컴포넌트로 옮긴 것.
 * Python 版 build.py の同名関数を React コンポーネントに移したもの。
 */
import type { ReactNode } from "react";
import type { SideBout } from "../lib/bouts";
import { divName, kyujoTxt, nameSub, rankDisplay, rankKanji, rankShort, recTxt, sideName, statusName, withJa } from "../lib/format";
import { hoshiTip, type Cell as HoshiCell } from "../lib/hoshi";
import { AWARD_NAMES, DIV_NAMES, NAME_NOTE, NAME_NOTE_TITLE, fromEn, isCore, langIndex, nameOf, pick, t, tx, type Lang } from "../lib/i18n";
import { href } from "../lib/paths";
import { Api, type BanzukeLineDto } from "../lib/api";
import { rikishiHref } from "../lib/site";
import { i } from "../lib/util";

/**
 * 선수 이름 — 페이지가 있을 때만 링크 (없는 페이지로 보내면 404).
 * 力士名 — ページがあるときだけリンク（ないページへ送ると 404）。
 */
export function RikishiLink({ lg, id, children }: { lg: Lang; id: unknown; children: ReactNode }) {
  const rid = String(id);
  const u = rikishiHref(lg, rid);   // 그 언어에 없으면 영어 페이지 / その言語になければ英語ページ
  if (!u) {
    return <span className="rk-nopage" data-rikishi={rid}>{children}</span>;
  }
  return <a href={u}>{children}</a>;
}

/** 성적 — '12승 3패' 와 휴장 표시 / 成績 — '12勝3敗' と休場表示 */
export function RecordHtml({ lg, w, l, a }: { lg: Lang; w: unknown; l: unknown; a: unknown }) {
  const body = recTxt(w, l, a, lg);
  if (!body) return null;   // 개막 전에는 줄을 만들지 않는다 / 初日前は行を作らない
  const cls = i(w) > i(l) + i(a) ? "kachi" : i(w) < i(l) + i(a) ? "make" : "";
  const kyujo = kyujoTxt(w, l, a, lg);
  return (
    <span className="bz-rec">
      <span className={cls}>{body}</span>
      {kyujo ? <span className="bz-kyujo">{kyujo}</span> : null}
    </span>
  );
}

export const DIV_ANCHOR: Record<string, string> = {
  Makuuchi: "makuuchi", Juryo: "juryo", Makushita: "makushita",
  Sandanme: "sandanme", Jonidan: "jonidan", Jonokuchi: "jonokuchi",
};

/**
 * '전체 / 마쿠우치 / 쥬료' 고르기 단추 — 누르면 그 단만 남는다 (assets/filter.js).
 * 「全体 / 幕内 / 十両」の絞り込みボタン — 押すとその段だけ残る（assets/filter.js）。
 */
export function DivisionJump({ lg, rows, target = "banzuke" }: { lg: Lang; rows: { division: string | null }[]; target?: string }) {
  const seen: string[] = [];
  const counts = new Map<string, number>();
  for (const r of rows) {
    const d = String(r.division);
    if (!seen.includes(d)) seen.push(d);
    counts.set(d, (counts.get(d) ?? 0) + 1);
  }
  const live = seen.filter((d) => d in DIV_ANCHOR);
  if (live.length < 2) return null;
  const total = live.reduce((s, d) => s + (counts.get(d) ?? 0), 0);
  return (
    <nav className="jumpbar" aria-label={t("단 고르기", lg)} data-filter-for={`#${target}`}
      data-filter-attr="data-division" data-hash-prefix="div-">
      <button type="button" className="jump is-on" data-filter="all">
        {t("전체", lg)} <span>{total}</span>
      </button>
      {live.map((d) => (
        <button type="button" className="jump" data-filter={d} key={d}>
          {divName(d, lg)}{" "}
          <span>{nameSub(lg, nameOf(DIV_NAMES, d, "ja"), divName(d, lg))} {counts.get(d)}</span>
        </button>
      ))}
    </nav>
  );
}

/** 승패 줄 — 칸마다 title 에 그날 상대 / 星取 — マスごとの title にその日の相手 */
export function Hoshi({ lg, groups }: { lg: Lang; groups: HoshiCell[][] }) {
  if (!groups.length) return null;
  const parts: ReactNode[] = [];
  groups.forEach((g, gi) => {
    if (gi > 0) parts.push(" ");
    g.forEach(([mark, day, b], ci) => {
      if (!mark) parts.push("　");
      else parts.push(<i key={`${gi}-${ci}`} title={hoshiTip(mark, day, b, lg)}>{mark}</i>);
    });
  });
  return <span className="bz-hoshi" aria-label={t("날짜별 승패", lg)}>{parts}</span>;
}

/** 반즈케 칸에 붙는 '상대' 한 줄 / 番付欄に付く「相手」一行 */
export function BoutLine({ lg, b, label }: { lg: Lang; b?: SideBout; label: string }) {
  if (!b) return null;
  const mark = b.won ? <span className="bt-win">{t("승", lg)}</span>
    : b.lost ? <span className="bt-lose">{t("패", lg)}</span>
      : <span className="bt-pending">{t("예정", lg)}</span>;
  const rec = b.bouts <= 0 ? t("첫 대전", lg) : tx("역대 {w}승 {l}패", lg, { w: <b key="w">{b.w}</b>, l: <b key="l">{b.l}</b> });
  let kim = "";
  if (b.won || b.lost) kim = b.fusen ? " · " + t("부전", lg) : b.kimarite ? ` · ${b.kimarite}` : "";
  return (
    <div className="bz-bout">
      <span className="bt-day">{label}</span>{" "}
      <RikishiLink lg={lg} id={b.oppId}>{b.opp}</RikishiLink>
      {b.oppRank ? <span className="bt-rank">({b.oppRank})</span> : null}
      {mark}
      <span className="bt-rec">{rec}{kim}</span>
    </div>
  );
}

type SideData = {
  id: string; name: string; ja: unknown; heya: string; heya_ja: unknown; w: unknown; l: unknown; a: unknown;
};

/**
 * 반즈케 표 — 東 | 지위 | 西 를 한 줄로.
 * 番付表 — 東 | 地位 | 西 を一行に。
 * showRecord=false 면 발표된 반즈케 그대로 (성적 없음). / showRecord=false なら発表どおり（成績なし）。
 */
export function BanzukeTable({ lg, rows, tableId = "banzuke", boutLines = [], showRecord = true, hoshi }: {
  lg: Lang; rows: BanzukeLineDto[]; tableId?: string; boutLines?: [string, Map<string, SideBout>][];
  showRecord?: boolean; hoshi?: Map<string, HoshiCell[][]>;
}) {
  type Slot = { division: string; kind: string; num: number; E?: SideData; W?: SideData };
  const slots = new Map<string, Slot>();
  const order: string[] = [];
  for (const r of rows) {
    const { division, rankKind: kind, rankNum: num, side, wins: w, losses: l, absences: a,
      rikishiId: rid, name, nameJa, nameEn, heya, heyaJa, heyaEn } = r;
    const key = `${division}|${kind}|${i(num, 1)}`;
    if (!slots.has(key)) {
      slots.set(key, { division: String(division), kind: String(kind), num: i(num, 1) });
      order.push(key);
    }
    const s = slots.get(key)!;
    const d: SideData = {
      id: String(rid), name: pick(lg, name, nameJa, nameEn), ja: nameJa,
      heya: pick(lg, heya, heyaJa, heyaEn), heya_ja: heyaJa, w, l, a,
    };
    if (side === "E") s.E = d;
    else if (side === "W") s.W = d;
  }

  const sideCell = (d: SideData | undefined, side: "E" | "W") => {
    const cls = "bz-side" + (side === "W" ? " w" : "");
    const label = side === "E" ? "東" : "西";
    if (!d) return <div className={cls + " empty"} data-side={label}></div>;
    const sub = nameSub(lg, d.ja, d.name);
    const hy = withJa(d.heya, nameSub(lg, d.heya_ja, d.heya));
    const hs = hoshi ? hoshi.get(d.id) ?? [] : null;
    return (
      <div className={cls} data-side={label}>
        <div className="bz-name"><RikishiLink lg={lg} id={d.id}>{d.name}</RikishiLink></div>
        {sub ? <div className="bz-ja">{sub}</div> : null}
        {hy ? <div className="bz-heya">{hy}</div> : null}
        {showRecord ? <RecordHtml lg={lg} w={d.w} l={d.l} a={d.a} /> : null}
        {hs ? <Hoshi lg={lg} groups={hs} /> : null}
        {boutLines.map(([lab, m]) => <BoutLine key={lab} lg={lg} b={m.get(d.id)} label={lab} />)}
      </div>
    );
  };

  const out: ReactNode[] = [];
  const seenDiv = new Set<string>();
  for (const key of order) {
    const s = slots.get(key)!;
    const div = s.division;
    if (!seenDiv.has(div)) {
      seenDiv.add(div);
      const head = divName(div, lg);
      const kanji = nameSub(lg, nameOf(DIV_NAMES, div, "ja"), head);
      out.push(
        <div className="div-break" id={DIV_ANCHOR[div] ?? div.toLowerCase()} data-division={div} key={`d-${div}`}>
          {head}{kanji ? ` · ${kanji}` : ""}
        </div>,
      );
    }
    const [head, numtxt] = rankDisplay(s.kind, s.num, div, lg);
    const kanji = nameSub(lg, rankKanji(s.kind, div), head);
    const rkCls = "rk-" + (s.kind !== "Numbered" ? s.kind.toLowerCase() : div.toLowerCase());
    out.push(
      <div className="bz-row" data-division={div} key={key}>
        {sideCell(s.E, "E")}
        <div className={`bz-rank ${rkCls}`}>
          <span className="k">{head}</span>
          <span className="n">{kanji}{numtxt ? " " + numtxt : ""}</span>
        </div>
        {sideCell(s.W, "W")}
      </div>,
    );
  }
  return (
    <div className="banzuke" id={tableId}>
      <div className="bz-head">
        <div>{sideName("E", lg)}</div>
        <div className="c">{t("지위", lg)}</div>
        <div style={{ textAlign: "right" }}>{sideName("W", lg)}</div>
      </div>
      {out}
    </div>
  );
}

// ── 우승 경쟁 / 優勝争い ────────────────────────────────────────────────
const RACE_DIVS = ["Makuuchi", "Juryo"];

/** 한 단의 우승 경쟁 무리 — [k, 패 수, 모두 같은 성적인가, 선수들] (build.race_groups) */
export function raceGroups(people: BanzukeLineDto[], doneDay: number, maxGroups: number): [number, number, boolean, BanzukeLineDto[]][] {
  if (!people.length) return [];
  const remaining = Math.max(0, 15 - doneDay);
  const losses = new Map<string, number>();
  for (const r of people) losses.set(String(r.rikishiId), i(r.losses) + i(r.absences));
  const best = Math.min(...losses.values());
  const out: [number, number, boolean, BanzukeLineDto[]][] = [];
  for (let k = 0; k < maxGroups; k++) {
    const lv = best + k;
    if (k && k > remaining) break;
    const grp = people.filter((r) => losses.get(String(r.rikishiId)) === lv).sort((a, b) => i(a.rankValue) - i(b.rankValue));
    if (!grp.length) continue;
    const w = i(grp[0].wins);
    const same = grp.every((g) => i(g.wins) === w && i(g.losses) + i(g.absences) === lv);
    out.push([k, lv, same, grp]);
  }
  return out;
}

/**
 * '선두 12승 1패 · 1패 차 …' — 대회가 끝나면 '우승 · 삼상'.
 * 「先頭 12勝1敗 · 1敗差 …」— 場所が終われば「優勝 · 三賞」。
 */
export function RaceSection({ lg, bid, rows, doneDay, finished, maxGroups = 3, extraClass = "" }: {
  lg: Lang; bid: string; rows: BanzukeLineDto[]; doneDay: number; finished: boolean; maxGroups?: number; extraClass?: string;
}) {
  if (!doneDay) return null;
  const awards = finished ? Api.findForBasho(bid) : [];
  const remaining = Math.max(0, 15 - doneDay);
  const cards: ReactNode[] = [];
  for (const dv of RACE_DIVS) {
    const people = rows.filter((r) => r.division === dv);
    if (!people.length) continue;
    const head = (
      <div className="race-div">
        {divName(dv, lg)}
        <span>{nameSub(lg, nameOf(DIV_NAMES, dv, "ja"), divName(dv, lg))}</span>
      </div>
    );
    const won = awards.filter((a) => a.division === dv && a.award === "yusho");
    if (finished && won.length) {
      const a = won[0];
      const rk = a.rankKind ? rankShort(a.rankKind, a.rankNum, a.rankDivision, lg) : "";
      const rec = a.wins !== null ? recTxt(a.wins, a.losses, a.absences, lg) : "";
      const prizes: ReactNode[] = [];
      if (dv === "Makuuchi") {
        for (const code of ["shukun", "kanto", "gino"]) {
          awards.filter((x) => x.award === code).forEach((p, k) => {
            prizes.push(
              <li key={`${code}-${k}`}>
                <span className="race-tag">{t(AWARD_NAMES[code], lg)}</span>
                <RikishiLink lg={lg} id={p.rikishiId}>{pick(lg, p.name, p.nameJa, p.nameEn)}</RikishiLink>
                {p.rankKind ? <>{" "}<span className="race-rk">{rankShort(p.rankKind, p.rankNum, p.rankDivision, lg)}</span></> : null}
              </li>,
            );
          });
        }
      }
      cards.push(
        <div className="race-card" key={dv}>
          {head}
          <div className="race-champ">
            <span className="race-tag is-champ">{t("우승", lg)}</span>
            <span className="race-who"><span className="race-rk">{rk}</span><RikishiLink lg={lg} id={a.rikishiId}>{pick(lg, a.name, a.nameJa, a.nameEn)}</RikishiLink></span>
            <span className="race-rec">{rec}</span>
          </div>
          {prizes.length ? <ul className="race-prizes">{prizes}</ul> : null}
        </div>,
      );
      continue;
    }
    const groups = raceGroups(people, doneDay, maxGroups).map(([k, lv, same, grp]) => {
      const rec = same ? recTxt(grp[0].wins, grp[0].losses, grp[0].absences, lg) : t("{l}패", lg, { l: lv });
      const tag = k === 0 ? t("선두", lg) : t("{n}패 차", lg, { n: k });
      return (
        <li className={"race-grp" + (k === 0 ? " is-lead" : "")} key={k}>
          <div className="race-head"><span className="race-tag">{tag}</span><span className="race-rec">{rec}</span></div>
          <div className="race-names">
            {grp.slice(0, 8).map((g) => (
              <span className="race-who" key={String(g.rikishiId)}>
                <span className="race-rk">{rankShort(g.rankKind, g.rankNum, g.division, lg)}</span>
                <RikishiLink lg={lg} id={g.rikishiId}>{pick(lg, g.name, g.nameJa, g.nameEn)}</RikishiLink>
              </span>
            ))}
            {grp.length > 8 ? <span className="race-more">{t("외 {n}명", lg, { n: grp.length - 8 })}</span> : null}
          </div>
        </li>
      );
    });
    cards.push(<div className="race-card" key={dv}>{head}<ol className="race-list">{groups}</ol></div>);
  }
  if (!cards.length) return null;
  let title: string, note: string;
  if (finished && awards.length) { title = t("우승 · 삼상", lg); note = ""; }
  else if (finished) { title = t("최종 성적 상위", lg); note = ""; }
  else {
    title = t("우승 경쟁", lg);
    note = remaining ? t("{d}일째 현재 · 남은 {r}일", lg, { d: doneDay, r: remaining }) : t("{d}일째 현재", lg, { d: doneDay });
  }
  return (
    <section className={"race" + (extraClass ? " " + extraClass : "")}>
      <h2>{title}{note ? <>{" "}<span className="tb-count">{note}</span></> : null}</h2>
      <div className="race-grid">{cards}</div>
    </section>
  );
}

/** 이름의 유래 (첫 화면 맨 아래) / 名前の由来（トップページの一番下） */
export function NameNote({ lg }: { lg: Lang }) {
  // 더한 언어는 영어 문단을 번역해서 / 追加言語は英語の段落を翻訳して
  const title = isCore(lg) ? NAME_NOTE_TITLE[langIndex(lg)] : fromEn(lg, NAME_NOTE_TITLE[2]);
  const paras = isCore(lg) ? NAME_NOTE[langIndex(lg)] : NAME_NOTE[2].map((p) => fromEn(lg, p));
  return (
    <section className="name-note">
      <h2>{title}</h2>
      {paras.map((p, n) => <p key={n}>{p}</p>)}
    </section>
  );
}

/** 대회 상태 표시 / 場所の状態表示 */
export function StatusPill({ lg, status }: { lg: Lang; status: unknown }) {
  return <span className={`status-pill st-${String(status)}`}>{statusName(status, lg)}</span>;
}
