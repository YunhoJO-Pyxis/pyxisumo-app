/**
 * 출신지별 리키시 — 목록 (/ko/origin/) 과 출신지 한 곳 (/ko/origin/aomori/).
 * 出身地別の力士 — 一覧（/ko/origin/）と出身地一つ（/ko/origin/aomori/）。
 *
 * '아오모리현 출신 리키시', '몽골 출신 스모 선수' 처럼 사람들이 자주 찾는 물음에 바로 답하는 페이지다.
 * 「青森県出身の力士」「モンゴル出身の力士」のようによく検索される問いにそのまま答えるページ。
 *   지금 반즈케 — 이번 대회 반즈케에 있는 선수 (지위 순) / 今の番付 — 今場所の番付にいる力士（地位順）
 *   세키토리를 지낸 은퇴 선수 — 쥬료 이상에 올랐던 은퇴 선수 (최고 지위 순) / 十両以上に上がった引退力士（最高位順）
 */
import { Api, type RikishiProfileDto } from "../../lib/api";
import { bashoLabel, rankText, shikonaOnly } from "../../lib/format";
import { nameLang, pick, t, type Lang } from "../../lib/i18n";
import { PLACES, REGIONS, name9, originText, parseShusshin, showsCity, type Place } from "../../lib/origin";
import { href } from "../../lib/paths";
import { currentBasho, genLine } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { RikishiLink } from "../parts";

type Active = { p: RikishiProfileDto; rankValue: number; kind: unknown; num: unknown; side: unknown; div: unknown };
type Group = { place: Place; active: Active[]; retired: RikishiProfileDto[] };

let groups: Map<string, Group> | null = null;

const isSekitori = (p: RikishiProfileDto) => p.bestDivision === "Makuuchi" || p.bestDivision === "Juryo";

/** 출신지 → 선수들 (한 번만 계산) / 出身地 → 力士（一度だけ計算） */
function byPlace(): Map<string, Group> {
  if (groups) return groups;
  const people = Api.findProfiles();
  const byId = new Map(people.map((p) => [String(p.id), p]));
  const out = new Map<string, Group>();
  const group = (pl: Place) => out.get(pl.slug) ?? out.set(pl.slug, { place: pl, active: [], retired: [] }).get(pl.slug)!;
  // 지금 반즈케 / 今の番付
  const onBanzuke = new Set<string>();
  for (const r of Api.findBanzuke(String(currentBasho().id))) {
    const p = byId.get(String(r.rikishiId));
    if (!p) continue;
    onBanzuke.add(String(p.id));
    const pl = parseShusshin(p.shusshin).place;
    if (!pl) continue;
    group(pl).active.push({ p, rankValue: i(r.rankValue, 999999), kind: r.rankKind, num: r.rankNum, side: r.side, div: r.division });
  }
  // 세키토리를 지낸 은퇴 선수 / 関取経験のある引退力士
  for (const p of people) {
    if (!p.retiredBasho || onBanzuke.has(String(p.id)) || !isSekitori(p)) continue;
    const pl = parseShusshin(p.shusshin).place;
    if (pl) group(pl).retired.push(p);
  }
  for (const g of out.values()) {
    g.active.sort((a, b) => a.rankValue - b.rankValue);
    g.retired.sort((a, b) => i(a.bestRankValue, 999999) - i(b.bestRankValue, 999999)
      || String(b.retiredBasho).localeCompare(String(a.retiredBasho)));
  }
  groups = out;
  return out;
}

/** 페이지가 있는 출신지인가 (선수 페이지에서 링크할 때) / ページがある出身地か */
export function hasOriginPage(slug: string): boolean {
  return byPlace().has(slug);
}

export function params(): string[] {
  return [...byPlace().keys()];
}

const placeName = (pl: Place, lg: Lang) => name9(pl.names, lg);

// ── 목록 / 一覧 ─────────────────────────────────────────────────────────
export function listMeta(lg: Lang): Meta {
  return { title: t("출신지별 리키시", lg), description: t("도도부현과 나라별로 본 스모 선수 — 지금 반즈케와 세키토리를 지낸 선수", lg) };
}

export function OriginListPage({ lg }: { lg: Lang }) {
  const all = byPlace();
  let nActive = 0, nRetired = 0;
  for (const g of all.values()) { nActive += g.active.length; nRetired += g.retired.length; }
  return (
    <Page lg={lg} path="origin" current="rikishi" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "rikishi")}>{t("선수 검색", lg)}</a></p>
        <h1>{t("출신지별 리키시", lg)}</h1>
        <p className="sub">{t("지금 반즈케의 {a}명과 세키토리를 지낸 은퇴 선수 {b}명을 출신지별로 모았습니다.", lg, { a: nActive, b: nRetired })}</p>
      </div>
      <main>
        <nav className="g-toc" aria-label={t("지방", lg)}>
          {REGIONS.filter((r) => [...all.values()].some((g) => g.place.region === r.id))
            .map((r) => <a className="chip" href={`#region-${r.id}`} key={r.id}>{name9(r.names, lg)}</a>)}
        </nav>
        {REGIONS.map((r) => {
          const gs = [...all.values()].filter((g) => g.place.region === r.id);
          // 도도부현은 북쪽부터(행정 순서), 나라는 선수가 많은 순 / 都道府県は北から（行政順）、国は力士の多い順
          if (r.id === "abroad") gs.sort((a, b) => (b.active.length + b.retired.length) - (a.active.length + a.retired.length));
          else gs.sort((a, b) => PLACES.indexOf(a.place) - PLACES.indexOf(b.place));
          if (!gs.length) return null;
          return (
            <section className="g-sec" id={`region-${r.id}`} key={r.id}>
              <h2>{name9(r.names, lg)}</h2>
              <div className="cards origin-cards">
                {gs.map((g) => {
                  const sub = lg === "ja" ? "" : g.place.names[1];   // 일본어 이름을 작게 / 日本語名を小さく
                  return (
                    <a className="card" href={href(lg, `origin/${g.place.slug}`)} key={g.place.slug}>
                      <div className="t">{placeName(g.place, lg)}</div>
                      {sub && sub !== placeName(g.place, lg) ? <div className="ja">{sub}</div> : null}
                      <div className="m">{t("지금 반즈케 {a}명 · 세키토리를 지낸 은퇴 선수 {b}명", lg, { a: g.active.length, b: g.retired.length })}</div>
                    </a>
                  );
                })}
              </div>
            </section>
          );
        })}
      </main>
    </Page>
  );
}

