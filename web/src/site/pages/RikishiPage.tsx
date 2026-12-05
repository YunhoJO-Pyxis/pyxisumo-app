/**
 * 선수 페이지 — 프로필 · 지위 그래프 · 대회별 성적(그 대회 대전) · 상대 전적. 파이썬판 build_rikishi.
 * 力士ページ — プロフィール · 地位グラフ · 場所別成績（その場所の取組）· 対戦成績。Python 版 build_rikishi。
 */
import type { ReactNode } from "react";
import { boutsByRikishiBasho, type PBout } from "../../lib/bouts";
import { Api, type AwardDto, type OpponentDto, type RikishiHistoryDto, type RikishiProfileDto } from "../../lib/api";
import { bashoLabel, divName, namePair, nameSub, rankShort, rankText, recTxt, shikonaOnly } from "../../lib/format";
import { AWARD_NAMES, DIV_NAMES, LANGS, nameOf, pick, t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { genLine, hasPageIn, rikishiHref } from "../../lib/site";
import { comma, f, i, tf } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { params as heyaParams } from "./HeyaOnePage";
import { originText, parseShusshin } from "../../lib/origin";
import { hasOriginPage } from "./OriginPage";
import { RikishiLink } from "../parts";

// ── 자료를 한 번에 묶어 둔다 (선수마다 묻지 않는다) / データを一度にまとめる ──────────
type Store = {
  /** 모든 선수 프로필 / 全力士のプロフィール */
  people: RikishiProfileDto[];
  /** 선수 번호 → 프로필 / 力士番号 → プロフィール */
  byId: Map<string, RikishiProfileDto>;
  /** 선수 번호 → 대회별 지위·성적 (최신부터) / 力士番号 → 場所別の地位・成績（新しい順） */
  hist: Map<string, RikishiHistoryDto[]>;
  /** 선수 번호 → 많이 붙은 상대 / 力士番号 → よく対戦した相手 */
  opps: Map<string, OpponentDto[]>;
  /** 선수 번호 → 우승·삼상 / 力士番号 → 優勝・三賞 */
  awards: Map<string, AwardDto[]>;
  /** 선수 번호 → (대회 → 금성 수) / 力士番号 →（場所 → 金星の数） */
  kin: Map<string, Map<string, number>>;
};
let store: Store | null = null;

function data(): Store {
  if (store) return store;
  const people = Api.findProfiles();
  const byId = new Map(people.map((p) => [String(p.id), p] as [string, RikishiProfileDto]));
  const hist = new Map<string, RikishiHistoryDto[]>();
  for (const r of Api.findAllHistory()) {
    const k = String(r.rikishiId);
    (hist.get(k) ?? hist.set(k, []).get(k)!).push(r);
  }
  const opps = new Map<string, OpponentDto[]>();
  for (const r of Api.findTopOpponentsAll()) {
    const k = String(r.rikishiId);
    (opps.get(k) ?? opps.set(k, []).get(k)!).push(r);
  }
  const awards = new Map<string, AwardDto[]>();
  for (const r of Api.findAllAwards()) {
    const k = String(r.rikishiId);
    (awards.get(k) ?? awards.set(k, []).get(k)!).push(r);
  }
  const kin = new Map<string, Map<string, number>>();
  for (const r of Api.findKinboshiAll()) {
    const k = String(r.rikishiId);
    (kin.get(k) ?? kin.set(k, new Map()).get(k)!).set(String(r.bashoId), i(r.count));
  }
  store = { people, byId, hist, opps, awards, kin };
  return store;
}

/** 페이지를 만들 선수 id 들 — 더한 언어는 세키토리 경험자만 / ページを作る力士 id — 追加言語は関取経験者のみ */
export function params(lg: Lang): string[] {
  const has = hasPageIn(lg);
  return data().people.map((p) => String(p.id)).filter((id) => has.has(id));
}

function person(id: string): RikishiProfileDto {
  const p = data().byId.get(id);
  if (!p) throw new Error(`선수가 없습니다 / 力士がいません: ${id}`);
  return p;
}

export function meta(lg: Lang, id: string): Meta {
  const p = person(id);
  const disp = pick(lg, p.name, p.nameJa, p.nameEn);
  // 제목에는 시코나만 (본명은 빼고) — '大の里　泰輝' → '大の里' / タイトルは四股名だけ（本名は除く）
  // 한국어 페이지는 한자 이름도 — 한자로 찾는 사람이 많다 / 韓国語ページは漢字名も
  const sk = shikonaOnly(disp) || disp;
  const ja = shikonaOnly(p.nameJa);
  const shown = lg === "ko" && ja && ja !== sk ? `${sk} (${ja})` : sk;
  return {
    title: t("{name} 프로필·성적", lg, { name: shown }),
    // 한자 이름이 없으면 빈 괄호 '()' 를 붙이지 않는다 / 漢字名がなければ空の括弧を付けない
    description: t("{name} 프로필 · 성적 이력 · 상대 전적", lg, {
      name: p.nameJa && String(p.nameJa) !== String(disp) ? `${disp} (${p.nameJa})` : String(disp),
    }),
  };
}

// ── 지위 변화 그래프 / 地位の推移グラフ ──────────────────────────────────
const CHART_BANDS: [string, number, number | null][] = [
  ["Makuuchi", 0.0, null], ["Juryo", 21.5, 1.0], ["Makushita", 35.5, 0.4],
  ["Sandanme", 59.5, 0.2], ["Jonidan", 79.5, 0.15], ["Jonokuchi", 97.5, 0.3],
];
const CHART_BOTTOM = 108.0;
const KIND_Y: Record<string, number> = { Yokozuna: 0, Ozeki: 1, Sekiwake: 2, Komusubi: 3 };

/** 반즈케에서 몇 번째 자리인가를 단마다 다른 비율로 / 番付で何番目かを段ごとに違う比率で */
export function chartY(division: string, kind: string, num: unknown, side: string): number | null {
  const n = Math.max(1, i(num, 1));
  const w = side === "W" ? 0.3 : 0;
  if (division === "Makuuchi") {
    if (kind in KIND_Y) return KIND_Y[kind] + 0.2 + w;
    return Math.min(3 + n, 21) + w;
  }
  for (const [dv, top, step] of CHART_BANDS.slice(1)) {
    if (dv === division) {
      const nxt = CHART_BANDS.find((b) => b[1] > top)?.[1] ?? CHART_BOTTOM;
      return Math.min(top + (n - 0.5) * step! + w * step!, nxt - 0.1);
    }
  }
  return null;
}

/**
 * 파이썬 repr(float) 과 같은 모양 — 12.0 / 987.5 / 45.199999999999996
 * Python の repr(float) と同じ形。
 */
function pyRepr(x: number): string {
  const s = String(x);
  return Number.isInteger(x) && !s.includes("e") ? s + ".0" : s;
}

function RankChart({ lg, hist }: { lg: Lang; hist: RikishiHistoryDto[] }) {
  type Pt = [string, number, string, string, string];
  const pts: Pt[] = [];
  for (const h of [...hist].reverse()) {
    const { bashoId: bid, division: div, wins: w, losses: l, absences: a, rankKind: kind, rankNum: num, side } = h;
    const y = chartY(String(div), String(kind), num, String(side));
    if (y === null) continue;
    const cls = i(a) >= 7 && i(w) === 0 ? "ky" : i(w) > i(l) + i(a) ? "kk" : i(w) < i(l) + i(a) ? "mk" : "ev";
    const tip = `${bashoLabel(bid, lg)} · ${rankText(kind, num, side, div, lg)} · ${recTxt(w, l, a, lg)}`;
    pts.push([String(bid), y, cls, tip, String(div)]);
  }
  if (pts.length < 2) return null;
  const divs = new Set(pts.map((p) => p[4]));
  const bands: [string, number, number][] = CHART_BANDS.map(([dv, top], k) =>
    [dv, top, k + 1 < CHART_BANDS.length ? CHART_BANDS[k + 1][1] : CHART_BOTTOM]);
  const shown = bands.filter((b) => divs.has(b[0]));
  const y0 = Math.min(...shown.map((b) => b[1]));
  const y1 = Math.max(...shown.map((b) => b[2]));
  const span = Math.max(y1 - y0, 1);
  const n = pts.length;
  const W = 1000, H = 100;
  const X = (k: number) => Math.round((12 + ((W - 24) * k) / (n - 1)) * 100) / 100;
  const Y = (y: number) => Math.round((4 + ((y - y0) / span) * (H - 8)) * 1000) / 1000;
  const fx = (v: number, d: number) => v.toFixed(d);

  const rects: ReactNode[] = [];
  const labels: ReactNode[] = [];
  bands.filter((b) => b[2] > y0 && b[1] < y1).forEach(([dv, top, bot], k) => {
    const t0 = Math.max(top, y0), t1 = Math.min(bot, y1);
    rects.push(<rect key={k} className={`b${k % 2}`} x="0" y={pyRepr(Y(t0))} width={pyRepr(W)} height={pyRepr(Y(t1) - Y(t0))} />);
    labels.push(
      <span key={k} className="rc-band" style={{ top: `${fx(Y(t0), 2)}%`, height: `${fx(Y(t1) - Y(t0), 2)}%` }}>
        {lg === "ja" ? nameOf(DIV_NAMES, dv, "ja") : divName(dv, lg)}
      </span>,
    );
  });
  const line = pts.map((p, k) => `${pyRepr(X(k))},${pyRepr(Y(p[1]))}`).join(" ");
  const dots = pts.map((p, k) => (
    <i key={k} className={`d ${p[2]}`} style={{ left: `${fx((X(k) / W) * 100, 2)}%`, top: `${fx(Y(p[1]), 2)}%` }} title={p[3]}></i>
  ));
  const years: [number, string][] = [];
  let lastY: string | null = null;
  pts.forEach((p, k) => {
    const yr = p[0].slice(0, 4);
    if (yr !== lastY) { years.push([k, yr]); lastY = yr; }
  });
  const ticks: ReactNode[] = [];
  let lastX = -100;
  for (const [k, yr] of years) {
    const x = (X(k) / W) * 100;
    if (x - lastX >= 6) {
      ticks.push(<span key={yr} style={{ left: `${fx(x, 2)}%` }}>{yr}</span>);
      lastX = x;
    }
  }
  const marks: ReactNode[] = [];
  const MARKS: [string, string, number][] = [
    ["Makuuchi", "Maegashira", 1], ["Makuuchi", "Maegashira", 5], ["Makuuchi", "Maegashira", 10],
    ["Makuuchi", "Maegashira", 15], ["Juryo", "Numbered", 5], ["Juryo", "Numbered", 10],
    ["Makushita", "Numbered", 15], ["Makushita", "Numbered", 30], ["Makushita", "Numbered", 45],
    ["Sandanme", "Numbered", 50], ["Jonidan", "Numbered", 50],
  ];
  for (const [dv, kind, num] of MARKS) {
    if (!divs.has(dv)) continue;
    const yy = chartY(dv, kind, num, "E");
    if (yy === null || !(y0 < yy && yy < y1)) continue;
    marks.push(<span key={`${dv}${num}`} className="rc-tick" style={{ top: `${fx(Y(yy), 2)}%` }}>{rankShort(kind, num, dv, lg)}</span>);
  }
  return (
    <figure className="rank-chart">
      <div className="rc-plot">
        <svg viewBox={`0 0 ${W} ${H}`} preserveAspectRatio="none" role="img" aria-label={t("대회별 지위 변화", lg)}>
          {rects}
          <polyline className="ln" points={line} />
        </svg>
        <div className="rc-dots">{dots}</div>
        {labels}{marks}
      </div>
      <div className="rc-x">{ticks}</div>
      <p className="rc-legend">
        <span className="d kk"></span>{t("카치코시", lg)}
        <span className="d mk"></span>{t("마케코시", lg)}
        <span className="d ev"></span>{t("7승 7패 등 동수", lg)}
        <span className="d ky"></span>{t("전휴", lg)}
      </p>
    </figure>
  );
}

// ── 요약 카드 / 要約カード ───────────────────────────────────────────────
function honors(awards: AwardDto[], kin: Map<string, number>): Map<string, number> {
  const c = new Map<string, number>();
  for (const { award, division: div } of awards) {
    const key = award === "yusho" && div === "Makuuchi" ? "yusho_m" : award === "yusho" ? "yusho_o" : String(award);
    c.set(key, (c.get(key) ?? 0) + 1);
  }
  c.set("kinboshi", [...kin.values()].reduce((s, v) => s + v, 0));
  return c;
}

function ProfileCards({ lg, p, hist, hon }: { lg: Lang; p: RikishiProfileDto; hist: RikishiHistoryDto[]; hon: Map<string, number> }) {
  const { bestKind, bestNum, bestSide, bestDivision: bestDiv, totalWins: tw, totalLosses: tl, totalAbsences: ta } = p;
  const nSeki = hist.filter((h) => ["Makuuchi", "Juryo"].includes(String(h.division))).length;
  const nMaku = hist.filter((h) => h.division === "Makuuchi").length;
  const cards: ReactNode[] = [
    <div className="stat" key="best"><span className="k">{t("최고 지위", lg)}</span>
      <span className="v v-sm">{rankText(bestKind, bestNum, bestSide, bestDiv, lg) || "—"}</span></div>,
    <div className="stat" key="total"><span className="k">{t("통산 (수록분)", lg)}</span>
      <span className="v v-sm">{t("{w}승 {l}패", lg, { w: i(tw), l: i(tl) })}</span>
      <span className="d">{i(ta) ? t("{a}휴", lg, { a: i(ta) }) + " · " : ""}{t("{n}개 대회", lg, { n: hist.length })}</span></div>,
  ];
  if (nSeki) {
    cards.push(
      <div className="stat" key="seki"><span className="k">{t("세키토리 재적", lg)}</span>
        <span className="v">{nSeki}</span><span className="d">{t("개 대회", lg)}{nMaku ? ` · ${t("마쿠우치 {n}", lg, { n: nMaku })}` : ""}</span></div>,
    );
  }
  const yu = hon.get("yusho_m") ?? 0;
  const yo = hon.get("yusho_o") ?? 0;
  if (yu || yo) {
    cards.push(
      <div className="stat is-gold" key="yusho"><span className="k">{t("우승", lg)}</span>
        <span className="v">{yu || yo}</span><span className="d">
          {yu ? divName("Makuuchi", lg) : t("하위 단", lg)}{yu && yo ? ` · ${t("하위 단 {n}", lg, { n: yo })}` : ""}</span></div>,
    );
  }
  const sansho = ["shukun", "kanto", "gino"].filter((k) => hon.get(k)).map((k) => [k, hon.get(k)!] as [string, number]);
  if (sansho.length) {
    cards.push(
      <div className="stat" key="sansho"><span className="k">{t("삼상", lg)}</span>
        <span className="v">{sansho.reduce((s, [, v]) => s + v, 0)}</span><span className="d">
          {sansho.map(([k, v]) => `${t(AWARD_NAMES[k], lg)} ${v}`).join(" · ")}</span></div>,
    );
  }
  if (hon.get("kinboshi")) {
    cards.push(
      <div className="stat" key="kin"><span className="k">{t("금성", lg)}</span>
        <span className="v">{hon.get("kinboshi")}</span>
        <span className="d">{t("마에가시라로 요코즈나를 이긴 수", lg)}</span></div>,
    );
  }
  return <div className="grid profile-grid">{cards}</div>;
}

/** 한 대회의 대전을 날짜순으로 펼친다 (<details> — 스크립트 없음) / 一場所の取組を日付順に */
function BashoBouts({ lg, bouts, bid }: { lg: Lang; bouts: PBout[]; bid: string }) {
  if (!bouts.length) return null;
  return (
    <tr className="hb-row"><td colSpan={3}><details>
      <summary>{t("이 대회 대전 {n}경기", lg, { n: bouts.length })}</summary>
      <ol className="hb">{bouts.map((x, k) => {
        const { day, oppId, oppName: oKo, oppJa: oJa, oppEn: oEn, won, lost, fusen, kimKo: kKo, kimJa: kJa, kimEn: kEn } = x;
        const mark = tf(won) ? <span className="bt-win">{t("승", lg)}</span>
          : tf(lost) ? <span className="bt-lose">{t("패", lg)}</span>
            : <span className="bt-pending">{t("예정", lg)}</span>;
        const kim = tf(won) || tf(lost) ? (tf(fusen) ? t("부전", lg) : pick(lg, kKo, kJa, kEn)) : "";
        return (
          <li key={k}>
            <span className="hb-day">{t("{d}일째", lg, { d: i(day) })}</span>
            <RikishiLink lg={lg} id={oppId}>{pick(lg, oKo, oJa, oEn)}</RikishiLink>
            {mark}
            {kim ? <span className="hb-kim">{kim}</span> : null}
          </li>
        );
      })}</ol>
      <p className="hb-more"><a href={href(lg, `banzuke/${bid}`)}>{t("이 대회 반즈케 전체 보기", lg)}</a></p>
    </details></td></tr>
  );
}

export default function RikishiPage({ lg, id }: { lg: Lang; id: string }) {
  const d = data();
  const p = person(id);
  const { id: rid, name, nameJa, nameEn, heya, heyaJa, heyaEn, shusshin, heightCm: height, weightKg: weight,
    retiredBasho: retired } = p;
  const hist = d.hist.get(String(rid)) ?? [];
  const opps = (d.opps.get(String(rid)) ?? []).slice(0, 20);
  const disp = pick(lg, name, nameJa, nameEn);
  const sub = nameSub(lg, nameJa, disp);
  const myAwards = d.awards.get(String(rid)) ?? [];
  const myKin = d.kin.get(String(rid)) ?? new Map<string, number>();
  const hon = honors(myAwards, myKin);
  const bouts = boutsByRikishiBasho();

  const hrows: ReactNode[] = [];
  hist.forEach((h, k) => {
    const { bashoId: h0, division: h4, wins: h5, losses: h6, absences: h7, rankKind: h8, rankNum: h9, side: h10 } = h;
    const tags = myAwards.filter((a) => a.bashoId === String(h0) && String(a.award) in AWARD_NAMES)
      .map((a) => t(AWARD_NAMES[String(a.award)], lg));
    const kn = myKin.get(String(h0));
    if (kn) tags.push(t("금성", lg) + (kn > 1 ? ` ×${kn}` : ""));
    const cls = i(h5) > i(h6) + i(h7) ? "kachi" : i(h5) < i(h6) + i(h7) ? "make" : "";
    hrows.push(
      <tr key={`h${k}`}>
        <td className="num">{bashoLabel(h0, lg)}</td>
        <td className="name">{rankText(h8, h9, h10, h4, lg)}</td>
        <td className="num"><span className={cls}>{recTxt(h5, h6, h7, lg)}</span>
          {tags.map((tg, n) => <span key={n} className={"hist-tag" + (tg === t("우승", lg) ? " is-yusho" : "")}>{tg}</span>)}</td>
      </tr>,
    );
    hrows.push(<BashoBouts key={`b${k}`} lg={lg} bouts={bouts.get(`${rid}|${h0}`) ?? []} bid={String(h0)} />);
  });

  const meta: ReactNode[] = [];
  if (heya) {
    const label = t("{heya} 소속", lg, { heya: namePair(lg, heya, heyaJa, heyaEn) });
    // 헤야 페이지가 있으면 잇는다 / 部屋ページがあればリンク
    meta.push(p.heyaSlug && heyaParams().includes(String(p.heyaSlug)) ? <a href={href(lg, `heya/${p.heyaSlug}`)}>{label}</a> : label);
  }
  if (shusshin) {
    // 출신지 — 나라·도도부현을 그 언어로, 출신지별 페이지로 링크 / 出身地 — 国・都道府県をその言語で、出身地別ページへリンク
    const o = parseShusshin(shusshin);
    const txt = t("{place} 출신", lg, { place: originText(o, lg) });
    meta.push(o.place && hasOriginPage(o.place.slug)
      ? <a href={href(lg, `origin/${o.place.slug}`)}>{txt}</a> : txt);
  }
  if (height && weight) meta.push(`${f(height).toFixed(0)}cm · ${f(weight).toFixed(0)}kg`);
  if (retired) meta.push(t("{basho} 은퇴", lg, { basho: bashoLabel(retired, lg) }));

  return (
    <Page lg={lg} path={`rikishi/${rid}`} langs={LANGS.filter((x) => hasPageIn(x).has(String(rid)))} fallback="rikishi" current="rikishi">
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "rikishi")}>{t("선수 검색", lg)}</a></p>
        <h1>{disp}{sub ? <>{" "}<span className="bz-ja" style={{ fontSize: "1.1rem" }}>{sub}</span></> : null}
          {retired ? <>{" "}<span className="tag-retired">{t("은퇴", lg)}</span></> : null}</h1>
        <p className="sub">{meta.map((m, n) => <span key={n}>{n ? " · " : ""}{m}</span>)}</p>
      </div>
      <main>
        <ProfileCards lg={lg} p={p} hist={hist} hon={hon} />
        <RankChart lg={lg} hist={hist} />
        <h2>{t("대회별 성적", lg)}</h2>
        <div className="table-scroll"><table>
          <thead><tr><th>{t("대회", lg)}</th><th>{t("지위", lg)}</th><th>{t("성적", lg)}</th></tr></thead>
          <tbody>{hrows}</tbody></table></div>
        <h2>{t("상대 전적", lg)}</h2>
        <p>{t("2번 이상 맞붙은 상대입니다. 수록된 대전 기록 범위 안에서만 집계됩니다.", lg)}</p>
        <div className="table-scroll"><table>
          <thead><tr><th>{t("상대", lg)}</th><th>{t("대전", lg)}</th><th>{t("승 — 패", lg)}</th></tr></thead>
          <tbody>{opps.length ? opps.map((o) => (
            <tr key={String(o.opponentId)}>
              <td className="name"><RikishiLink lg={lg} id={o.opponentId}>{pick(lg, o.name, o.nameJa, o.nameEn)}</RikishiLink></td>
              <td className="num">{i(o.bouts)}</td>
              <td className="num"><span className="move-up">{i(o.wins)}</span> — <span className="move-down">{i(o.losses)}</span></td>
            </tr>
          )) : <tr><td colSpan={3} style={{ color: "var(--ink-3)" }}>{t("수록된 대전이 없습니다", lg)}</td></tr>}</tbody>
        </table></div>
      </main>
    </Page>
  );
}

