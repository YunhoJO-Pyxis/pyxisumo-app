/**
 * 대회 일정 · 역대 기록 (우승자 · 요코즈나·오제키) — 검색으로 많이 찾는 '목록' 페이지들.
 * 本場所日程・歴代記録（優勝力士・横綱大関）— 検索でよく探される「一覧」ページ。
 *
 *   /{lang}/schedule/           대회 일정 (src/content/schedule.json — 일본스모협회 연간 일정)
 *   /{lang}/records/            역대 기록 (아래 두 페이지로 가는 길)
 *   /{lang}/records/yusho/      마쿠우치 우승자 — 자료: rikishi/awards (2016년~)
 *   /{lang}/records/yokozuna/   요코즈나·오제키 — 자료: rikishi/history (2000년~)
 *
 * 글자는 이 파일 안에 9개 언어로 함께 둔다 (이 페이지들만 쓰는 글이라 i18n.json 을 키우지 않으려고).
 * 文言はこのファイル内に9言語でまとめて置く（これらのページだけで使うため i18n.json を大きくしない）。
 */
import type { ReactNode } from "react";
import schedule from "../../content/schedule.json";
import { Api, type AwardDto, type RikishiHistoryDto, type RikishiProfileDto } from "../../lib/api";
import { bashoTitle, namePair, nameSub, rankName, rankShort, recTxt, venueText } from "../../lib/format";
import { HTML_LANG, t, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { bashoList, genLine, rikishiHref, yosouTarget } from "../../lib/site";
import { Page, type Meta } from "../Chrome";

type L9 = Record<Lang, string>;
/** 9개 언어 글자에서 하나를 고르고 {x} 를 채운다 / 9言語の文言から一つ選び {x} を埋める */
function tx(lg: Lang, o: L9, vars: Record<string, string | number> = {}): string {
  return (o[lg] ?? o.en).replace(/\{(\w+)\}/g, (m, k) => (k in vars ? String(vars[k]) : m));
}

// ── 글자 / 文言 ───────────────────────────────────────────────────────
const NAV_SCHEDULE: L9 = { ko: "대회 일정", ja: "本場所日程", en: "Schedule", fr: "Calendrier", es: "Calendario", de: "Turnierkalender", zh: "赛程", mn: "Тэмцээний хуваарь", uk: "Розклад турнірів" };
const NAV_RECORDS: L9 = { ko: "역대 기록", ja: "歴代記録", en: "Records", fr: "Records", es: "Récords", de: "Rekorde", zh: "历代纪录", mn: "Түүхэн амжилт", uk: "Рекорди" };

const W = {
  schTitle: { ko: "스모 대회 일정 {y1}·{y2}", ja: "大相撲 本場所日程 {y1}・{y2}", en: "Sumo tournament schedule {y1}–{y2}", fr: "Calendrier des tournois de sumo {y1}–{y2}", es: "Calendario de torneos de sumo {y1}–{y2}", de: "Sumo-Turnierkalender {y1}–{y2}", zh: "大相扑本场所赛程 {y1}–{y2}", mn: "Сумогийн тэмцээний хуваарь {y1}–{y2}", uk: "Розклад турнірів сумо {y1}–{y2}" },
  schDesc: { ko: "{y1}년·{y2}년 일본 대스모 본대회 6번의 개막·센슈라쿠 날짜, 장소, 반즈케 발표일.", ja: "{y1}年・{y2}年の大相撲本場所（年6場所）の初日・千秋楽、会場、番付発表日。", en: "Dates, venues and banzuke release days of the six grand sumo tournaments in {y1} and {y2}.", fr: "Dates, lieux et jours de publication du banzuke des six grands tournois de sumo en {y1} et {y2}.", es: "Fechas, sedes y días de publicación del banzuke de los seis grandes torneos de sumo de {y1} y {y2}.", de: "Termine, Austragungsorte und Banzuke-Veröffentlichungen der sechs großen Sumo-Turniere {y1} und {y2}.", zh: "{y1}年、{y2}年大相扑六个本场所的初日、千秋乐、会场与番付发表日。", mn: "{y1}, {y2} оны сумогийн зургаан их тэмцээний эхлэх, дуусах өдөр, байршил, банзукэ зарлах өдөр.", uk: "Дати, місця проведення та дні оголошення банзуке шести великих турнірів сумо у {y1} і {y2} роках." },
  schNote: { ko: "날짜는 일본스모협회가 발표한 연간 일정을 옮긴 것입니다. 바뀔 수 있으니 관전 계획은 공식 사이트에서도 확인하세요. 모든 대회는 15일간 열립니다.", ja: "日付は日本相撲協会が発表した年間日程によります。変更されることがあるので、観戦の予定は公式サイトでも確認してください。各場所は15日間です。", en: "Dates follow the annual schedule published by the Japan Sumo Association and may change; check the official site before planning a visit. Each tournament lasts 15 days.", fr: "Les dates suivent le calendrier annuel publié par l'Association japonaise de sumo et peuvent changer ; vérifiez le site officiel avant de prévoir une visite. Chaque tournoi dure 15 jours.", es: "Las fechas siguen el calendario anual publicado por la Asociación Japonesa de Sumo y pueden cambiar; consulte el sitio oficial antes de planear una visita. Cada torneo dura 15 días.", de: "Die Termine folgen dem Jahreskalender der Japanischen Sumo-Vereinigung und können sich ändern; vor einem Besuch bitte die offizielle Website prüfen. Jedes Turnier dauert 15 Tage.", zh: "日期依据日本相扑协会公布的年度赛程，可能有变动；计划观赛前请在官方网站确认。每个场所为期15天。", mn: "Огноо нь Японы сумогийн холбооны жилийн хуваарийг дагасан бөгөөд өөрчлөгдөж болно; үзэхээр төлөвлөхөөсөө өмнө албан ёсны сайтаас шалгаарай. Тэмцээн бүр 15 хоног үргэлжилнэ.", uk: "Дати відповідають річному розкладу Японської асоціації сумо й можуть змінитися; перед поїздкою перевірте офіційний сайт. Кожен турнір триває 15 днів." },
  year: { ko: "{y}년", ja: "{y}年", en: "{y}", fr: "{y}", es: "{y}", de: "{y}", zh: "{y}年", mn: "{y} он", uk: "{y} рік" },
  colBasho: { ko: "대회", ja: "場所", en: "Tournament", fr: "Tournoi", es: "Torneo", de: "Turnier", zh: "场所", mn: "Тэмцээн", uk: "Турнір" },
  colDates: { ko: "기간", ja: "期間", en: "Dates", fr: "Dates", es: "Fechas", de: "Termine", zh: "日期", mn: "Хугацаа", uk: "Дати" },
  colVenue: { ko: "장소", ja: "会場", en: "Venue", fr: "Lieu", es: "Sede", de: "Ort", zh: "会场", mn: "Байршил", uk: "Місце" },
  colBanzuke: { ko: "반즈케 발표", ja: "番付発表", en: "Banzuke release", fr: "Publication du banzuke", es: "Publicación del banzuke", de: "Banzuke-Veröffentlichung", zh: "番付发表", mn: "Банзукэ зарлах", uk: "Оголошення банзуке" },

  recTitle: { ko: "스모 역대 기록", ja: "大相撲 歴代記録", en: "Sumo records", fr: "Records du sumo", es: "Récords de sumo", de: "Sumo-Rekorde", zh: "大相扑历代纪录", mn: "Сумогийн түүхэн амжилт", uk: "Рекорди сумо" },
  recDesc: { ko: "마쿠우치 우승자와 우승 횟수 순위, 요코즈나·오제키 목록을 한곳에서.", ja: "幕内優勝力士と優勝回数ランキング、横綱・大関の一覧をまとめて。", en: "Makuuchi champions, the most-titles ranking and the list of yokozuna and ozeki in one place.", fr: "Les vainqueurs en makuuchi, le classement des titres et la liste des yokozuna et ozeki.", es: "Campeones de makuuchi, clasificación de títulos y lista de yokozuna y ozeki en un solo lugar.", de: "Makuuchi-Sieger, Rangliste der meisten Titel und die Liste der Yokozuna und Ozeki an einem Ort.", zh: "幕内优胜力士、优胜次数排名以及横纲、大关一览。", mn: "Макүүчийн аваргууд, түрүүний тоогоор эрэмбэ, ёкозүна ба озекийн жагсаалт нэг дор.", uk: "Переможці макуучі, рейтинг за кількістю перемог і список йокодзуна та одзекі в одному місці." },

  yuTitle: { ko: "마쿠우치 우승자 목록 ({from}~)", ja: "幕内優勝力士一覧（{from}〜）", en: "Makuuchi champions ({from}–)", fr: "Vainqueurs en makuuchi ({from}–)", es: "Campeones de makuuchi ({from}–)", de: "Makuuchi-Sieger ({from}–)", zh: "幕内优胜力士一览（{from}–）", mn: "Макүүчийн аваргууд ({from}–)", uk: "Переможці макуучі ({from}–)" },
  yuDesc: { ko: "{from}년부터 대회별 마쿠우치 우승자와 그때 지위·성적, 선수별 우승 횟수 순위.", ja: "{from}年以降の場所別の幕内優勝力士と、その時の地位・成績、力士別の優勝回数ランキング。", en: "Makuuchi champion of every tournament since {from}, with rank and record, plus the most-titles ranking.", fr: "Le vainqueur en makuuchi de chaque tournoi depuis {from}, avec rang et bilan, et le classement des titres.", es: "El campeón de makuuchi de cada torneo desde {from}, con rango y récord, y la clasificación de títulos.", de: "Der Makuuchi-Sieger jedes Turniers seit {from} mit Rang und Bilanz, dazu die Rangliste der meisten Titel.", zh: "{from}年以来各场所的幕内优胜力士及当时地位、成绩，以及力士优胜次数排名。", mn: "{from} оноос хойших тэмцээн бүрийн макүүчийн аварга, тухайн үеийн зэрэг, амжилт, түрүүний тоогоор эрэмбэ.", uk: "Переможець макуучі кожного турніру з {from} року з рангом і результатом, а також рейтинг за кількістю перемог." },
  mostTitles: { ko: "우승 횟수 순위", ja: "優勝回数ランキング", en: "Most titles", fr: "Plus de titres", es: "Más títulos", de: "Meiste Titel", zh: "优胜次数排名", mn: "Хамгийн олон түрүү", uk: "Найбільше перемог" },
  byBasho: { ko: "대회별 우승자", ja: "場所別優勝力士", en: "Champion by tournament", fr: "Vainqueur par tournoi", es: "Campeón por torneo", de: "Sieger je Turnier", zh: "各场所优胜力士", mn: "Тэмцээн бүрийн аварга", uk: "Переможці за турнірами" },
  colChamp: { ko: "우승자", ja: "優勝力士", en: "Champion", fr: "Vainqueur", es: "Campeón", de: "Sieger", zh: "优胜力士", mn: "Аварга", uk: "Переможець" },
  colRank: { ko: "지위", ja: "地位", en: "Rank", fr: "Rang", es: "Rango", de: "Rang", zh: "地位", mn: "Зэрэг", uk: "Ранг" },
  colRecord: { ko: "성적", ja: "成績", en: "Record", fr: "Bilan", es: "Récord", de: "Bilanz", zh: "成绩", mn: "Амжилт", uk: "Результат" },
  colWho: { ko: "선수", ja: "力士", en: "Rikishi", fr: "Lutteur", es: "Luchador", de: "Ringer", zh: "力士", mn: "Бөх", uk: "Борець" },
  colTitles: { ko: "우승", ja: "優勝", en: "Titles", fr: "Titres", es: "Títulos", de: "Titel", zh: "优胜", mn: "Түрүү", uk: "Перемоги" },
  times: { ko: "{n}회", ja: "{n}回", en: "{n}", fr: "{n}", es: "{n}", de: "{n}", zh: "{n}次", mn: "{n}", uk: "{n}" },
  yuRange: { ko: "우승 기록은 {from}년 1월 대회부터 있습니다. 그 이전 우승은 아직 넣지 못했습니다.", ja: "優勝の記録は{from}年1月場所からです。それ以前の優勝はまだ収録していません。", en: "Title records start with the January {from} tournament; earlier titles are not included yet.", fr: "Les titres sont enregistrés à partir du tournoi de janvier {from} ; les titres antérieurs ne sont pas encore inclus.", es: "Los títulos se registran desde el torneo de enero de {from}; los anteriores aún no están incluidos.", de: "Titel sind ab dem Januar-Turnier {from} erfasst; frühere Titel sind noch nicht enthalten.", zh: "优胜纪录自{from}年1月场所起；更早的优胜尚未收录。", mn: "Түрүүний бүртгэл {from} оны 1-р сарын тэмцээнээс эхэлнэ; түүнээс өмнөх түрүү хараахан ороогүй.", uk: "Перемоги записано з січневого турніру {from} року; раніші ще не додано." },

  ykTitle: { ko: "역대 요코즈나·오제키 ({from}~)", ja: "歴代横綱・大関（{from}〜）", en: "Yokozuna and Ozeki ({from}–)", fr: "Yokozuna et ozeki ({from}–)", es: "Yokozuna y ozeki ({from}–)", de: "Yokozuna und Ozeki ({from}–)", zh: "历代横纲・大关（{from}–）", mn: "Ёкозүна ба озеки ({from}–)", uk: "Йокодзуна та одзекі ({from}–)" },
  ykDesc: { ko: "{from}년 이후 반즈케에 오른 요코즈나·오제키 전원 — 그 지위의 첫 대회, 마지막 대회, 대회 수, 우승 횟수.", ja: "{from}年以降に番付に載った横綱・大関の全員 — その地位の最初と最後の場所、場所数、優勝回数。", en: "Every yokozuna and ozeki on the banzuke since {from}: first and last tournament at the rank, number of tournaments and titles.", fr: "Tous les yokozuna et ozeki inscrits au banzuke depuis {from} : premier et dernier tournoi au rang, nombre de tournois et de titres.", es: "Todos los yokozuna y ozeki del banzuke desde {from}: primer y último torneo en el rango, número de torneos y títulos.", de: "Alle Yokozuna und Ozeki im Banzuke seit {from}: erstes und letztes Turnier im Rang, Zahl der Turniere und Titel.", zh: "{from}年以来登上番付的全部横纲、大关——该地位的首个与最后场所、场所数、优胜次数。", mn: "{from} оноос хойш банзукэд орсон бүх ёкозүна, озеки — тухайн зэрэгт анх ба сүүлд оролцсон тэмцээн, тэмцээний тоо, түрүү.", uk: "Усі йокодзуна та одзекі в банзуке з {from} року: перший і останній турнір у ранзі, кількість турнірів і перемог." },
  colFirst: { ko: "첫 대회", ja: "最初の場所", en: "First", fr: "Premier", es: "Primero", de: "Erstes", zh: "首个场所", mn: "Эхний", uk: "Перший" },
  colLast: { ko: "마지막 대회", ja: "最後の場所", en: "Last", fr: "Dernier", es: "Último", de: "Letztes", zh: "最后场所", mn: "Сүүлийн", uk: "Останній" },
  colCount: { ko: "대회 수", ja: "場所数", en: "Basho", fr: "Tournois", es: "Torneos", de: "Turniere", zh: "场所数", mn: "Тэмцээн", uk: "Турніри" },
  active: { ko: "현역", ja: "現役", en: "Active", fr: "En activité", es: "En activo", de: "Aktiv", zh: "现役", mn: "Идэвхтэй", uk: "Активний" },
  ykRange: { ko: "지위 기록은 {from}년 1월 대회부터 있습니다. 그 전에 이미 그 지위였던 선수는 첫 대회가 {from}년 1월로 나옵니다. 우승 횟수는 {yfrom}년 이후만 셉니다.", ja: "地位の記録は{from}年1月場所からです。それ以前からその地位だった力士は、最初の場所が{from}年1月と表示されます。優勝回数は{yfrom}年以降のみ数えています。", en: "Rank records start in January {from}; anyone already at the rank before then shows January {from} as the first tournament. Titles are counted from {yfrom} only.", fr: "Les rangs sont enregistrés depuis janvier {from} ; un lutteur déjà à ce rang auparavant apparaît avec janvier {from} comme premier tournoi. Les titres ne sont comptés qu'à partir de {yfrom}.", es: "Los rangos se registran desde enero de {from}; quien ya tenía el rango antes aparece con enero de {from} como primer torneo. Los títulos solo se cuentan desde {yfrom}.", de: "Ränge sind ab Januar {from} erfasst; wer den Rang schon vorher hatte, erscheint mit Januar {from} als erstem Turnier. Titel werden erst ab {yfrom} gezählt.", zh: "地位纪录自{from}年1月场所起；此前已在该地位的力士，首个场所显示为{from}年1月。优胜次数仅计{yfrom}年以后。", mn: "Зэргийн бүртгэл {from} оны 1-р сараас эхэлнэ; түүнээс өмнө тухайн зэрэгтэй байсан бөхийн эхний тэмцээн {from} оны 1-р сар гэж харагдана. Түрүүг зөвхөн {yfrom} оноос тоолно.", uk: "Ранги записано з січня {from} року; хто мав ранг раніше, має першим турніром січень {from}. Перемоги враховано лише з {yfrom} року." },
} satisfies Record<string, L9>;

// ── 자료 / データ ─────────────────────────────────────────────────────
type Sched = { id: string; start: string; end: string; banzuke: string; venue: string };
const SCHED = (schedule as { basho: Sched[] }).basho;
const YEARS = [...new Set(SCHED.map((b) => b.id.slice(0, 4)))];

let cache: { prof: Map<string, RikishiProfileDto>; hist: Map<string, RikishiHistoryDto>; yusho: AwardDto[]; histAll: RikishiHistoryDto[] } | null = null;
function data() {
  if (cache) return cache;
  const prof = new Map(Api.findProfiles().map((p) => [String(p.id), p] as [string, RikishiProfileDto]));
  const histAll = Api.findAllHistory();
  const hist = new Map(histAll.map((h) => [`${h.rikishiId}:${h.bashoId}`, h] as [string, RikishiHistoryDto]));
  const yusho = Api.findAllAwards().filter((a) => a.award === "yusho" && a.division === "Makuuchi")
    .sort((a, b) => String(b.bashoId).localeCompare(String(a.bashoId)));
  cache = { prof, hist, yusho, histAll };
  return cache;
}
const yushoFrom = () => { const y = data().yusho; return y.length ? String(y[y.length - 1].bashoId).slice(0, 4) : ""; };
const rankFrom = () => data().histAll.reduce((m, h) => (String(h.bashoId) < m ? String(h.bashoId) : m), "999999").slice(0, 4);

function basTitle(id: string, lg: Lang): string {
  const b = bashoList().find((x) => String(x.id) === id);
  return bashoTitle(b?.name, b?.nameJa, id, lg);
}

/** 선수 이름 (+ 작은 한자) — 선수 페이지가 있으면 링크 / 力士名（＋小さな漢字）— 力士ページがあればリンク */
function Who({ lg, id }: { lg: Lang; id: unknown }): ReactNode {
  const p = data().prof.get(String(id));
  if (!p) return <span>#{String(id)}</span>;
  const main = namePair(lg, p.name, p.nameJa, p.nameEn);
  const sub = nameSub(lg, p.nameJa, main);
  const link = rikishiHref(lg, id);
  const name = link ? <a href={link}>{main}</a> : main;
  return <>{name}{sub ? <span className="rec-sub"> {sub}</span> : null}</>;
}

/** 날짜 '1월 10일 (일)' — 그 언어의 달력 표기로 / その言語の暦表記で */
function dateTxt(iso: string, lg: Lang): string {
  const d = new Date(`${iso}T00:00:00Z`);
  return new Intl.DateTimeFormat(HTML_LANG[lg], { month: "short", day: "numeric", weekday: "short", timeZone: "UTC" }).format(d);
}

// ── 대회 일정 / 本場所日程 ─────────────────────────────────────────────
export function scheduleMeta(lg: Lang): Meta {
  const y1 = YEARS[0], y2 = YEARS[YEARS.length - 1];
  return { title: tx(lg, W.schTitle, { y1, y2 }), description: tx(lg, W.schDesc, { y1, y2 }) };
}

export function SchedulePage({ lg }: { lg: Lang }) {
  const m = scheduleMeta(lg);
  const target = yosouTarget();
  return (
    <Page lg={lg} path="schedule" current="schedule">
      <div className="page-head">
        <p className="eyebrow">{tx(lg, NAV_SCHEDULE)}</p>
        <h1>{m.title}</h1>
        <p className="sub">{m.description}</p>
      </div>
      <main>
        {YEARS.map((y) => (
          <section key={y}>
            <h2>{tx(lg, W.year, { y })}</h2>
            <div className="table-scroll"><table className="wide">
              <thead><tr><th>{tx(lg, W.colBasho)}</th><th>{tx(lg, W.colDates)}</th><th>{tx(lg, W.colVenue)}</th><th>{tx(lg, W.colBanzuke)}</th></tr></thead>
              <tbody>{SCHED.filter((b) => b.id.startsWith(y)).map((b) => (
                <tr key={b.id}>
                  <td><strong>{basTitle(b.id, lg)}</strong>
                    {b.id === target ? <> · <a href={href(lg, "yosou")}>{t("예상 반즈케", lg)}</a></> : null}</td>
                  <td>{dateTxt(b.start, lg)} – {dateTxt(b.end, lg)}</td>
                  <td>{venueText(b.venue, lg)}</td>
                  <td>{dateTxt(b.banzuke, lg)}</td>
                </tr>
              ))}</tbody>
            </table></div>
          </section>
        ))}
        <div className="note"><p>{tx(lg, W.schNote)}</p></div>
      </main>
    </Page>
  );
}

// ── 역대 기록 (길잡이) / 歴代記録（案内） ───────────────────────────────
export function recordsMeta(lg: Lang): Meta {
  return { title: tx(lg, W.recTitle), description: tx(lg, W.recDesc) };
}

export function RecordsPage({ lg }: { lg: Lang }) {
  const yf = yushoFrom(), rf = rankFrom();
  const top = topTitles().slice(0, 5);
  return (
    <Page lg={lg} path="records" current="records" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow">{tx(lg, NAV_RECORDS)}</p>
        <h1>{tx(lg, W.recTitle)}</h1>
        <p className="sub">{tx(lg, W.recDesc)}</p>
      </div>
      <main>
        <div className="cards">
          <a className="card" href={href(lg, "records/yusho")}>
            <div className="t">{tx(lg, W.yuTitle, { from: yf })}</div>
            <div className="m">{top.map(([id, n]) => `${shortName(lg, id)} ${tx(lg, W.times, { n })}`).join(" · ")}</div>
          </a>
          <a className="card" href={href(lg, "records/yokozuna")}>
            <div className="t">{tx(lg, W.ykTitle, { from: rf })}</div>
            <div className="m">{tx(lg, W.ykDesc, { from: rf })}</div>
          </a>
        </div>
      </main>
    </Page>
  );
}

function shortName(lg: Lang, id: string): string {
  const p = data().prof.get(id);
  return p ? namePair(lg, p.name, p.nameJa, p.nameEn) : id;
}

/** 선수별 우승 횟수 (많은 순, 같으면 최근에 우승한 순) / 力士別の優勝回数 */
function topTitles(): [string, number, string][] {
  const m = new Map<string, [number, string]>();
  for (const a of data().yusho) {
    const k = String(a.rikishiId);
    const cur = m.get(k) ?? [0, ""];
    m.set(k, [cur[0] + 1, String(a.bashoId) > cur[1] ? String(a.bashoId) : cur[1]]);
  }
  return [...m.entries()].map(([k, [n, last]]) => [k, n, last] as [string, number, string])
    .sort((a, b) => b[1] - a[1] || b[2].localeCompare(a[2]));
}

// ── 마쿠우치 우승자 / 幕内優勝力士 ────────────────────────────────────
export function yushoMeta(lg: Lang): Meta {
  const from = yushoFrom();
  return { title: tx(lg, W.yuTitle, { from }), description: tx(lg, W.yuDesc, { from }) };
}

export function YushoPage({ lg }: { lg: Lang }) {
  const m = yushoMeta(lg);
  const d = data();
  return (
    <Page lg={lg} path="records/yusho" current="records" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "records")}>{tx(lg, NAV_RECORDS)}</a></p>
        <h1>{m.title}</h1>
        <p className="sub">{m.description}</p>
      </div>
      <main>
        <h2>{tx(lg, W.mostTitles)}</h2>
        <div className="table-scroll"><table className="wide">
          <thead><tr><th>#</th><th>{tx(lg, W.colWho)}</th><th>{tx(lg, W.colTitles)}</th></tr></thead>
          <tbody>{topTitles().map(([id, n], k) => (
            <tr key={id}><td className="num">{k + 1}</td><td><Who lg={lg} id={id} /></td><td className="num"><strong>{tx(lg, W.times, { n })}</strong></td></tr>
          ))}</tbody>
        </table></div>

        <h2>{tx(lg, W.byBasho)}</h2>
        <div className="table-scroll"><table className="wide">
          <thead><tr><th>{tx(lg, W.colBasho)}</th><th>{tx(lg, W.colChamp)}</th><th>{tx(lg, W.colRank)}</th><th>{tx(lg, W.colRecord)}</th></tr></thead>
          <tbody>{d.yusho.map((a) => {
            const h = d.hist.get(`${a.rikishiId}:${a.bashoId}`);
            return (
              <tr key={String(a.bashoId)}>
                <td><a href={href(lg, `banzuke/${a.bashoId}`)}>{basTitle(String(a.bashoId), lg)}</a></td>
                <td><Who lg={lg} id={a.rikishiId} /></td>
                <td>{h ? rankShort(h.rankKind, h.rankNum, h.division, lg) : ""}</td>
                <td className="num">{h ? recTxt(h.wins, h.losses, h.absences, lg) : ""}</td>
              </tr>
            );
          })}</tbody>
        </table></div>
        <div className="note"><p>{tx(lg, W.yuRange, { from: yushoFrom() })}</p></div>
      </main>
    </Page>
  );
}

