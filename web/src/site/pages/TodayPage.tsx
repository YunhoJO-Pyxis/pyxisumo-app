/**
 * 오늘의 대전 — 오늘 결과와 내일 대진표, 그리고 날짜별 페이지. 파이썬판 build_today.
 * 今日の取組 — 今日の結果と明日の取組、そして日付別ページ。Python 版 build_today。
 *
 * '오늘' 은 시계가 아니라 자료로 정한다 — 결과가 들어온 가장 늦은 날 = 결과, 그다음 날 = 대진표.
 * 「今日」は時計ではなくデータで決める — 結果が入った最も遅い日 = 結果、その次の日 = 取組表。
 */
import type { ReactNode } from "react";
import { dayBouts, tagBouts, type DayBout, type Person } from "../../lib/bouts";
import { Api } from "../../lib/api";
import { bashoLabel, bashoTitle, dayDate, dayLabel, divName, venueText } from "../../lib/format";
import { BADGE_TEXT, pick, t, type Lang } from "../../lib/i18n";
import { asset, href } from "../../lib/paths";
import { currentBasho, genLine } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { RaceSection, RikishiLink } from "../parts";

export const SUMO_API = "https://sumo-api.com";
const TB_DIV_ORDER = ["Makuuchi", "Juryo"];

/** 이 대회의 날짜별 대전 (언어마다 한 번) / この場所の日別取組（言語ごとに一度） */
type Model = {
  bid: string; start: unknown; venue: unknown; status: string; ongoing: boolean;
  members: Set<string>; loaded: number[]; byDay: Map<number, DayBout[]>; played: number[];
  today: number; days: [number, DayBout[]][];
};
const models = new Map<Lang, Model>();

function model(lg: Lang): Model {
  const hit = models.get(lg);
  if (hit) return hit;
  const { id: bid, venue, startDate: start, status } = currentBasho();
  const b = String(bid);
  // 이번 반즈케의 선수 (선수 페이지 링크용) / 今回の番付の力士（力士ページのリンク用）
  const members = new Set(Api.findBanzuke(b).map((r) => String(r.rikishiId)));
  const ongoing = String(status) === "ongoing";
  // 대진표가 들어와 있는 날 / 取組表が入っている日
  const loaded = Api.findDays(b).filter((r) => r && r.day !== null).map((r) => i(r.day)).sort((x, y) => x - y);
  const byDay = new Map<number, DayBout[]>();
  for (const d of loaded) byDay.set(d, dayBouts(b, d, lg));
  tagBouts(b, byDay, Api.findBanzukeSekitori(b));
  const played = loaded.filter((d) => byDay.get(d)!.some((x) => x.won)).sort((x, y) => y - x);
  const today = played.length ? played[0] : loaded.length ? Math.min(...loaded) : 0;
  const days: [number, DayBout[]][] = today ? [[today, byDay.get(today) ?? []]] : [];
  if (today && played.length && today < 15 && (ongoing || byDay.has(today + 1))) {
    days.push([today + 1, byDay.get(today + 1) ?? []]);
  }
  const m: Model = { bid: b, start, venue, status: String(status), ongoing, members, loaded, byDay, played, today, days };
  models.set(lg, m);
  return m;
}

/** 날짜별 페이지를 만들 날들 / 日付別ページを作る日 */
export function params(): string[] {
  // 대진표가 하나도 없을 때(개막 전)도 한 장은 만든다 — 빈 목록이면 Next.js 의 정적 내보내기가 멈춘다
  // 取組表が一つもないとき（初日前）も一枚は作る — 空の一覧だと Next.js の静的書き出しが止まる
  const days = model("ko").loaded.map(String);
  return days.length ? days : ["1"];
}

function TodayBout({ lg, b, members }: { lg: Lang; b: DayBout; members: Set<string> }) {
  const side = (p: Person, key: "e" | "w") => {
    const res = b.won === key ? <span className="bt-win">{t("승", lg)}</span>
      : b.won ? <span className="bt-lose">{t("패", lg)}</span> : null;
    return (
      <div className={"tb-side " + key + (b.won === key ? " is-win" : "")}>
        <div className="tb-top"><span className="tb-rank">{p.rank}</span>{res}</div>
        <div className="tb-who"><span className="tb-name"><RikishiLink lg={lg} id={p.id}>{p.name}</RikishiLink></span>
          {p.ja ? <>{" "}<span className="tb-ja">({p.ja})</span></> : null}</div>
      </div>
    );
  };
  const mid = b.won ? <span className="tb-kim">{b.fusen ? t("부전", lg) : b.kim || ""}</span>
    : <span className="bt-pending">{t("예정", lg)}</span>;
  let rec: ReactNode = b.bouts <= 0 ? t("첫 대전", lg) : t("역대 {a}–{b}", lg, { a: b.ew, b: b.ww });
  if (members.has(b.e.id) && members.has(b.w.id)) rec = <a href={href(lg, "h2h", `#${b.e.id}-${b.w.id}`)}>{rec}</a>;
  const badges = (b.badges ?? []).map((code) => <span key={code} className={`tb-badge b-${code}`}>{t(BADGE_TEXT[code], lg)}</span>);
  // 아직 안 끝난 대전에는 API 번호를 달아 둔다 ('최신 결과 받기' 가 찾는다)
  // まだ終わっていない取組には API 番号を付ける（「最新の結果を取得」が探す）
  const live = !b.won && b.ea && b.wa
    ? { "data-div": b.div, "data-ea": b.ea, "data-wa": b.wa, "data-ew": String(b.ew), "data-ww": String(b.ww) } : {};
  return (
    <div className={"tb-row" + (b.feat ? " is-feat" : "")} {...live}>
      {side(b.e, "e")}
      <div className="tb-mid">{mid}<span className="tb-rec">{rec}</span>{badges.length ? <span className="tb-badges">{badges}</span> : null}</div>
      {side(b.w, "w")}
    </div>
  );
}

