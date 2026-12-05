/**
 * 대회 일정 · 역대 기록 (우승자 · 요코즈나·오제키) — 검색으로 많이 찾는 '목록' 페이지들.
 * 本場所日程・歴代記録（優勝力士・横綱大関）— 検索でよく探される「一覧」ページ。
 *
 *   /{lang}/schedule/           대회 일정 (src/content/schedule.json — 일본스모협회 연간 일정)
 *   /{lang}/records/            역대 기록 (아래 두 페이지로 가는 길)
 *   /{lang}/records/yusho/      마쿠우치 우승자 — 자료: rikishi/awards + content/yusho-history.json (Sumo-API 에서 모은 과거 우승)
 *   /{lang}/records/yokozuna/   요코즈나·오제키 — 자료: rikishi/history + content/yusho-history.json (1958년~)
 *
 * 글자는 이 파일 안에 9개 언어로 함께 둔다 (이 페이지들만 쓰는 글이라 i18n.json 을 키우지 않으려고).
 * 文言はこのファイル内に9言語でまとめて置く（これらのページだけで使うため i18n.json を大きくしない）。
 */
import type { ReactNode } from "react";
import schedule from "../../content/schedule.json";
import past from "../../content/yusho-history.json";
import { Api, type RikishiHistoryDto, type RikishiProfileDto } from "../../lib/api";
import { bashoTitle, namePair, nameSub, rankName, rankShort, recTxt, venueText } from "../../lib/format";
import { HTML_LANG, nameLang, t, type Lang } from "../../lib/i18n";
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
  yuRange: { ko: "우승 기록은 우승 제도가 시작된 {first}부터 모두 들어 있습니다. 1959년 9월까지는 Wikipedia 'List of sumo top division champions', 그 뒤는 Sumo-API 자료입니다. 1926년까지는 도쿄 대회만 셉니다(오사카 대회 제외). 2011년 3월 대회는 열리지 않았습니다.", ja: "優勝の記録は優勝制度が始まった{first}からすべて収録しています。1959年9月までは Wikipedia「List of sumo top division champions」、それ以降は Sumo-API のデータです。1926年までは東京場所のみ数えています（大阪場所を除く）。2011年3月場所は開催されませんでした。", en: "Every title since the championship began with the {first} is included. Up to September 1959 the data comes from Wikipedia's 'List of sumo top division champions', after that from Sumo-API. Until 1926 only the Tokyo tournaments count (Osaka excluded). The March 2011 tournament was not held.", fr: "Tous les titres depuis la création du championnat ({first}) sont inclus. Jusqu'en septembre 1959, les données viennent de la 'List of sumo top division champions' de Wikipédia, ensuite de Sumo-API. Jusqu'en 1926, seuls les tournois de Tokyo comptent. Le tournoi de mars 2011 n'a pas eu lieu.", es: "Se incluyen todos los títulos desde el inicio del campeonato ({first}). Hasta septiembre de 1959 los datos vienen de la 'List of sumo top division champions' de Wikipedia; después, de Sumo-API. Hasta 1926 solo cuentan los torneos de Tokio. El torneo de marzo de 2011 no se celebró.", de: "Alle Titel seit Beginn der Meisterschaft ({first}) sind enthalten. Bis September 1959 stammen die Daten aus Wikipedias 'List of sumo top division champions', danach von Sumo-API. Bis 1926 zählen nur die Turniere in Tokio. Das Turnier im März 2011 fand nicht statt.", zh: "收录自优胜制度开始的{first}以来的全部优胜。1959年9月以前的数据来自维基百科 'List of sumo top division champions'，之后来自 Sumo-API。1926年以前只计东京场所（不含大阪场所）。2011年3月场所停办。", mn: "Аваргын журам эхэлсэн {first}-ээс хойшх бүх түрүү орсон. 1959 оны 9-р сар хүртэлх мэдээлэл Wikipedia-гийн 'List of sumo top division champions'-аас, түүнээс хойш Sumo-API-аас. 1926 он хүртэл зөвхөн Токиогийн тэмцээнийг тоолно. 2011 оны 3-р сарын тэмцээн болоогүй.", uk: "Усі перемоги з початку чемпіонату ({first}) враховано. До вересня 1959 року дані з 'List of sumo top division champions' у Вікіпедії, далі — з Sumo-API. До 1926 року враховано лише токійські турніри. Березневий турнір 2011 року не проводився." },

  ykTitle: { ko: "역대 요코즈나·오제키 ({from}~)", ja: "歴代横綱・大関（{from}〜）", en: "Yokozuna and Ozeki ({from}–)", fr: "Yokozuna et ozeki ({from}–)", es: "Yokozuna y ozeki ({from}–)", de: "Yokozuna und Ozeki ({from}–)", zh: "历代横纲・大关（{from}–）", mn: "Ёкозүна ба озеки ({from}–)", uk: "Йокодзуна та одзекі ({from}–)" },
  ykDesc: { ko: "{from}년 이후 반즈케에 오른 요코즈나·오제키 전원 — 그 지위의 첫 대회, 마지막 대회, 대회 수, 우승 횟수.", ja: "{from}年以降に番付に載った横綱・大関の全員 — その地位の最初と最後の場所、場所数、優勝回数。", en: "Every yokozuna and ozeki on the banzuke since {from}: first and last tournament at the rank, number of tournaments and titles.", fr: "Tous les yokozuna et ozeki inscrits au banzuke depuis {from} : premier et dernier tournoi au rang, nombre de tournois et de titres.", es: "Todos los yokozuna y ozeki del banzuke desde {from}: primer y último torneo en el rango, número de torneos y títulos.", de: "Alle Yokozuna und Ozeki im Banzuke seit {from}: erstes und letztes Turnier im Rang, Zahl der Turniere und Titel.", zh: "{from}年以来登上番付的全部横纲、大关——该地位的首个与最后场所、场所数、优胜次数。", mn: "{from} оноос хойш банзукэд орсон бүх ёкозүна, озеки — тухайн зэрэгт анх ба сүүлд оролцсон тэмцээн, тэмцээний тоо, түрүү.", uk: "Усі йокодзуна та одзекі в банзуке з {from} року: перший і останній турнір у ранзі, кількість турнірів і перемог." },
  colFirst: { ko: "첫 대회", ja: "最初の場所", en: "First", fr: "Premier", es: "Primero", de: "Erstes", zh: "首个场所", mn: "Эхний", uk: "Перший" },
  colLast: { ko: "마지막 대회", ja: "最後の場所", en: "Last", fr: "Dernier", es: "Último", de: "Letztes", zh: "最后场所", mn: "Сүүлийн", uk: "Останній" },
  colCount: { ko: "대회 수", ja: "場所数", en: "Basho", fr: "Tournois", es: "Torneos", de: "Turniere", zh: "场所数", mn: "Тэмцээн", uk: "Турніри" },
  active: { ko: "현역", ja: "現役", en: "Active", fr: "En activité", es: "En activo", de: "Aktiv", zh: "现役", mn: "Идэвхтэй", uk: "Активний" },
  ykRange: { ko: "지위 기록은 {first}부터 있습니다. 그 전에 이미 그 지위였던 선수는 첫 대회가 {first}로 나옵니다. 우승 횟수는 {yfirst} 이후만 셉니다.", ja: "地位の記録は{first}からです。それ以前からその地位だった力士は、最初の場所が{first}と表示されます。優勝回数は{yfirst}以降のみ数えています。", en: "Rank records start with the {first}; anyone already at the rank before then shows it as the first tournament. Titles are counted from the {yfirst} only.", fr: "Les rangs sont enregistrés depuis le {first} ; un lutteur déjà à ce rang auparavant l'a comme premier tournoi. Les titres ne sont comptés qu'à partir du {yfirst}.", es: "Los rangos se registran desde el {first}; quien ya tenía el rango antes lo tiene como primer torneo. Los títulos solo se cuentan desde el {yfirst}.", de: "Ränge sind ab dem {first} erfasst; wer den Rang schon vorher hatte, hat es als erstes Turnier. Titel werden erst ab dem {yfirst} gezählt.", zh: "地位纪录自{first}起；此前已在该地位的力士，首个场所显示为{first}。优胜次数仅计{yfirst}以后。", mn: "Зэргийн бүртгэл {first}-ээс эхэлнэ; түүнээс өмнө тухайн зэрэгтэй байсан бөхийн эхний тэмцээн {first} гэж харагдана. Түрүүг зөвхөн {yfirst}-ээс тоолно.", uk: "Ранги записано з турніру {first}; хто мав ранг раніше, має його першим турніром. Перемоги враховано лише з турніру {yfirst}." },
} satisfies Record<string, L9>;

