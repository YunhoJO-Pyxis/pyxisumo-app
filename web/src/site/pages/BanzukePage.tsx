/**
 * 대회 하나의 반즈케 (성적·승패 줄 포함) — 파이썬판 build_banzuke_pages 의 뒷부분.
 * 一場所の番付（成績・星取付き）— Python 版 build_banzuke_pages の後半。
 */
import { Api, type BashoSummaryDto } from "../../lib/api";
import { bashoLabel, bashoName, venueText } from "../../lib/format";
import { hoshiForBasho } from "../../lib/hoshi";
import { t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { bashoList } from "../../lib/site";
import { i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { BanzukeTable, DivisionJump, StatusPill } from "../parts";

function find(bid: string): BashoSummaryDto {
  const b = bashoList().find((r) => r.id === bid);
  if (!b) throw new Error(`대회가 없습니다 / 場所がありません: ${bid}`);
  return b;
}

/** 페이지를 만들 대회 id 들 / ページを作る場所 id */
export function params(): string[] {
  return bashoList().map((r) => String(r.id));
}

export function meta(lg: Lang, bid: string): Meta {
  const { name, nameJa } = find(bid);
  const bname = bashoName(name, nameJa, bid, lg);
  return {
    title: `${bashoLabel(bid, lg)} ${bname}`,
    description: t("{basho} 반즈케 전체", lg, { basho: `${bashoLabel(bid, lg)} ${bname}` }),
  };
}

export default function BanzukePage({ lg, bid }: { lg: Lang; bid: string }) {
  const { name, nameJa, venue, startDate: start, endDate: end, status, entryCount: n } = find(bid);
  const rows = Api.findBanzuke(bid);
  const bname = bashoName(name, nameJa, bid, lg);
  return (
    <Page lg={lg} path={`banzuke/${bid}`} current="banzuke" scripts={["filter.js"]}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "banzuke")}>{t("지난 대회", lg)}</a> · {venueText(venue, lg)}</p>
        <h1>{bashoLabel(bid, lg)} {bname}<StatusPill lg={lg} status={status} /></h1>
        <p className="sub">{start ?? ""} ~ {end ?? ""} · {t("총 {n}명", lg, { n: i(n) })}</p>
      </div>
      <main>
        <DivisionJump lg={lg} rows={rows} />
        <BanzukeTable lg={lg} rows={rows} hoshi={hoshiForBasho(bid, rows)} />
      </main>
    </Page>
  );
}
