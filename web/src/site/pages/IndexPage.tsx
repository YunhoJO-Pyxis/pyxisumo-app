/**
 * 현재 반즈케 — 발표된 서열표 그대로 (성적·대전은 '진행 중 바쇼' 쪽). 파이썬판 build_index.
 * 現在の番付 — 発表された番付そのまま（成績・取組は「開催中の場所」側）。Python 版 build_index。
 */
import { lastResultDay } from "../../lib/bouts";
import { Api, type SiteStatsDto } from "../../lib/api";
import { bashoLabel, bashoName, bashoTitle, venueText } from "../../lib/format";
import { t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { currentBasho, genLine, liveLabel } from "../../lib/site";
import { comma, i } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { NextBasho } from "../NextBasho";
import { BanzukeTable, DivisionJump, NameNote, RaceSection, StatusPill } from "../parts";

export function meta(lg: Lang): Meta {
  const { id: bid, name, nameJa } = currentBasho();
  // 해를 넣는다 — '九州場所 番付' 처럼 해와 함께 검색된다 / 年を入れる — 年と一緒に検索される
  const full = bashoTitle(name, nameJa, bid, lg);
  return {
    title: t("{basho} 반즈케", lg, { basho: full }),
    description: t("{basho} 반즈케 — 마쿠우치·쥬료 전원의 지위", lg, { basho: full }),
  };
}

export default function IndexPage({ lg }: { lg: Lang }) {
  // 수록 현황 (자료가 없으면 0) / 収録状況（データがなければ 0）
  const st: SiteStatsDto = Api.findSiteStats()
    ?? { rikishiCount: 0, banzukeCount: 0, torikumiCount: 0, bashoCount: 0, firstBasho: "", lastBasho: "" };
  const { id: bid, name, nameJa, venue, startDate: start, endDate: end, status, entryCount } = currentBasho();
  const b = String(bid);
  const rows = Api.findBanzuke(b);
  const bname = bashoName(name, nameJa, bid, lg);
  const when = start && end ? `${start} ~ ${end}` : "";
  const live = liveLabel(lg);

  // 대회 중이면 맨 위에 '지금 선두' 한 줄씩 / 場所中なら一番上に「今の先頭」を一行ずつ
  let now = null;
  if (String(status) === "ongoing") {
    const played = Api.findRecentDays(b).filter((r) => r && r.day);
    const done = lastResultDay(b);
    if (played.length && done) {
      const seki = Api.findBanzukeSekitori(b);
      const race = RaceSection({ lg, bid: b, rows: seki, doneDay: done, finished: false, maxGroups: 1, extraClass: "race-now" });
      if (race) {
        now = (
          <>
            {race}
            <p className="race-links">
              <a href={href(lg, "today")}>{t("오늘의 대전", lg)} →</a>
              <a href={href(lg, "basho")}>{live} →</a>
            </p>
          </>
        );
      }
    }
  }

  return (
    <Page lg={lg} path="" current="" generated={genLine(lg)} scripts={["filter.js"]}>
      <div className="page-head">
        <p className="eyebrow">{bashoLabel(bid, lg)} · {venueText(venue, lg)}</p>
        <h1>{t("{basho} 반즈케", lg, { basho: bname })}<StatusPill lg={lg} status={status} /></h1>
        <p className="sub">
          {when} · {t("총 {n}명", lg, { n: i(entryCount) })} · {t("대회 시작 약 2주 전에 발표되어 15일 동안 바뀌지 않습니다.", lg)}
        </p>
      </div>
      <main>
        {now}
        <NextBasho lg={lg} />
        <div className="note ok">
          <p>
            {t("이 표는", lg)} <strong>{t("발표된 반즈케 그대로", lg)}</strong>{t("입니다 — 지위·선수·헤야만 있습니다.", lg)}{" "}
            {t("성적·휴장·오늘 대전은 다음 쪽에서 보세요:", lg)} <a href={href(lg, "basho")}>{live}</a>
          </p>
        </div>
        <DivisionJump lg={lg} rows={rows} />
        <BanzukeTable lg={lg} rows={rows} showRecord={false} />
        <h2>{t("수록 현황", lg)}</h2>
        <div className="grid">
          <div className="stat"><span className="k">{t("리키시", lg)}</span><span className="v">{comma(i(st.rikishiCount))}</span>{" "}
            <span className="d">{t("은퇴 선수 포함", lg)}</span></div>
          <div className="stat"><span className="k">{t("반즈케 기록", lg)}</span><span className="v">{comma(i(st.banzukeCount))}</span>{" "}
            <span className="d">{t("{n}개 대회", lg, { n: comma(i(st.bashoCount)) })}</span></div>
          <div className="stat"><span className="k">{t("대전 기록", lg)}</span><span className="v">{comma(i(st.torikumiCount))}</span>{" "}
            <span className="d">{bashoLabel(st.firstBasho, lg)} ~ {bashoLabel(st.lastBasho, lg)}</span></div>
        </div>
        <NameNote lg={lg} />
      </main>
    </Page>
  );
}