// ── 자료 / データ ─────────────────────────────────────────────────────
type Sched = { id: string; start: string; end: string; banzuke: string; venue: string };
const SCHED = (schedule as { basho: Sched[] }).basho;
const YEARS = [...new Set(SCHED.map((b) => b.id.slice(0, 4)))];

/** 우승 한 줄 / 優勝一行 */
type Win = { bashoId: string; rikishiId: string; kind: string; num: unknown; division: string; w: unknown; l: unknown; a: unknown };
type PastName = { en: string; ja: string; ko: string };
type Past = {
  yusho: { b: string; r: number | string; rank: string; w: number; l: number; a: number }[];
  holders: { r: number; kind: string; first: string; last: string; n: number }[];
  names: Record<string, PastName>;
};
const PAST = past as Past;

let cache: { prof: Map<string, RikishiProfileDto>; histAll: RikishiHistoryDto[]; wins: Win[] } | null = null;
function data() {
  if (cache) return cache;
  const prof = new Map(Api.findProfiles().map((p) => [String(p.id), p] as [string, RikishiProfileDto]));
  const histAll = Api.findAllHistory();
  const hist = new Map(histAll.map((h) => [`${h.rikishiId}:${h.bashoId}`, h] as [string, RikishiHistoryDto]));
  // DB 의 우승 (최근) + 모아 둔 과거 우승 — 같은 대회는 DB 쪽을 쓴다 / DB の優勝（最近）＋過去の優勝 — 同じ場所は DB 側
  const wins: Win[] = Api.findAllAwards().filter((a) => a.award === "yusho" && a.division === "Makuuchi").map((a) => {
    const h = hist.get(`${a.rikishiId}:${a.bashoId}`);
    return { bashoId: String(a.bashoId), rikishiId: String(a.rikishiId), kind: String(h?.rankKind ?? ""), num: h?.rankNum,
      division: String(h?.division ?? "Makuuchi"), w: h?.wins, l: h?.losses, a: h?.absences };
  });
  const seen = new Set(wins.map((x) => x.bashoId));
  for (const y of PAST.yusho) {
    if (seen.has(y.b)) continue;
    const [kind, num] = y.rank.split(" ");
    wins.push({ bashoId: y.b, rikishiId: String(y.r), kind, num: Number(num), division: "Makuuchi", w: y.w, l: y.l, a: y.a });
  }
  wins.sort((a, b) => b.bashoId.localeCompare(a.bashoId));
  cache = { prof, histAll, wins };
  return cache;
}
/** 선수별 마쿠우치 우승 횟수 (1909년~ 모은 것 전부) — 헤야 페이지도 쓴다 / 力士別の幕内優勝回数 */
export function yushoCounts(): Map<string, number> {
  const m = new Map<string, number>();
  for (const w of data().wins) m.set(w.rikishiId, (m.get(w.rikishiId) ?? 0) + 1);
  return m;
}
const firstWin = () => { const y = data().wins; return y.length ? y[y.length - 1].bashoId : ""; };
const firstRank = () => {
  let m = data().histAll.reduce((m, h) => (String(h.bashoId) < m ? String(h.bashoId) : m), "999999");
  for (const h of PAST.holders) if (h.first < m) m = h.first;
  return m;
};
const yushoFrom = () => firstWin().slice(0, 4);
const rankFrom = () => firstRank().slice(0, 4);

