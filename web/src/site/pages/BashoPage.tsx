/**
 * 진행 중 바쇼 — 성적·휴장·최근 두 날의 대전과 역대 전적. 파이썬판 build_basho.
 * 開催中の場所 — 成績・休場・直近二日の取組と対戦成績。Python 版 build_basho。
 */
import { recentBoutLines } from "../../lib/bouts";
import { Api } from "../../lib/api";
import { bashoLabel, bashoName, bashoTitle, dayLabel, venueText } from "../../lib/format";
import { hoshiForBasho } from "../../lib/hoshi";
import { t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { currentBasho, genLine, genTime } from "../../lib/site";
import { Page, type Meta } from "../Chrome";
import { BanzukeTable, DivisionJump, RaceSection, StatusPill } from "../parts";
import { NAV_RACE } from "./RacePage";

export function meta(lg: Lang): Meta {
  const { id: bid, name, nameJa } = currentBasho();
  const full = bashoTitle(name, nameJa, bid, lg);
  return {
    title: t("{basho} 진행 상황", lg, { basho: full }),
    description: t("{basho} — 성적·휴장·오늘 대전과 역대 전적", lg, { basho: full }),
  };
}

/** 결과가 실제로 들어온 가장 늦은 일차 (live.json 의 result_day) / 結果が実際に入った最も遅い日 */
export function resultDay(lg: Lang = "ko"): number {
  const b = String(currentBasho().id);
  let best = 0;
  for (const [d, got] of recentBoutLines(b, lg)) {
    if ([...got.values()].some((x) => x.won || x.lost)) best = Math.max(best, d);
  }
  return best;
}

export default function BashoPage({ lg }: { lg: Lang }) {
  const { id: bid, name, nameJa, venue, startDate: start, endDate: end, status } = currentBasho();
  const b = String(bid);
  // 이 페이지만 관취(십량 이상)로 남긴다 / このページだけ関取（十両以上）に絞る
  const rows = Api.findBanzukeSekitori(b);
  const bname = bashoName(name, nameJa, bid, lg);
  const recent = recentBoutLines(b, lg);
  const ongoing = String(status) === "ongoing";
  const day = recent.length ? recent[recent.length - 1][0] : 0;
  const bouts = recent.length ? recent[recent.length - 1][1] : new Map();
  const lines: [string, typeof bouts][] = recent.map(([d, got]) => [dayLabel(start, d, lg), got]);
  const rday = resultDay(lg);

  let line: string;
  let note = null;
  if (bouts.size) {
    const all = [...bouts.values()];
    const done = Math.floor(all.filter((x) => x.won || x.lost).length / 2);
    const nBouts = Math.floor(bouts.size / 2);
    line = t("{d}일째", lg, { d: day }) + " · " + (done
      ? t("{n}경기 중 {done}경기 종료", lg, { n: nBouts, done })
      : t("{n}경기 · 아직 결과 없음", lg, { n: nBouts }));
    note = (
      <div className="note"><p>
        {t("선수 이름 아래에 최근 두 날의 대전이 붙어 있습니다 — 상대, 승패, 그리고 두 선수의 역대 전적입니다.", lg)}{" "}
        {t("쉬고 있는 선수에게는 성적 옆에 휴장 표시가 붙습니다.", lg)}
      </p></div>
    );
  } else if (ongoing) {
    line = t("아직 대전 기록이 없습니다", lg);
  } else {
    line = t("아직 대전 기록이 없습니다", lg);
    note = <div className="note"><p>{t("대전 기록이 아직 없습니다. 본대회가 시작되면 이 자리에 그날의 상대와 역대 전적이 나옵니다.", lg)}</p></div>;
  }

  // 화면은 스스로 바뀌지 않는다 — 자료 시각만 적는다 / 画面は自分では変わらない — データの時刻だけ書く
  const liveBox = ongoing ? (
    <p className="live-bar"><span className="live-dot"></span><span>
      {t("{when} 자료 · 대회 중에는 10분마다 갱신됩니다 — 새 결과는 새로고침(F5)하면 보입니다", lg, { when: genTime() })}
    </span></p>
  ) : null;

  return (
    <Page lg={lg} path="basho" current="basho" generated={genLine(lg)} scripts={["filter.js"]}>
      <div className="page-head">
        <p className="eyebrow">{bashoLabel(bid, lg)} · {venueText(venue, lg)}</p>
        <h1>{bname}<StatusPill lg={lg} status={status} /></h1>
        <p className="sub">{start ?? ""} ~ {end ?? ""} · {line}</p>
      </div>
      <main>
        {liveBox}
        <RaceSection lg={lg} bid={b} rows={rows} doneDay={rday} finished={String(status) === "finished"} />
        {rday ? <p className="bz-note"><a href={href(lg, "race")}>{NAV_RACE[lg]} →</a></p> : null}
        {note}
        <DivisionJump lg={lg} rows={rows} />
        <BanzukeTable lg={lg} rows={rows} boutLines={lines} hoshi={hoshiForBasho(b, rows)} />
        <p className="bz-note">
          {t("'역대'는 이 사이트가 받아 둔 대전 기록에서 센 두 선수의 통산 전적으로, 앞 숫자가 그 선수의 승수입니다.", lg)}{" "}
          {t("발표된 서열표만 보려면 다음 쪽을 보세요:", lg)} <a href={href(lg, "")}>{t("현재 반즈케", lg)}</a>
        </p>
      </main>
    </Page>
  );
}
