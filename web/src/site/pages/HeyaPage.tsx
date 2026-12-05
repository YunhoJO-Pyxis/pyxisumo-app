/**
 * 헤야 디렉토리 — 일문으로 걸러 보기, 세키토리, SNS 링크. 파이썬판 build_heya.
 * 部屋ディレクトリ — 一門で絞り込み、関取、SNS リンク。Python 版 build_heya。
 */
import type { ReactNode } from "react";
import { Api, type HeyaMemberDto } from "../../lib/api";
import { namePair, nameSub } from "../../lib/format";
import { ICHIMON_ORDER, ichimonFor, ichimonLabel } from "../../lib/ichimon";
import { nameLang, pick, t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { genLine } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";

export function meta(lg: Lang): Meta {
  return { title: t("스모 헤야", lg), description: t("헤야별 소속 세키토리와 공식 YouTube·SNS 링크", lg), image: "og/heya.png" };
}

export default function HeyaPage({ lg }: { lg: Lang }) {
  // 지금 있는 헤야만 — 일문 표에 있거나, 이번 반즈케에 소속 리키시가 있는 곳
  // 今ある部屋だけ — 一門表にあるか、今回の番付に所属力士がいるところ
  const rows = Api.findDirectory().filter((r) => ichimonFor(r.nameEn) !== null || i(r.onBanzukeCount) > 0);
  // 헤야(slug)마다 지금의 세키토리 / 部屋（slug）ごとの現在の関取
  const membersBy = new Map<string, HeyaMemberDto[]>();
  for (const r of Api.findSekitoriMembersAll()) {
    const k = String(r.slug);
    (membersBy.get(k) ?? membersBy.set(k, []).get(k)!).push(r);
  }
  // 예상 반즈케에 선수가 있는 헤야 / 予想番付に力士がいる部屋
  const predicted = new Set(Api.findPredictedHeyaSlugs().map((r) => String(r.slug)));
  const nByMon = new Map<string, number>();

  const cards = rows.map((r) => {
    const { slug, name, nameJa, nameEn, youtubeChannelId: yt, twitterHandle: x, instagram: ig, officialUrl: url,
      sekitoriCount: nSekitori } = r;
    const links: ReactNode[] = [];
    if (predicted.has(String(slug))) {
      links.push(<a key="y" className="chip" href={href(lg, "yosou", `#heya-${slug}`)}>{t("예상 반즈케", lg)}</a>);
    }
    if (yt) links.push(<a key="yt" className="chip" href={`https://www.youtube.com/channel/${yt}`} target="_blank" rel="noopener">YouTube</a>);
    if (x) links.push(<a key="x" className="chip" href={`https://x.com/${x}`} target="_blank" rel="noopener">X</a>);
    if (ig) links.push(<a key="ig" className="chip" href={`https://instagram.com/${ig}`} target="_blank" rel="noopener">Instagram</a>);
    if (url) links.push(<a key="u" className="chip" href={String(url)} target="_blank" rel="noopener">{t("공식", lg)}</a>);

    const members = membersBy.get(String(slug)) ?? [];
    let mnames = members.slice(0, 6).map((m) => pick(lg, m.name, m.nameJa, m.nameEn)).join(" · ");
    if (members.length > 6) mnames += " " + t("외 {n}명", lg, { n: members.length - 6 });

    const mon = ichimonFor(nameEn);
    nByMon.set(mon ?? "unknown", (nByMon.get(mon ?? "unknown") ?? 0) + 1);
    const [monKo, monJa] = ichimonLabel(mon);
    let monTxt: ReactNode;
    if (mon) {
      const monHead = t("{mon} 일문", lg, { mon: t(monKo, lg) });
      const monKanji = nameSub(lg, monJa, t(monKo, lg));
      monTxt = <div className="mon">{monHead}{monKanji ? <>{" "}<span>{monKanji}一門</span></> : null}</div>;
    } else {
      monTxt = <div className="mon unknown">{t("일문 미상", lg)}</div>;
    }
    const title = namePair(lg, name, nameJa, nameEn);
    const sub = nameLang(lg) === "en" ? "" : String(nameEn ?? "");
    return (
      <div className="card" data-ichimon={mon ?? "unknown"} key={String(slug)}>
        <div className="t"><a href={href(lg, `heya/${slug}`)}>{title}</a></div>
        {sub ? <div className="ja">{sub}</div> : null}
        {monTxt}
        <div className="m">{t("세키토리 {n}명", lg, { n: i(nSekitori) })}{mnames ? ` · ${mnames}` : ""}</div>
        {links.length ? <div className="links">{links}</div> : null}
      </div>
    );
  });

  const chips: ReactNode[] = [
    <button type="button" className="jump is-on" data-filter="all" key="all">{t("전체", lg)} <span>{rows.length}</span></button>,
  ];
  for (const code of ICHIMON_ORDER) {
    const n = nByMon.get(code) ?? 0;
    if (!n) continue;
    const [ko] = ichimonLabel(code);
    chips.push(<button type="button" className="jump" data-filter={code} key={code}>{t(ko, lg)} <span>{n}</span></button>);
  }
  if (nByMon.get("unknown")) {
    chips.push(<button type="button" className="jump" data-filter="unknown" key="unknown">{t("일문 미상", lg)} <span>{nByMon.get("unknown")}</span></button>);
  }

  return (
    <Page lg={lg} path="heya" current="heya" generated={genLine(lg)} scripts={["filter.js"]}>
      <div className="page-head">
        <p className="eyebrow">{t("헤야 디렉토리", lg)}</p>
        <h1>{t("스모 헤야", lg)}</h1>
        <p className="sub">{t("{n}개 헤야. 일문(一門)으로 걸러 볼 수 있습니다.", lg, { n: rows.length })}</p>
      </div>
      <main>
        <nav className="jumpbar" id="ichimon-filter" aria-label={t("일문 고르기", lg)} data-filter-for="#heya-cards"
          data-filter-attr="data-ichimon" data-hash-prefix="mon-" data-empty="#heya-empty">{chips}</nav>
        <p className="bz-note" id="filter-note">{t("일문은 헤야들의 계보 그룹입니다. 같은 일문끼리는 원칙적으로 본대회에서 맞붙지 않습니다.", lg)}{" "}
          {t("자세한 설명은 다음 쪽에 있습니다:", lg)} <a href={href(lg, "guide", "#ichimon")}>{t("스모 기초 지식", lg)}</a></p>
        <div className="note">
          <p>{t("협회가 2025년 4월 통달로 헤야 SNS 를 규제하면서,", lg)}{" "}
            <strong>{t("본대회 기간 중에는 새 영상이 올라오지 않습니다.", lg)}</strong>{" "}
            {t("홀수 달에 채널이 조용한 것은 정상입니다.", lg)}</p>
        </div>
        <div className="cards" id="heya-cards">{cards}</div>
        <p className="search-empty" id="heya-empty" hidden>{t("이 일문에 해당하는 헤야가 없습니다.", lg)}</p>
      </main>
    </Page>
  );
}
