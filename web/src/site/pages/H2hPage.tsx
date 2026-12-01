/**
 * 역대 상대전적 — 지금 반즈케의 두 선수를 골라 역대 대전을 본다. 파이썬판 build_h2h · collect_h2h.
 * 対戦成績 — 今の番付の二人を選んで過去の取組を見る。Python 版 build_h2h · collect_h2h。
 *
 * 선수별 대전 파일(h2h/번호.json)은 scripts/prebuild.ts 가 public/ 에 쓴다 (세 언어 공용).
 * 力士別の取組ファイル（h2h/番号.json）は scripts/prebuild.ts が public/ に書く（三言語共用）。
 */
import { Api } from "../../lib/api";
import { bashoLabel, rankShort, rankText, shikonaOnly, withJa } from "../../lib/format";
import { nameLang, pick, t, type Lang } from "../../lib/i18n";
import { asset, href } from "../../lib/paths";
import { currentBasho, genLine, hasPageIn, rikishiHref } from "../../lib/site";
import { comma, i, tf } from "../../lib/util";
import { Page, type Meta } from "../Chrome";

/** 한 판: [대회, 일차, 결과(1/0/null), 부전(1/0), 결정수 코드, 내 지위값, 상대 지위값] */
export type H2hBout = [string, number, 1 | 0 | null, 1 | 0, string, number | null, number | null];

type H2h = {
  per: Map<string, Map<string, H2hBout[]>>;
  ranks: Map<number, [unknown, unknown, unknown]>;
  kims: Map<string, [unknown, unknown, unknown]>;
  bashos: Set<string>;
};
let memo: H2h | null = null;

/** 지금 반즈케 선수끼리의 대전을 선수별로 — 내 파일에서는 내가 이긴 판이 '승' */
export function collectH2h(): H2h {
  if (memo) return memo;
  const per = new Map<string, Map<string, H2hBout[]>>();
  const ranks = new Map<number, [unknown, unknown, unknown]>();
  const kims = new Map<string, [unknown, unknown, unknown]>();
  const bashos = new Set<string>();
  const add = (me: string, opp: string, b: H2hBout) => {
    const m = per.get(me) ?? per.set(me, new Map()).get(me)!;
    (m.get(opp) ?? m.set(opp, []).get(opp)!).push(b);
  };
  for (const r of Api.findH2hAmongCurrent(String(currentBasho().id))) {
    const e = String(r.eastId), w = String(r.westId);
    const win = r.winnerId !== null ? String(r.winnerId) : "";
    const f: 1 | 0 = tf(r.isFusen) ? 1 : 0;
    const kim = String(r.kimarite ?? "");
    const eRv = r.eastRankValue !== null ? i(r.eastRankValue) : null;
    const wRv = r.westRankValue !== null ? i(r.westRankValue) : null;
    // 서열 숫자 → 지위 (화면에서 '마에가시라 3' 처럼 보이려고) / 序列の数値 → 地位
    if (eRv !== null) ranks.set(eRv, [r.eastKind, r.eastNum, r.eastDivision]);
    if (wRv !== null) ranks.set(wRv, [r.westKind, r.westNum, r.westDivision]);
    if (kim) kims.set(kim, [r.kimariteKo, r.kimariteJa, r.kimariteEn]);
    bashos.add(String(r.bashoId));
    const res = (me: string): 1 | 0 | null => (!win ? null : win === me ? 1 : 0);
    add(e, w, [String(r.bashoId), i(r.day), res(e), f, kim, eRv, wRv]);
    add(w, e, [String(r.bashoId), i(r.day), res(w), f, kim, wRv, eRv]);
  }
  memo = { per, ranks, kims, bashos };
  return memo;
}

/** 지금 반즈케의 모든 선수 (파일이 없으면 고장으로 보이도록 빈 파일도 만든다) / 今の番付の全力士 */
export function h2hMembers(): string[] {
  return Api.findBanzuke(String(currentBasho().id)).map((r) => String(r.rikishiId));
}

export function meta(lg: Lang): Meta {
  return { title: t("역대 상대전적 검색", lg), description: t("지금 반즈케 선수 두 명의 역대 대전 기록", lg) };
}