function basTitle(id: string, lg: Lang): string {
  const b = bashoList().find((x) => String(x.id) === id);
  return bashoTitle(b?.name, b?.nameJa, id, lg);
}
const hasBanzuke = (id: string) => bashoList().some((x) => String(x.id) === id);

/** 선수 이름 (+ 작은 한자) — 선수 페이지가 있으면 링크 / 力士名（＋小さな漢字）— 力士ページがあればリンク */
function Who({ lg, id }: { lg: Lang; id: unknown }): ReactNode {
  const p = data().prof.get(String(id));
  const old = PAST.names[String(id)];
  if (!p && !old) return <span>#{String(id)}</span>;
  // 같은 시코나가 여러 대(代)면 표에 적은 이름을 쓴다 / 同じ四股名が複数代あるときは表の名前を使う
  const gen = !!old && /[（(]/.test(old.ja);
  const ko = gen ? old.ko : p?.name ?? old?.ko, en = old?.en ?? p?.nameEn;
  const jaFull = p?.nameJa || old?.ja || "";
  const ja = nameLang(lg) === "ja" ? jaFull : jaFull.replace(/（.*?）/g, "");
  const main = namePair(lg, ko, ja, en);
  const sub = nameSub(lg, ja, main);
  const link = p ? rikishiHref(lg, id) : null;
  const name = link ? <a href={link}>{main}</a> : main;
  return <>{name}{sub && !main.includes(sub) ? <span className="rec-sub"> {sub}</span> : null}</>;
}

/** 날짜 '1월 10일 (일)' — 그 언어의 달력 표기로 / その言語の暦表記で */
export function dateTxt(iso: string, lg: Lang): string {
  const d = new Date(`${iso}T00:00:00Z`);
  return new Intl.DateTimeFormat(HTML_LANG[lg], { month: "short", day: "numeric", weekday: "short", timeZone: "UTC" }).format(d);
}

// ── 대회 일정 / 本場所日程 ─────────────────────────────────────────────
export function scheduleMeta(lg: Lang): Meta {
  const y1 = YEARS[0], y2 = YEARS[YEARS.length - 1];
  return { title: tx(lg, W.schTitle, { y1, y2 }), description: tx(lg, W.schDesc, { y1, y2 }), image: "og/schedule.png" };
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
  return { title: tx(lg, W.recTitle), description: tx(lg, W.recDesc), image: "og/yusho.png" };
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
  const p = data().prof.get(id), old = PAST.names[id];
  if (!p && !old) return id;
  return namePair(lg, old?.ko ?? p?.name, lg === "ko" ? "" : p?.nameJa || old?.ja, old?.en ?? p?.nameEn);
}

/** 선수별 우승 횟수 (많은 순, 같으면 최근에 우승한 순) / 力士別の優勝回数 */
function topTitles(): [string, number, string][] {
  const m = new Map<string, [number, string]>();
  for (const a of data().wins) {
    const k = a.rikishiId;
    const cur = m.get(k) ?? [0, ""];
    m.set(k, [cur[0] + 1, String(a.bashoId) > cur[1] ? String(a.bashoId) : cur[1]]);
  }
  return [...m.entries()].map(([k, [n, last]]) => [k, n, last] as [string, number, string])
    .sort((a, b) => b[1] - a[1] || b[2].localeCompare(a[2]));
}

// ── 마쿠우치 우승자 / 幕内優勝力士 ────────────────────────────────────
export function yushoMeta(lg: Lang): Meta {
  const from = yushoFrom();
  return { title: tx(lg, W.yuTitle, { from }), description: tx(lg, W.yuDesc, { from }), image: "og/yusho.png" };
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
          <tbody>{d.wins.map((a) => (
            <tr key={a.bashoId}>
              <td>{hasBanzuke(a.bashoId) ? <a href={href(lg, `banzuke/${a.bashoId}`)}>{basTitle(a.bashoId, lg)}</a> : basTitle(a.bashoId, lg)}</td>
              <td><Who lg={lg} id={a.rikishiId} /></td>
              <td>{a.kind ? rankShort(a.kind, a.num, a.division, lg) : ""}</td>
              <td className="num">{a.w != null ? recTxt(a.w, a.l, a.a, lg) : ""}</td>
            </tr>
          ))}</tbody>
        </table></div>
        <div className="note"><p>{tx(lg, W.yuRange, { first: basTitle(firstWin(), lg) })}</p></div>
      </main>
    </Page>
  );
}

// ── 요코즈나·오제키 / 横綱・大関 ─────────────────────────────────────
export function yokozunaMeta(lg: Lang): Meta {
  const from = rankFrom();
  return { title: tx(lg, W.ykTitle, { from }), description: tx(lg, W.ykDesc, { from }), image: "og/yokozuna.png" };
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
  for (const p of PAST.holders) {
    if (p.kind !== kind) continue;
    const id = String(p.r);
    const x = m.get(id) ?? { id, first: p.first, last: p.last, count: 0, titles: 0 };
    x.count += p.n;
    if (p.first < x.first) x.first = p.first;
    if (p.last > x.last) x.last = p.last;
    m.set(id, x);
  }
  for (const a of data().wins) { const x = m.get(a.rikishiId); if (x) x.titles += 1; }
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
        <div className="note"><p>{tx(lg, W.ykRange, { first: basTitle(firstRank(), lg), yfirst: basTitle(firstWin(), lg) })}</p></div>
      </main>
    </Page>
  );
}