// ── 선수 검색 / 力士検索 ─────────────────────────────────────────────────
/** 검색 자료 — 그 언어로 보이는 이름·지위 / 検索データ — その言語で見える名前・地位 */
export function searchIndex(lg: Lang) {
  return data().people.map((p) => {
    const { id: rid, name, nameJa, nameEn, nameKana, heya, heyaJa, heyaEn, retiredBasho: retired,
      bestKind, bestNum, bestSide, bestDivision: bestDiv } = p;
    return {
      u: rikishiHref(lg, rid) ?? href("en", `rikishi/${rid}`),
      i: String(rid), n: pick(lg, name, nameJa, nameEn), j: shikonaOnly(nameJa),
      e: nameEn ?? "", k: nameKana ?? "",
      h: pick(lg, heya, heyaJa, heyaEn),
      r: rankText(bestKind, bestNum, bestSide, bestDiv, lg),
      x: retired ? 1 : 0,
    };
  });
}

export function searchMeta(lg: Lang): Meta {
  return { title: t("선수 검색", lg), description: t("시코나를 한국어·일본어·영어로 검색", lg) };
}

export function SearchPage({ lg }: { lg: Lang }) {
  const index = searchIndex(lg);
  const json = JSON.stringify(index).replace(/</g, "\\u003c");
  return (
    <Page lg={lg} path="rikishi" current="rikishi" generated={genLine(lg)} scripts={[`${lg}/search.js`]}>
      <div className="page-head">
        <p className="eyebrow">{t("선수 검색", lg)}</p>
        <h1>{t("선수 검색", lg)}</h1>
        <p className="sub">{t("반즈케에 오른 적이 있는 {n}명을 수록했습니다.", lg, { n: comma(index.length) })}</p>
      </div>
      <main>
        <div className="search-box">
          <label htmlFor="q" className="visually-hidden">{t("선수 이름으로 찾기", lg)}</label>
          <input id="q" type="search" placeholder={t("이름을 입력하세요 — 大の里 / Onosato / 오노사토", lg)}
            autoComplete="off" autoCapitalize="off" spellCheck={false} />
          <p className="hint">{t("한국어·일본어·영어·가나 어느 쪽으로 쳐도 찾습니다. 헤야 이름도 됩니다.", lg)}</p>
          <p className="hint"><a href={href(lg, "origin")}>{t("출신지별 리키시", lg)} →</a></p>
        </div>
        <div id="results"></div>
      </main>
      <script id="search-data" type="application/json" dangerouslySetInnerHTML={{ __html: json }} />
    </Page>
  );
}