/** 하루치 — 제목과 단별 대전 목록 / 一日分 — 見出しと段別の取組一覧 */
function TodaySection({ lg, m, day, bouts, isToday }: { lg: Lang; m: Model; day: number; bouts: DayBout[]; isToday: boolean }) {
  const label = dayLabel(m.start, day, lg);
  if (!bouts.length) {
    if (isToday) return <><h2>{label}</h2><p className="search-empty">{t("아직 대진표가 들어오지 않았습니다.", lg)}</p></>;
    return <><h2>{t("{d} 대진표", lg, { d: label })}</h2><p className="search-empty">{t("내일 대진표는 아직 발표되지 않았습니다. 보통 전날 오후에 나옵니다.", lg)}</p></>;
  }
  const done = bouts.filter((x) => x.won).length;
  let head: string, note: string;
  if (done) {
    head = t("{d} 결과", lg, { d: label });
    note = done === bouts.length ? t("{n}경기 모두 끝났습니다", lg, { n: bouts.length })
      : t("{n}경기 중 {done}경기 끝남", lg, { n: bouts.length, done });
  } else {
    head = t("{d} 대진표", lg, { d: label });
    note = t("{n}경기", lg, { n: bouts.length });
  }
  const divTitle: Record<string, string> = { Makuuchi: `${divName("Makuuchi", lg)} · 幕内`, Juryo: `${divName("Juryo", lg)} · 十両` };
  const feat = bouts.filter((x) => x.feat).sort((a, b2) =>
    ((TB_DIV_ORDER.includes(a.div) ? TB_DIV_ORDER.indexOf(a.div) : 9) - (TB_DIV_ORDER.includes(b2.div) ? TB_DIV_ORDER.indexOf(b2.div) : 9)) || (b2.no - a.no));
  return (
    <div className="tb-day" data-day={day}>
      <h2>{head} <span className="tb-count">{note}</span></h2>
      {feat.length ? (
        <div className="tb-list tb-feat"><div className="div-break feat">{t("주목할 대전", lg)}</div>
          {feat.slice(0, 8).map((x) => <TodayBout key={`f${x.div}${x.no}`} lg={lg} b={x} members={m.members} />)}</div>
      ) : null}
      {TB_DIV_ORDER.map((dv) => {
        const rows = bouts.filter((x) => x.div === dv);
        if (!rows.length) return null;
        return (
          <div className="tb-list" key={dv}><div className="div-break">{divTitle[dv]}</div>
            {rows.map((x) => <TodayBout key={`${x.div}${x.no}`} lg={lg} b={x} members={m.members} />)}</div>
        );
      })}
    </div>
  );
}

/** 날짜 단추 줄 — '오늘·내일 | 1일째 … 15일째' / 日付ボタン列 */
function DayNav({ lg, m, active }: { lg: Lang; m: Model; active: number | null }) {
  const here = new Set(m.loaded);
  const played = new Set(m.played);
  const chips: ReactNode[] = [
    <a key="now" className={"tb-day tb-day-now" + (active === null ? " is-on" : "")} href={href(lg, "today")}
      aria-current={active === null ? "page" : undefined}>{t("오늘·내일", lg)}</a>,
  ];
  for (let d = 1; d <= 15; d++) {
    const label = t("{d}일째", lg, { d });
    const tip = dayDate(m.start, d, lg);
    if (!here.has(d)) {
      chips.push(<span key={d} className="tb-day is-off" title={tip}>{label}</span>);
      continue;
    }
    const cls = "tb-day" + (d === active ? " is-on" : "") + (played.has(d) ? "" : " is-card");
    chips.push(<a key={d} className={cls} href={href(lg, `days/${d}`)} title={tip} aria-current={d === active ? "page" : undefined}>{label}</a>);
  }
  return <nav className="tb-days" aria-label={t("날짜 고르기", lg)}>{chips}</nav>;
}

