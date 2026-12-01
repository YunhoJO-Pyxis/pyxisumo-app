/**
 * 지난 대회 목록 — 파이썬판 build_banzuke_pages 의 앞부분.
 * 過去の場所一覧 — Python 版 build_banzuke_pages の前半。
 */
import { bashoLabel, bashoName, venueText } from "../../lib/format";
import { t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { bashoList, genLine } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { StatusPill } from "../parts";

export function meta(lg: Lang): Meta {
  return { title: t("지난 대회", lg) };
}

export default function BanzukeListPage({ lg }: { lg: Lang }) {
  const basho = bashoList();
  return (
    <Page lg={lg} path="banzuke" current="banzuke" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow">{t("아카이브", lg)}</p>
        <h1>{t("지난 대회", lg)}</h1>
        <p className="sub">{t("수록된 {n}개 대회의 반즈케입니다. 대회를 눌러 서열표를 보세요.", lg, { n: basho.length })}</p>
      </div>
      <main>
        <div className="cards">
          {basho.map(({ id: bid, name, nameJa, venue, status, entryCount: n }) => (
            <a className="card" href={href(lg, `banzuke/${bid}`)} key={String(bid)}>
              <div className="t">{bashoLabel(bid, lg)} {bashoName(name, nameJa, bid, lg)}</div>
              <div className="ja">{venueText(venue, lg)}</div>
              <div className="m">{t("총 {n}명", lg, { n: i(n) })} · <StatusPill lg={lg} status={status} /></div>
            </a>
          ))}
        </div>
      </main>
    </Page>
  );
}