// ── 출신지 한 곳 / 出身地一つ ─────────────────────────────────────────────
function group(slug: string): Group {
  const g = byPlace().get(slug);
  if (!g) throw new Error(`출신지가 없습니다 / 出身地がありません: ${slug}`);
  return g;
}

export function meta(lg: Lang, slug: string): Meta {
  const g = group(slug);
  const place = placeName(g.place, lg);
  return {
    title: t("{place} 출신 리키시", lg, { place }),
    description: t("{place} 출신 스모 선수 — 지금 반즈케 {a}명과 세키토리를 지낸 은퇴 선수 {b}명의 지위·소속 헤야", lg,
      { place, a: g.active.length, b: g.retired.length }),
  };
}

export default function OriginPage({ lg, slug }: { lg: Lang; slug: string }) {
  const g = group(slug);
  const place = placeName(g.place, lg);
  const heya = (p: RikishiProfileDto) => pick(lg, p.heya, p.heyaJa, p.heyaEn);
  // 한자 표기 언어는 시코나만 (본명을 뗀다) / 漢字表記の言語は四股名だけ（本名を外す）
  const name = (p: RikishiProfileDto) => nameLang(lg) === "ja" ? shikonaOnly(pick(lg, p.name, p.nameJa, p.nameEn)) : pick(lg, p.name, p.nameJa, p.nameEn);
  const city = showsCity(lg);   // 도시 칸은 로마자 언어에서만 / 市町村の列はローマ字の言語だけ
  const town = (p: RikishiProfileDto) => {
    const o = parseShusshin(p.shusshin);
    const txt = originText(o, lg);
    return txt !== place ? txt : "";
  };
  return (
    <Page lg={lg} path={`origin/${slug}`} current="rikishi" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "origin")}>{t("출신지별 리키시", lg)}</a></p>
        <h1>{t("{place} 출신 리키시", lg, { place })}</h1>
        <p className="sub">{t("지금 반즈케 {a}명 · 세키토리를 지낸 은퇴 선수 {b}명", lg, { a: g.active.length, b: g.retired.length })}</p>
      </div>
      <main>
        <h2>{t("지금 반즈케", lg)} <span className="tb-count">{bashoLabel(currentBasho().id, lg)}</span></h2>
        {g.active.length ? (
          <div className="table-scroll"><table>
            <thead><tr><th>{t("지위", lg)}</th><th>{t("선수", lg)}</th><th>{t("헤야", lg)}</th>{city ? <th>{t("출신", lg)}</th> : null}</tr></thead>
            <tbody>{g.active.map(({ p, kind, num, side, div }) => (
              <tr key={String(p.id)}>
                <td className="name">{rankText(kind, num, side, div, lg)}</td>
                <td className="name"><RikishiLink lg={lg} id={p.id}>{name(p)}</RikishiLink></td>
                <td>{heya(p)}</td>
                {city ? <td>{town(p) || "—"}</td> : null}
              </tr>
            ))}</tbody>
          </table></div>
        ) : <p className="bz-note">{t("이번 반즈케에는 이 출신지 선수가 없습니다.", lg)}</p>}

        <h2>{t("세키토리를 지낸 은퇴 선수", lg)} <span className="tb-count">{t("{n}명", lg, { n: g.retired.length })}</span></h2>
        {g.retired.length ? (
          <div className="table-scroll"><table>
            <thead><tr><th>{t("최고 지위", lg)}</th><th>{t("선수", lg)}</th><th>{t("활동", lg)}</th></tr></thead>
            <tbody>{g.retired.map((p) => (
              <tr key={String(p.id)}>
                <td className="name">{rankText(p.bestKind, p.bestNum, p.bestSide, p.bestDivision, lg)}</td>
                <td className="name"><RikishiLink lg={lg} id={p.id}>{name(p)}</RikishiLink></td>
                <td className="num">{bashoLabel(p.debutBasho, lg)} – {bashoLabel(p.retiredBasho, lg)}</td>
              </tr>
            ))}</tbody>
          </table></div>
        ) : <p className="bz-note">{t("수록된 자료 안에서는 세키토리를 지낸 은퇴 선수가 없습니다.", lg)}</p>}

        <p className="hb-more"><a href={href(lg, "origin")}>{t("다른 출신지 보기", lg)}</a></p>
      </main>
    </Page>
  );
}