/** '최신 결과 받기' 단추 — 아직 안 끝난 대전이 있을 때만 / 「最新の結果を取得」— 未了の取組があるときだけ */
function RefreshBar({ lg, bid, sections }: { lg: Lang; bid: string; sections: [number, DayBout[]][] }) {
  const pending = sections.some(([, bs]) => bs.some((x) => !x.won && x.ea && x.wa));
  if (!pending) return null;
  const names: Record<string, string> = {};
  for (const r of Api.findNames()) if (r && r.code) names[String(r.code)] = pick(lg, r.nameKo, r.nameJa, r.nameEn);
  const blob = JSON.stringify(names).replace(/</g, "\\u003c");
  return (
    <>
      <div className="tb-refresh" data-basho={bid} data-api={SUMO_API}>
        <button type="button" className="tb-refresh-btn">{t("최신 결과 받기", lg)}</button>
        <span className="tb-refresh-msg" role="status" aria-live="polite"></span>
        <p className="tb-refresh-note">{t("누르면 Sumo-API 에서 경기 결과를 바로 받아 이 화면에 채웁니다. 공식 발표보다 늦을 수 있습니다.", lg)}</p>
      </div>
      <script id="kim-data" type="application/json" dangerouslySetInnerHTML={{ __html: blob }} />
      <script src={asset(`assets/${lg}/results.js`)}></script>
    </>
  );
}

function hasPending(sections: [number, DayBout[]][]): boolean {
  return sections.some(([, bs]) => bs.some((x) => !x.won && x.ea && x.wa));
}

const hint = (lg: Lang) => <p className="tb-hint">{t("가운데의 '역대 3–1' 은 왼쪽(동) 선수 기준입니다. 누르면 두 선수의 역대 상대전적이 전부 나옵니다.", lg)}</p>;

// ── 오늘·내일 / 今日・明日 ────────────────────────────────────────────────
export function meta(lg: Lang): Meta {
  const m = model(lg);
  const { id: bid, name, nameJa } = currentBasho();
  return {
    title: `${t("오늘의 대전", lg)} — ${bashoTitle(name, nameJa, bid, lg)}`,
    description: t("오늘 결과와 내일 대진표, 역대 상대전적", lg),
    connect: m.today && hasPending(m.days) ? [SUMO_API] : [],
  };
}

export default function TodayPage({ lg }: { lg: Lang }) {
  const m = model(lg);
  let main: ReactNode;
  let sub = "";
  if (!m.today) {
    main = <p className="search-empty">{t("아직 대진표가 발표되지 않았습니다. 첫날 대진표는 보통 이틀 전에 나옵니다.", lg)}</p>;
  } else {
    main = m.days.map(([d, bs], k) => <TodaySection key={d} lg={lg} m={m} day={d} bouts={bs} isToday={k === 0} />);
    sub = m.ongoing || m.days.length > 1
      ? t("오늘 결과와 내일 대진표입니다. 대회 중에는 10분마다 갱신됩니다 — 새로고침(F5)하면 새 결과가 보입니다.", lg)
      : t("대회가 끝났습니다. 마지막 날의 결과입니다.", lg);
  }
  return (
    <Page lg={lg} path="today" current="today" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow">{bashoLabel(m.bid, lg)} · {venueText(m.venue, lg)}</p>
        <h1>{t("오늘의 대전", lg)}</h1>
        <p className="sub">{sub}</p>
      </div>
      <main>
        <DayNav lg={lg} m={m} active={null} />
        <RaceSection lg={lg} bid={m.bid} rows={Api.findBanzukeSekitori(m.bid)} doneDay={m.today} finished={m.status === "finished"} maxGroups={2} />
        {hint(lg)}
        {m.today ? <RefreshBar lg={lg} bid={m.bid} sections={m.days} /> : null}
        {main}
      </main>
    </Page>
  );
}

// ── 날짜별 (days/N) / 日付別 ──────────────────────────────────────────────
export function dayMeta(lg: Lang, day: string): Meta {
  const m = model(lg);
  const d = i(day);
  const bs = m.byDay.get(d) ?? [];
  const finished = bs.length > 0 && bs.every((x) => x.won);
  const label = dayLabel(m.start, d, lg);
  return {
    title: `${label} · ${t("오늘의 대전", lg)}`,
    description: t("{d} 대전 결과와 역대 상대전적", lg, { d: label }),
    connect: !finished && hasPending([[d, bs]]) ? [SUMO_API] : [],
  };
}

export function DayPage({ lg, day }: { lg: Lang; day: string }) {
  const m = model(lg);
  const d = i(day);
  const bs = m.byDay.get(d) ?? [];
  const finished = bs.length > 0 && bs.every((x) => x.won);
  return (
    <Page lg={lg} path={`days/${d}`} current="today" generated={finished ? "" : genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "today")}>{t("오늘의 대전", lg)}</a> · {bashoLabel(m.bid, lg)}</p>
        <h1>{dayLabel(m.start, d, lg)}</h1>
      </div>
      <main>
        <DayNav lg={lg} m={m} active={d} />
        {hint(lg)}
        {finished ? null : <RefreshBar lg={lg} bid={m.bid} sections={[[d, bs]]} />}
        <TodaySection lg={lg} m={m} day={d} bouts={bs} isToday={true} />
      </main>
    </Page>
  );
}