export default function H2hPage({ lg }: { lg: Lang }) {
  const bid = String(currentBasho().id);
  const h2h = collectH2h();
  const people = Api.findBanzuke(bid).map((r) => {
    const { division: div, rankKind: kind, rankNum: num, side, rikishiId: rid, name, nameJa, nameEn, nameKana,
      heya, heyaJa, heyaEn } = r;
    const ja = shikonaOnly(String(nameJa ?? ""));
    const en = String(nameEn ?? "");
    const nl = nameLang(lg);   // 중국어는 한자, 나머지 더한 언어는 로마자 / 中国語は漢字、他はローマ字
    const main = nl === "ja" ? shikonaOnly(pick("ja", name, nameJa, nameEn)) : nl === "en" ? pick("en", name, nameJa, nameEn) : String(name ?? "");
    const disp = nl === "ko" ? withJa(main, ja) : main;
    const sub = [ja, en].filter((x) => x && x !== main && !disp.includes(x)).join(" · ");
    const hy = nl !== "ko" ? pick(lg, heya, heyaJa, heyaEn) : String(heya ?? "");
    // 그 언어에 페이지가 없는 선수는 영어 페이지 주소를 함께 준다 / その言語にページがない力士は英語ページのアドレスを添える
    const own = hasPageIn(lg).has(String(rid));
    const u = own ? undefined : rikishiHref(lg, rid) ?? undefined;
    return { i: String(rid), n: main, d: disp, s: sub, r: rankText(kind, num, side, div, lg), h: hy, j: ja, e: en, k: String(nameKana ?? ""), u };
  });
  const rng = Api.findRange();
  const first = rng ? rng.firstBasho : "";
  const rank: Record<string, string> = {};
  for (const [rv, [k, n, d]] of h2h.ranks) rank[String(rv)] = rankShort(k, n, d, lg);
  const basho: Record<string, string> = {};
  for (const b of [...h2h.bashos].sort()) basho[b] = bashoLabel(b, lg);
  const kim: Record<string, string> = {};
  for (const [c, names] of h2h.kims) kim[c] = pick(lg, ...names);
  const data = {
    cur: bid,
    src: asset("h2h/"),
    rk: href(lg, "rikishi"),
    people, rank, basho, kim,
  };
  const blob = JSON.stringify(data).replace(/</g, "\\u003c");
  const since = first ? bashoLabel(first, lg) : "";
  const ph = {
    a: t("선수 1 — 이름을 치거나 목록에서 고르세요", lg),
    b: t("선수 2 — 이름을 치거나 목록에서 고르세요", lg),
  };
  const picker = (slot: "a" | "b", label: string) => (
    <div className="h2h-pick search-box">
      <label htmlFor={`h2h-${slot}`} className="visually-hidden">{label}</label>
      <input id={`h2h-${slot}`} type="search" role="combobox" aria-autocomplete="list" aria-expanded="false"
        aria-controls={`h2h-${slot}-list`} placeholder={ph[slot]} autoComplete="off" autoCapitalize="off" spellCheck={false} />
      <ul id={`h2h-${slot}-list`} className="h2h-list" role="listbox" aria-label={label} hidden></ul>
    </div>
  );
  const subLine = since
    ? t("지금 반즈케에 오른 {n}명 중 두 명을 골라 역대 대전을 봅니다. 기록은 {since}부터입니다.", lg, { n: comma(people.length), since })
    : t("지금 반즈케에 오른 {n}명 중 두 명을 골라 역대 대전을 봅니다.", lg, { n: comma(people.length) });
  return (
    <Page lg={lg} path="h2h" current="h2h" generated={genLine(lg)} scripts={[`${lg}/h2h.js`]}>
      <div className="page-head">
        <p className="eyebrow">{t("역대 상대전적 검색", lg)}</p>
        <h1>{t("두 리키시의 맞대결", lg)}</h1>
        <p className="sub">{subLine}</p>
      </div>
      <main>
        <form className="h2h-form" id="h2h-form" autoComplete="off" noValidate>
          {picker("a", t("선수 1", lg))}
          <span className="h2h-vs" aria-hidden="true">vs</span>
          {picker("b", t("선수 2", lg))}
          <button type="submit" className="h2h-go">{t("검색", lg)}</button>
        </form>
        <p className="h2h-hint">{t("한국어·일본어·영어·가나 어느 쪽으로 쳐도 찾습니다. 헤야 이름도 됩니다.", lg)}</p>
        <div id="h2h-out" className="h2h-out" aria-live="polite"></div>
        <noscript><p className="search-empty">{t("이 기능은 자바스크립트가 켜져 있어야 동작합니다.", lg)}</p></noscript>
      </main>
      <script id="h2h-data" type="application/json" dangerouslySetInnerHTML={{ __html: blob }} />
    </Page>
  );
}
