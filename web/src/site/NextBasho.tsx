/**
 * 첫 화면 맨 위의 '다음 대회' 칸 — 개막일, 남은 날(D-n), 반즈케 발표일, 예상 반즈케·일정 링크.
 * 最初の画面の一番上の「次の場所」— 初日、残り日数、番付発表日、予想番付・日程へのリンク。
 * 남은 날은 브라우저가 계산한다 (assets/page-ui.js 의 .js-days) — 사이트는 하루 한 번만 다시 만들어지므로.
 */
import schedule from "../content/schedule.json";
import { bashoTitle, venueText } from "../lib/format";
import { t, type Lang } from "../lib/i18n";
import { href } from "../lib/paths";
import { currentBasho } from "../lib/site";
import { dateTxt } from "./pages/RecordsPage";

type L9 = Record<Lang, string>;
const tx = (o: L9, lg: Lang, v: Record<string, string> = {}) =>
  (o[lg] ?? o.en).replace(/\{(\w+)\}/g, (m, k) => (k in v ? v[k] : m));

const W = {
  next: { ko: "다음 대회", ja: "次の場所", en: "Next tournament", fr: "Prochain tournoi", es: "Próximo torneo", de: "Nächstes Turnier", zh: "下一个场所", mn: "Дараагийн тэмцээн", uk: "Наступний турнір" },
  start: { ko: "{date} 개막", ja: "{date} 初日", en: "starts {date}", fr: "début le {date}", es: "empieza el {date}", de: "Beginn {date}", zh: "{date} 初日", mn: "{date} эхэлнэ", uk: "початок {date}" },
  banzuke: { ko: "반즈케 발표 {date}", ja: "番付発表 {date}", en: "banzuke out {date}", fr: "banzuke publié le {date}", es: "banzuke el {date}", de: "Banzuke am {date}", zh: "番付发表 {date}", mn: "банзукэ {date}", uk: "банзуке {date}" },
  fmt: { ko: "D-{n}", ja: "あと{n}日", en: "in {n} days", fr: "dans {n} jours", es: "en {n} días", de: "in {n} Tagen", zh: "还有{n}天", mn: "{n} хоногийн дараа", uk: "через {n} дн." },
  today: { ko: "오늘", ja: "今日", en: "today", fr: "aujourd'hui", es: "hoy", de: "heute", zh: "今天", mn: "өнөөдөр", uk: "сьогодні" },
  sched: { ko: "대회 일정", ja: "本場所日程", en: "Schedule", fr: "Calendrier", es: "Calendario", de: "Turnierkalender", zh: "赛程", mn: "Тэмцээний хуваарь", uk: "Розклад турнірів" },
} satisfies Record<string, L9>;

type Sched = { id: string; start: string; end: string; banzuke: string; venue: string };

/** 보여 줄 대회 — 지금 반즈케의 대회가 아직 안 열렸으면 그것, 아니면 일정표의 그다음 / 表示する場所 */
function target(): Sched | null {
  const { id, status } = currentBasho();
  const cur = String(id);
  const list = (schedule as { basho: Sched[] }).basho;
  const st = String(status);
  if (st === "ongoing") return null;   // 대회 중에는 '지금 선두' 칸이 대신한다 / 場所中は「今の先頭」が代わる
  if (st !== "finished") return list.find((b) => b.id === cur) ?? null;
  return list.find((b) => b.id > cur) ?? null;
}

export function NextBasho({ lg }: { lg: Lang }) {
  const b = target();
  if (!b) return null;
  const days = (iso: string) => (
    <span className="js-days next-days" data-date={iso} data-fmt={tx(W.fmt, lg)} data-today={tx(W.today, lg)} hidden></span>
  );
  return (
    <div className="note next-basho">
      <p>
        <strong>{tx(W.next, lg)}: {bashoTitle(null, null, b.id, lg)}</strong> · {venueText(b.venue, lg)}<br />
        {tx(W.start, lg, { date: dateTxt(b.start, lg) })} {days(b.start)}
        {" · "}{tx(W.banzuke, lg, { date: dateTxt(b.banzuke, lg) })} {days(b.banzuke)}
      </p>
      <p className="race-links">
        <a href={href(lg, "yosou")}>{t("예상 반즈케", lg)} →</a>
        <a href={href(lg, "schedule")}>{tx(W.sched, lg)} →</a>
      </p>
    </div>
  );
}
