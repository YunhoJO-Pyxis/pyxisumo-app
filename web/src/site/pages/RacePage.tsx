/**
 * 우승 경쟁 (/{lang}/race/) — 진행 중 바쇼의 마쿠우치·쥬료 선두와 추격자. 대회가 끝나면 우승·삼상.
 * 優勝争い — 開催中の場所の幕内・十両の先頭と追う力士。場所が終われば優勝・三賞。
 * 「優勝争い」「優勝 行方」で検索されるので、진행 상황 페이지의 같은 칸을 따로 주소를 주어 둔다.
 */
import { Api } from "../../lib/api";
import { bashoTitle } from "../../lib/format";
import { t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { currentBasho, genLine } from "../../lib/site";
import { Page, type Meta } from "../Chrome";
import { RaceSection } from "../parts";
import { resultDay } from "./BashoPage";

type L9 = Record<Lang, string>;
const tx = (o: L9, lg: Lang, v: Record<string, string | number> = {}) =>
  (o[lg] ?? o.en).replace(/\{(\w+)\}/g, (m, k) => (k in v ? String(v[k]) : m));

export const NAV_RACE: L9 = { ko: "우승 경쟁", ja: "優勝争い", en: "Title race", fr: "Course au titre", es: "Carrera por el título", de: "Titelrennen", zh: "优胜争夺", mn: "Түрүүний өрсөлдөөн", uk: "Боротьба за перемогу" };
const TITLE: L9 = { ko: "{basho} 우승 경쟁", ja: "{basho} 優勝争い", en: "{basho} title race", fr: "{basho} : course au titre", es: "{basho}: carrera por el título", de: "{basho}: Titelrennen", zh: "{basho} 优胜争夺", mn: "{basho} түрүүний өрсөлдөөн", uk: "{basho}: боротьба за перемогу" };
const DESC: L9 = {
  ko: "{basho} 마쿠우치·쥬료 우승 경쟁 — 선두와 1패 차·2패 차 선수, 남은 일수. 대회 중에는 10분마다 갱신합니다.",
  ja: "{basho}の幕内・十両の優勝争い — 先頭と1差・2差で追う力士、残り日数。場所中は10分ごとに更新します。",
  en: "Makuuchi and Juryo title race for {basho}: the leaders, who is one or two losses behind, and days left. Updated every 10 minutes during the tournament.",
  fr: "Course au titre makuuchi et juryo pour {basho} : les leaders, qui est à une ou deux défaites, jours restants. Mis à jour toutes les 10 minutes pendant le tournoi.",
  es: "Carrera por el título en makuuchi y juryo para {basho}: líderes, quién va a una o dos derrotas y días restantes. Se actualiza cada 10 minutos durante el torneo.",
  de: "Titelrennen in Makuuchi und Juryo für {basho}: die Führenden, wer ein oder zwei Niederlagen zurückliegt, verbleibende Tage. Während des Turniers alle 10 Minuten aktualisiert.",
  zh: "{basho}幕内・十两的优胜争夺——领先者与落后1败、2败的力士及剩余天数。场所期间每10分钟更新。",
  mn: "{basho} макүүчи, жүрёогийн түрүүний өрсөлдөөн — тэргүүлэгчид, нэг хоёр ялагдлаар хоцорч буй бөхчүүд, үлдсэн өдөр. Тэмцээний үеэр 10 минут тутам шинэчилнэ.",
  uk: "Боротьба за перемогу в макуучі та дзюрьо на {basho}: лідери, хто відстає на одну-дві поразки, скільки днів лишилося. Під час турніру оновлюється кожні 10 хвилин.",
};
const WAIT: L9 = {
  ko: "아직 대전 결과가 없습니다. 대회가 시작되면 이 자리에 선두와 추격자가 나옵니다.",
  ja: "まだ取組の結果がありません。場所が始まると、ここに先頭と追う力士が表示されます。",
  en: "No results yet. Once the tournament starts, the leaders and chasers appear here.",
  fr: "Pas encore de résultats. Les leaders et poursuivants apparaîtront ici dès le début du tournoi.",
  es: "Aún no hay resultados. Cuando empiece el torneo, aquí aparecerán los líderes y perseguidores.",
  de: "Noch keine Ergebnisse. Sobald das Turnier beginnt, erscheinen hier die Führenden und Verfolger.",
  zh: "还没有取组结果。场所开始后，这里会显示领先者和追赶者。",
  mn: "Одоохондоо үр дүн алга. Тэмцээн эхлэхэд тэргүүлэгчид энд гарна.",
  uk: "Результатів ще немає. Щойно турнір почнеться, тут з'являться лідери та переслідувачі.",
};
const MORE: L9 = { ko: "선수별 성적 전체 보기", ja: "全力士の成績を見る", en: "All results by rikishi", fr: "Tous les résultats par lutteur", es: "Todos los resultados por luchador", de: "Alle Ergebnisse je Ringer", zh: "查看全部力士成绩", mn: "Бүх бөхийн дүн", uk: "Усі результати за борцями" };
const SCHED: L9 = { ko: "대회 일정", ja: "本場所日程", en: "Schedule", fr: "Calendrier", es: "Calendario", de: "Turnierkalender", zh: "赛程", mn: "Тэмцээний хуваарь", uk: "Розклад турнірів" };

function title(lg: Lang): string {
  const { id, name, nameJa } = currentBasho();
  return bashoTitle(name, nameJa, id, lg);
}

export function meta(lg: Lang): Meta {
  const basho = title(lg);
  return { title: tx(TITLE, lg, { basho }), description: tx(DESC, lg, { basho }), image: "og/race.png" };
}

export default function RacePage({ lg }: { lg: Lang }) {
  const { id: bid, status } = currentBasho();
  const b = String(bid);
  const rows = Api.findBanzukeSekitori(b);
  const done = resultDay(lg);
  const finished = String(status) === "finished";
  const m = meta(lg);
  return (
    <Page lg={lg} path="race" current="basho" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow">{tx(NAV_RACE, lg)}</p>
        <h1>{m.title}</h1>
        <p className="sub">{m.description}</p>
      </div>
      <main>
        {done
          ? <RaceSection lg={lg} bid={b} rows={rows} doneDay={done} finished={finished} maxGroups={4} />
          : <div className="note"><p>{tx(WAIT, lg)} <a href={href(lg, "schedule")}>{tx(SCHED, lg)}</a></p></div>}
        <p className="bz-note"><a href={href(lg, "basho")}>{tx(MORE, lg)} →</a></p>
      </main>
    </Page>
  );
}