// ── 요코즈나·오제키 / 横綱・大関 ─────────────────────────────────────
export function yokozunaMeta(lg: Lang): Meta {
  const from = rankFrom();
  return { title: tx(lg, W.ykTitle, { from }), description: tx(lg, W.ykDesc, { from }) };
}

type Holder = { id: string; first: string; last: string; count: number; titles: number };
function holders(kind: "Yokozuna" | "Ozeki"): Holder[] {
  const m = new Map<string, Holder>();
  for (const h of data().histAll) {
    if (h.rankKind !== kind) continue;
    const id = String(h.rikishiId), b = String(h.bashoId);
    const x = m.get(id) ?? { id, first: b, last: b, count: 0, titles: 0 };
    x.count += 1;
    if (b < x.first) x.first = b;
    if (b > x.last) x.last = b;
    m.set(id, x);
  }
  for (const a of data().yusho) { const x = m.get(String(a.rikishiId)); if (x) x.titles += 1; }
  return [...m.values()].sort((a, b) => b.last.localeCompare(a.last) || b.first.localeCompare(a.first));
}

export function YokozunaPage({ lg }: { lg: Lang }) {
  const m = yokozunaMeta(lg);
  const latest = bashoList()[0] ? String(bashoList()[0].id) : "";
  const table = (kind: "Yokozuna" | "Ozeki") => (
    <>
      <h2>{rankName(kind, lg)}</h2>
      <div className="table-scroll"><table className="wide">
        <thead><tr><th>{tx(lg, W.colWho)}</th><th>{tx(lg, W.colFirst)}</th><th>{tx(lg, W.colLast)}</th>
          <th>{tx(lg, W.colCount)}</th><th>{tx(lg, W.colTitles)} ({yushoFrom()}~)</th></tr></thead>
        <tbody>{holders(kind).map((x) => (
          <tr key={x.id}>
            <td><Who lg={lg} id={x.id} />{x.last === latest ? <span className="rec-active"> {tx(lg, W.active)}</span> : null}</td>
            <td>{basTitle(x.first, lg)}</td>
            <td>{basTitle(x.last, lg)}</td>
            <td className="num">{x.count}</td>
            <td className="num">{x.titles ? tx(lg, W.times, { n: x.titles }) : "–"}</td>
          </tr>
        ))}</tbody>
      </table></div>
    </>
  );
  return (
    <Page lg={lg} path="records/yokozuna" current="records" generated={genLine(lg)}>
      <div className="page-head">
        <p className="eyebrow"><a href={href(lg, "records")}>{tx(lg, NAV_RECORDS)}</a></p>
        <h1>{m.title}</h1>
        <p className="sub">{m.description}</p>
      </div>
      <main>
        {table("Yokozuna")}
        {table("Ozeki")}
        <div className="note"><p>{tx(lg, W.ykRange, { from: rankFrom(), yfrom: yushoFrom() })}</p></div>
      </main>
    </Page>
  );
}

