/**
 * 헤야 한 곳 (/{lang}/heya/{slug}/) — 지금 반즈케의 소속 선수, 역대 세키토리(은퇴), 공식 링크.
 * 部屋ひとつ — 今の番付の所属力士、歴代関取（引退）、公式リンク。
 * 「宮城野部屋 力士」のような検索の受け皿。선수의 헤야는 마지막 소속 기준이다.
 */
import type { ReactNode } from "react";
import { Api, type RikishiHistoryDto, type RikishiProfileDto } from "../../lib/api";
import { bashoLabel, namePair, nameSub, rankShort, recTxt } from "../../lib/format";
import { ichimonFor, ichimonLabel } from "../../lib/ichimon";
import { pick, t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { bashoList, genLine } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { RikishiLink } from "../parts";
import { yushoCounts } from "./RecordsPage";

type L9 = Record<Lang, string>;
const tx = (o: L9, lg: Lang, v: Record<string, string | number> = {}) =>
  (o[lg] ?? o.en).replace(/\{(\w+)\}/g, (m, k) => (k in v ? String(v[k]) : m));

const W = {
  title: { ko: "{name} 베야 — 소속 선수와 역대 세키토리", ja: "{name}部屋 — 所属力士と歴代関取", en: "{name} stable — rikishi and past sekitori", fr: "Écurie {name} — lutteurs et anciens sekitori", es: "Establo {name}: luchadores y antiguos sekitori", de: "{name}-beya — Ringer und frühere Sekitori", zh: "{name}部屋——所属力士与历代关取", mn: "{name} бэяа — бөхчүүд ба өмнөх секитори", uk: "Школа {name} — борці та колишні секіторі" },
  desc: { ko: "{name} 베야(部屋)의 지금 반즈케 소속 선수 {n}명의 지위·성적과, 은퇴한 역대 세키토리 {m}명의 최고 지위.", ja: "{name}部屋の今の番付の所属力士{n}人の地位・成績と、引退した歴代関取{m}人の最高位。", en: "Current rank and record of the {n} {name} stable rikishi on the banzuke, and the highest rank of {m} retired sekitori.", fr: "Rang et bilan des {n} lutteurs de l'écurie {name} au banzuke, et rang le plus élevé de {m} anciens sekitori.", es: "Rango y récord de los {n} luchadores del establo {name} en el banzuke, y el rango más alto de {m} sekitori retirados.", de: "Rang und Bilanz der {n} Ringer der {name}-beya im Banzuke und Höchstrang von {m} früheren Sekitori.", zh: "{name}部屋现番付所属力士{n}人的地位・成绩，以及已引退的{m}名历代关取的最高地位。", mn: "{name} бэяагийн банзукэд буй {n} бөхийн зэрэг, амжилт ба зодог тайлсан {m} секиторийн хамгийн өндөр зэрэг.", uk: "Ранг і результат {n} борців школи {name} у банзуке та найвищий ранг {m} колишніх секіторі." },
  now: { ko: "지금 반즈케 ({basho})", ja: "今の番付（{basho}）", en: "On the banzuke ({basho})", fr: "Au banzuke ({basho})", es: "En el banzuke ({basho})", de: "Im Banzuke ({basho})", zh: "现番付（{basho}）", mn: "Одоогийн банзукэ ({basho})", uk: "У банзуке ({basho})" },
  past: { ko: "역대 세키토리 (은퇴)", ja: "歴代関取（引退）", en: "Past sekitori (retired)", fr: "Anciens sekitori (retraités)", es: "Antiguos sekitori (retirados)", de: "Frühere Sekitori (zurückgetreten)", zh: "历代关取（已引退）", mn: "Өмнөх секитори (зодог тайлсан)", uk: "Колишні секіторі (на пенсії)" },
  colRank: { ko: "지위", ja: "地位", en: "Rank", fr: "Rang", es: "Rango", de: "Rang", zh: "地位", mn: "Зэрэг", uk: "Ранг" },
  colWho: { ko: "선수", ja: "力士", en: "Rikishi", fr: "Lutteur", es: "Luchador", de: "Ringer", zh: "力士", mn: "Бөх", uk: "Борець" },
  colRec: { ko: "성적", ja: "成績", en: "Record", fr: "Bilan", es: "Récord", de: "Bilanz", zh: "成绩", mn: "Амжилт", uk: "Результат" },
  colBest: { ko: "최고 지위", ja: "最高位", en: "Highest rank", fr: "Meilleur rang", es: "Rango más alto", de: "Höchster Rang", zh: "最高地位", mn: "Хамгийн өндөр зэрэг", uk: "Найвищий ранг" },
  colYears: { ko: "활동", ja: "在位", en: "Career", fr: "Carrière", es: "Carrera", de: "Karriere", zh: "生涯", mn: "Карьер", uk: "Кар'єра" },
  none: { ko: "없음", ja: "なし", en: "None", fr: "Aucun", es: "Ninguno", de: "Keine", zh: "无", mn: "Байхгүй", uk: "Немає" },
  note: { ko: "선수의 헤야는 마지막으로 소속된 곳 기준입니다. 역대 세키토리는 2000년 이후 반즈케에 오른 선수 중 쥬료 이상을 지낸 사람입니다.", ja: "力士の部屋は最後に所属した部屋です。歴代関取は2000年以降に番付に載った力士のうち、十両以上を経験した人です。", en: "A rikishi is listed under his last stable. Past sekitori are those on the banzuke since 2000 who reached juryo or higher.", fr: "Un lutteur est classé dans sa dernière écurie. Les anciens sekitori sont ceux inscrits au banzuke depuis 2000 ayant atteint juryo ou plus.", es: "Cada luchador figura en su último establo. Los antiguos sekitori son los que aparecen en el banzuke desde 2000 y llegaron a juryo o más.", de: "Ringer stehen unter ihrer letzten Beya. Frühere Sekitori sind alle seit 2000 im Banzuke, die Juryo oder höher erreichten.", zh: "力士按最后所属的部屋列出。历代关取为2000年以后登上番付、达到十两以上的力士。", mn: "Бөхийг хамгийн сүүлд харьяалагдсан бэяагаар нь харуулна. Өмнөх секитори нь 2000 оноос хойш банзукэд орсон, жүрёо ба түүнээс дээш хүрсэн бөхчүүд.", uk: "Борця вказано за його останньою школою. Колишні секіторі — ті, хто з 2000 року був у банзуке й досяг дзюрьо або вище." },
  colYusho: { ko: "우승", ja: "優勝", en: "Titles", fr: "Titres", es: "Títulos", de: "Titel", zh: "优胜", mn: "Түрүү", uk: "Перемоги" },
  times: { ko: "{n}회", ja: "{n}回", en: "{n}", fr: "{n}", es: "{n}", de: "{n}", zh: "{n}次", mn: "{n}", uk: "{n}" },
  sum: { ko: "소속 선수의 마쿠우치 우승 합계 {n}회", ja: "所属力士の幕内優勝 合計{n}回", en: "{n} makuuchi titles in total by its rikishi", fr: "{n} titres en makuuchi au total pour ses lutteurs", es: "{n} títulos de makuuchi en total de sus luchadores", de: "Insgesamt {n} Makuuchi-Titel seiner Ringer", zh: "所属力士幕内优胜合计{n}次", mn: "Бөхчүүдийн макүүчийн нийт {n} түрүү", uk: "Загалом {n} перемог у макуучі її борців" },
  back: { ko: "헤야 목록", ja: "部屋一覧", en: "All stables", fr: "Toutes les écuries", es: "Todos los establos", de: "Alle Beya", zh: "部屋一览", mn: "Бүх бэяа", uk: "Усі школи" },
} satisfies Record<string, L9>;

/** 헤야 목록 화면과 같은 기준 — 지금 있는 헤야만 / 部屋一覧と同じ基準 — 今ある部屋だけ */
function heyas() {
  return Api.findDirectory().filter((r) => r.slug && (ichimonFor(r.nameEn) !== null || i(r.onBanzukeCount) > 0));
}
export function params(): string[] {
  return heyas().map((r) => String(r.slug));
}
function heya(slug: string) {
  return heyas().find((r) => String(r.slug) === slug);
}

let cache: { prof: RikishiProfileDto[]; hist: Map<string, RikishiHistoryDto> } | null = null;
function data() {
  if (!cache) {
    const hist = new Map(Api.findAllHistory().map((h) => [`${h.rikishiId}:${h.bashoId}`, h] as [string, RikishiHistoryDto]));
    cache = { prof: Api.findProfiles(), hist };
  }
  return cache;
}

function heyaName(lg: Lang, slug: string): string {
  const h = heya(slug);
  return h ? namePair(lg, h.name, h.nameJa, h.nameEn) : slug;
}

function lists(slug: string) {
  const latest = String(bashoList()[0]?.id ?? "");
  const { prof, hist } = data();
  const mine = prof.filter((p) => String(p.heyaSlug) === slug);
  const now = mine.filter((p) => String(p.lastBasho) === latest && hist.has(`${p.id}:${latest}`))
    .map((p) => ({ p, h: hist.get(`${p.id}:${latest}`)! }))
    .sort((a, b) => i(a.h.rankValue, 99999) - i(b.h.rankValue, 99999));
  const past = mine.filter((p) => p.retiredBasho && (p.bestDivision === "Makuuchi" || p.bestDivision === "Juryo"))
    .sort((a, b) => i(a.bestRankValue, 99999) - i(b.bestRankValue, 99999));
  return { latest, now, past };
}

export function meta(lg: Lang, slug: string): Meta {
  const name = heyaName(lg, slug);
  const { now, past } = lists(slug);
  return { title: tx(W.title, lg, { name }), description: tx(W.desc, lg, { name, n: now.length, m: past.length }), image: "og/heya.png" };
}

export default function HeyaOnePage({ lg, slug }: { lg: Lang; slug: string }) {
  const h = heya(slug);
  const m = meta(lg, slug);
  const { latest, now, past } = lists(slug);
  const yc = yushoCounts();
  const ys = (p: RikishiProfileDto) => yc.get(String(p.id)) ?? 0;
  const total = [...now.map((x) => x.p), ...past].reduce((a, p) => a + ys(p), 0);
  const mon = h ? ichimonFor(h.nameEn) : null;
  const [monKo, monJa] = ichimonLabel(mon);
  const links: ReactNode[] = [];
  if (h?.youtubeChannelId) links.push(<a key="yt" className="chip" href={`https://www.youtube.com/channel/${h.youtubeChannelId}`} target="_blank" rel="noopener">YouTube</a>);
  if (h?.twitterHandle) links.push(<a key="x" className="chip" href={`https://x.com/${h.twitterHandle}`} target="_blank" rel="noopener">X</a>);
  if (h?.instagram) links.push(<a key="ig" className="chip" href={`https://instagram.com/${h.instagram}`} target="_blank" rel="noopener">Instagram</a>);
  if (h?.officialUrl) links.push(<a key="u" className="chip" href={String(h.officialUrl)} target="_blank" rel="noopener">{t("공식", lg)}</a>);
  const who = (p: RikishiProfileDto) => {
    const main = pick(lg, p.name, p.nameJa, p.nameEn);
    const sub = nameSub(lg, p.nameJa, main);
    return <><RikishiLink lg={lg} id={p.id}>{main}</RikishiLink>{sub && !main.includes(sub) ? <span className="rec-sub"> {sub}</span> : null}</>;
  };
  return (
    <Page lg={lg} path={`heya/${slug}`} current="heya" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "heya")}>{tx(W.back, lg)}</a>
          {mon ? <> · {t("{mon} 일문", lg, { mon: t(monKo, lg) })}{nameSub(lg, monJa, t(monKo, lg)) ? ` ${monJa}一門` : ""}</> : null}</p>
        <h1>{m.title}</h1>
        <p className="sub">{m.description}</p>
        {total ? <p className="sub"><strong>{tx(W.sum, lg, { n: total })}</strong></p> : null}
        {links.length ? <div className="links">{links}</div> : null}
      </div>
      <main>
        <h2>{tx(W.now, lg, { basho: bashoLabel(latest, lg) })}</h2>
        {now.length ? (
          <div className="table-scroll"><table className="wide">
            <thead><tr><th>{tx(W.colRank, lg)}</th><th>{tx(W.colWho, lg)}</th><th>{tx(W.colRec, lg)}</th><th>{tx(W.colYusho, lg)}</th></tr></thead>
            <tbody>{now.map(({ p, h: x }) => (
              <tr key={String(p.id)}>
                <td>{rankShort(x.rankKind, x.rankNum, x.division, lg)}</td>
                <td>{who(p)}</td>
                <td className="num">{recTxt(x.wins, x.losses, x.absences, lg)}</td>
                <td className="num">{ys(p) ? tx(W.times, lg, { n: ys(p) }) : "–"}</td>
              </tr>
            ))}</tbody>
          </table></div>
        ) : <p>{tx(W.none, lg)}</p>}
        <h2>{tx(W.past, lg)}</h2>
        {past.length ? (
          <div className="table-scroll"><table className="wide">
            <thead><tr><th>{tx(W.colWho, lg)}</th><th>{tx(W.colBest, lg)}</th><th>{tx(W.colYusho, lg)}</th><th>{tx(W.colYears, lg)}</th></tr></thead>
            <tbody>{past.map((p) => (
              <tr key={String(p.id)}>
                <td>{who(p)}</td>
                <td>{rankShort(p.bestKind, p.bestNum, p.bestDivision, lg)}</td>
                <td className="num">{ys(p) ? tx(W.times, lg, { n: ys(p) }) : "–"}</td>
                <td>{bashoLabel(p.debutBasho, lg)} – {bashoLabel(p.lastBasho, lg)}</td>
              </tr>
            ))}</tbody>
          </table></div>
        ) : <p>{tx(W.none, lg)}</p>}
        <div className="note"><p>{tx(W.note, lg)}</p></div>
      </main>
    </Page>
  );
}
