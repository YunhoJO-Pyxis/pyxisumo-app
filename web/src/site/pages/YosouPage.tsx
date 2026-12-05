/**
 * 반즈케 예측 — 예상 지위, 근거·확신도, 발표 뒤에는 실제와의 차이, 헤야별 보기, 적중률.
 * 番付予想 — 予想地位、根拠・確信度、発表後は実際との差、部屋別表示、的中率。
 * 파이썬판 build_yosou 를 옮긴 것. / Python 版 build_yosou を移したもの。
 */
import type { ReactNode } from "react";
import { Api } from "../../lib/api";
import {
  basisName, bashoLabel, bashoTitle, divName, moveTxt, nameSub, rankDisplay, rankKanji, rankShort, rankText, sideName, withJa,
} from "../../lib/format";
import { DIV_NAMES, nameOf, pick, t, tx, type Lang } from "../../lib/i18n";
import { fromRates, TOP, type Cond, type PromoTable } from "../../lib/promo";
import { rankValue, slotLadder, type RankKey } from "../../lib/ranks";
import { genLine } from "../../lib/site";
import { comma, f, fixed, i, pct, pyRound } from "../../lib/util";
import { Page, type Meta } from "../Chrome";
import { DIV_ANCHOR, DivisionJump, RecordHtml, RikishiLink } from "../parts";

type L9 = Record<Lang, string>;
const fill9 = (o: L9, lg: Lang, v: Record<string, string | number>) =>
  (o[lg] ?? o.en).replace(/\{(\w+)\}/g, (m, k) => (k in v ? String(v[k]) : m));
/** 발표 뒤 — 검색·공유에 보이는 제목을 '답 맞추기' 로 / 発表後 — 検索・共有で見えるタイトルを「答え合わせ」に */
const RES_TITLE: L9 = {
  ko: "{basho} 예상 반즈케 결과 — 실제와 비교", ja: "{basho} 予想番付の答え合わせ", en: "{basho} banzuke prediction vs. actual",
  fr: "Prévision du banzuke {basho} : résultat", es: "Predicción del banzuke {basho}: resultado", de: "Banzuke-Prognose {basho}: Ergebnis",
  zh: "{basho} 预测番付对答案", mn: "{basho} банзукэ таамаглал ба бодит дүн", uk: "Прогноз банзуке {basho}: результат",
};
const RES_DESC: L9 = {
  ko: "세키토리 {n}명 중 {exact} 정확히 적중, {w1} 한 매 이내. 예상 지위와 실제 반즈케를 선수별로 비교합니다.",
  ja: "関取{n}人のうち{exact}がぴたり的中、{w1}が1枚以内。予想の地位と実際の番付を力士ごとに比べます。",
  en: "{exact} of {n} sekitori predicted exactly, {w1} within one rank. Predicted and actual banzuke compared rikishi by rikishi.",
  fr: "{exact} des {n} sekitori prévus exactement, {w1} à un rang près. Prévision et banzuke réel comparés lutteur par lutteur.",
  es: "{exact} de {n} sekitori acertados exactamente, {w1} a un rango. Predicción y banzuke real comparados luchador por luchador.",
  de: "{exact} von {n} Sekitori exakt getroffen, {w1} innerhalb eines Rangs. Prognose und tatsächliches Banzuke je Ringer verglichen.",
  zh: "关取{n}人中{exact}完全命中，{w1}在1枚以内。逐个力士对比预测地位与实际番付。",
  mn: "{n} секитори-оос {exact} яг таарсан, {w1} нэг зэрэг дотор. Таамаглал ба бодит банзукэг бөх бүрээр харьцуулна.",
  uk: "{exact} з {n} секіторі вгадано точно, {w1} — у межах одного рангу. Прогноз і справжнє банзуке по кожному борцю.",
};

export function meta(lg: Lang): Meta {
  const run = Api.findLatest();
  if (!run) return { title: t("예상 반즈케", lg) };
  // '2027年初場所' — '初場所 予想番付' 로 검색된다 / 「初場所 予想番付」で検索される
  const full = bashoTitle(null, null, run.targetBashoId, lg);
  // 실제 반즈케가 나와 채점이 끝났으면 (이 예측의 판으로) / 実際の番付が出て採点済みなら
  const ev = Api.findAccuracyHistory().filter((a) => a.targetBashoId === run.targetBashoId)
    .sort((a, b) => Number(b.modelVersion === run.modelVersion) - Number(a.modelVersion === run.modelVersion)
      || String(b.evaluatedOn ?? "").localeCompare(String(a.evaluatedOn ?? "")))[0];
  if (ev && ev.gradedCount) {
    const v = { basho: full, n: i(ev.gradedCount), exact: pct(f(ev.exactRate), 1), w1: pct(f(ev.within1Rate), 1) };
    return { title: fill9(RES_TITLE, lg, v), description: fill9(RES_DESC, lg, v), image: "og/yosou.png" };
  }
  return {
    title: t("{basho} 예상 반즈케", lg, { basho: full }),
    description: t("{basho} 반즈케 예측과 과거 적중률", lg, { basho: full }),
    image: "og/yosou.png",
  };
}

/** '5승이면 유력 81% · 6승이면 확실 100%' */
function promoText(cond: Cond[], lg: Lang): string {
  return cond.map(([w, r, level]) => {
    const p = pct(r, 0);
    if (w >= 7) return t(level === "sure" ? "전승이면 확실 {p}" : "전승이면 유력 {p}", lg, { p });
    return t(level === "sure" ? "{w}승이면 확실 {p}" : "{w}승이면 유력 {p}", lg, { w, p });
  }).join(" · ");
}

/** 마쿠시타 구분선 아래 요약표 — 매수 | 조건 | 동 | 서 (접어 둔다) */
function PromoSummary({ lg, promo, who, source, published }: {
  lg: Lang; promo: PromoTable; who: Map<string, ReactNode[]>; source: string; published: boolean;
}) {
  const rows: ReactNode[] = [];
  const join = (xs: ReactNode[] | undefined) => {
    if (!xs || !xs.length) return "—";
    const out: ReactNode[] = [];
    xs.forEach((x, k) => { if (k) out.push(" · "); out.push(x); });
    return out;
  };
  for (let num = 1; num <= TOP; num++) {
    const cond = promo.condition(num);
    if (!cond.length) continue;
    rows.push(
      <tr key={num}>
        <td className="num">{t("{n}매목", lg, { n: num })}</td>
        <td className="cond">{promoText(cond, lg)}</td>
        <td>{join(who.get(`${num}|E`))}</td>
        <td>{join(who.get(`${num}|W`))}</td>
      </tr>,
    );
  }
  if (!rows.length) return null;
  const lo = `${parseInt(source.slice(0, 4), 10) - 10}${source.slice(4)}`;
  const basis = published ? t("실제 발표된 지위 기준입니다.", lg)
    : t("예상 지위 기준입니다 (반즈케가 발표되면 실제 지위로 바뀝니다).", lg);
  const note = t("{a}~{b} 실제 반즈케에서, 같은 매수에서 같은 승수(휴장 없이)를 올린 선수가 다음 대회에 실제로 쥬료에 오른 비율입니다. 50% 이상을 '유력', 90% 이상을 '확실'로 적었습니다. 쥬료에서 몇 자리가 비느냐에 따라 달라지므로 보장은 아닙니다.",
    lg, { a: bashoLabel(lo, lg), b: bashoLabel(source, lg) });
  return (
    <details className="yz-promo-sum" data-division="Makushita">
      <summary>
        <span className="t">{t("다음 바쇼 쥬료 승진 조건", lg)}</span>
        <span className="more"><span className="o">{t("자세히 보기", lg)}</span><span className="c">{t("접기", lg)}</span></span>
      </summary>
      <p className="bz-note">{note} {basis}</p>
      <div className="table-scroll"><table>
        <thead><tr><th>{t("매수", lg)}</th><th>{t("조건", lg)}</th><th>{sideName("E", lg)}</th><th>{sideName("W", lg)}</th></tr></thead>
        <tbody>{rows}</tbody>
      </table></div>
    </details>
  );
}

type Tally = { n: number; exact: number; within1: number; err: number };
const newTally = (): Tally => ({ n: 0, exact: 0, within1: 0, err: 0 });

/** 확신도 막대 / 確信度バー */
function Conf({ pctW }: { pctW: number }) {
  return (
    <span className="conf-bar"><i style={{ width: `${pctW}%` }}></i></span>
  );
}

export default function YosouPage({ lg }: { lg: Lang }) {
  const run = Api.findLatest();          // 가장 최근 예측 (없으면 null) / 最新の予想（なければ null）
  const acc = Api.findAccuracyHistory(); // 지난 예측의 적중률 / 過去の予想の的中率

  if (!run) {
    return (
      <Page lg={lg} path="yosou" current="yosou" generated={genLine(lg)}>
        <div className="page-head">
          <p className="eyebrow">{t("예상 반즈케", lg)}</p>
          <h1>{t("아직 예측이 없습니다", lg)}</h1>
          <p className="sub">{t("대회가 끝난 다음 날 예측을 만들 수 있습니다.", lg)}</p>
        </div>
        <main><div className="note">
          <p><strong>{t("예측은 언제 만드나요?", lg)}</strong>{" "}
            {t("대회 마지막 날(千秋楽) 다음 날부터 다음 반즈케 발표일까지 약 4주간이 예측을 게시할 수 있는 기간입니다.", lg)}</p>
        </div></main>
      </Page>
    );
  }

  const { id: runId, targetBashoId: target, sourceBashoId: source, modelVersion: model, createdOn: created } = run;
  const src = String(source ?? "");

  // 지난 몇 년 반즈케로 배웠는가 / 過去何年の番付で学んだか
  let learned = "";
  let pj: Record<string, unknown> = {};
  try { pj = run.params ? JSON.parse(String(run.params)) : {}; } catch { pj = {}; }
  const hist = pj && typeof pj === "object" ? (pj.history as Record<string, unknown> | undefined) : undefined;
  // 파이썬 all(span or [""]) — 비어 있으면 거짓 / Python の all(span or [""]) — 空なら偽
  const spanOk = (x: unknown) => Array.isArray(x) && x.length > 0 && x.every(Boolean);
  if (hist && typeof hist === "object" && hist.n_pairs && spanOk(hist.span)) {
    const sp = (hist.span as string[]) ?? ["", ""];
    learned = t("{a}~{b}의 실제 반즈케 변화 {n}회(연인원 {m}명)를 학습해 계산했습니다.", lg,
      { a: bashoLabel(sp[0], lg), b: bashoLabel(sp[1], lg), n: i(hist.n_pairs), m: comma(i(hist.n_moves)) });
  }
  const low = pj && typeof pj === "object" ? (pj.lower as Record<string, unknown> | undefined) : undefined;
  if (low && typeof low === "object" && low.n_pairs && spanOk(low.span)) {
    const sp = (low.span as string[]) ?? ["", ""];
    learned += " " + t("마쿠시타 아래는 {a}~{b}의 실제 반즈케 변화 {n}회(연인원 {m}명)를 따로 학습했습니다.", lg,
      { a: bashoLabel(sp[0], lg), b: bashoLabel(sp[1], lg), n: i(low.n_pairs), m: comma(i(low.n_moves)) });
  }

  const rows = Api.findEntries(String(runId));
  // 실제 반즈케가 발표되었나 (실제 지위가 하나라도 있으면) / 実際の番付が発表されたか
  const published = rows.some((r) => !!r.actKind);

  // 쥬료 승진 조건 / 十両昇進の条件
  let promo: PromoTable;
  try {
    const lo = `${parseInt(src.slice(0, 4), 10) - 10}${src.slice(4)}`;
    promo = fromRates(Api.findPromoRates(lo, src));
  } catch {
    promo = fromRates([]);
  }
  const promoWho = new Map<string, ReactNode[]>();

  // 차이는 예측 엔진과 같은 자(칸 사다리)로 잰다 / 差は予想エンジンと同じ物差し（マスの梯子）で測る
  let ladder = new Map<string, number>();
  if (published) {
    const ranks: RankKey[] = [];
    for (const r of rows) {
      ranks.push({ division: String(r.division), kind: String(r.rankKind), num: i(r.rankNum, 1), side: String(r.side) });
      if (r.actKind) ranks.push({ division: String(r.actDivision), kind: String(r.actKind), num: i(r.actNum, 1), side: String(r.actSide) });
    }
    ladder = slotLadder(ranks);
  }
  const slot = (div: unknown, kind: unknown, num: unknown, side: unknown) =>
    ladder.get(`${div}|${kind}|${i(num, 1)}|${side}`) ?? null;

  const tally = newTally();
  const byDiv = new Map<string, Tally>();
  const slots = new Map<string, { E: ReactNode[]; W: ReactNode[] }>();
  const order: [string, string, number][] = [];
  const heyaRows = new Map<string, ReactNode[]>();
  const heyaName = new Map<string, string>();

  rows.forEach((r, idx) => {
    const { predRankValue: prv, division, rankKind: kind, rankNum: num, side, confidence: conf, basis,
      rikishiId: rid, name, nameJa, nameEn, heya, heyaJa, heyaEn, wins: w, losses: l, absences: a,
      prevKind: pkind, prevNum: pnum, prevSide: pside, prevDivision: pdiv,
      actKind: akind, actNum: anum, actSide: aside, actDivision: adiv, heyaSlug } = r;
    const c = f(conf);
    const wside = String(side) === "W";

    let actHtml: ReactNode = null;
    let actCell: ReactNode = null;
    if (published) {
      if (akind) {
        const p = slot(division, kind, num, side);
        const aa = slot(adiv, akind, anum, aside);
        const diff = p !== null && aa !== null ? p - aa : null;
        const [txt, cls] = moveTxt(diff, lg);
        if (diff !== null) {
          const grp = ["Makuuchi", "Juryo"].includes(String(division)) ? "Sekitori" : String(division);
          const targets: Tally[] = grp === "Sekitori" ? [tally] : [];
          if (!byDiv.has(grp)) byDiv.set(grp, newTally());
          targets.push(byDiv.get(grp)!);
          for (const tl of targets) {
            tl.n += 1;
            tl.err += Math.abs(diff) / 2;
            if (diff === 0) tl.exact += 1;
            if (Math.abs(diff) / 2 <= 1) tl.within1 += 1;
          }
        }
        const at = rankText(akind, anum, aside, adiv, lg);
        actCell = <>{at} <span className={cls}>{txt}</span></>;
        actHtml = (
          <div className="yz-line yz-act"><span className="bt-day">{t("실제", lg)}</span>
            <span>{at}</span><span className={cls}>{txt}</span></div>
        );
      } else {
        actHtml = (
          <div className="yz-line yz-act"><span className="bt-day">{t("실제", lg)}</span>
            <span className="yz-none">{t("명단 없음", lg)}</span></div>
        );
        actCell = <span className="yz-none">{t("명단 없음", lg)}</span>;
      }
    }

    const disp = pick(lg, name, nameJa, nameEn);
    const sub = nameSub(lg, nameJa, disp);
    const hyMain = pick(lg, heya, heyaJa, heyaEn);
    const hy = withJa(hyMain, nameSub(lg, heyaJa, hyMain));
    const prev = pkind ? rankShort(pkind, pnum, pdiv, lg) : "";
    const basisTxt = basisName(basis, lg);
    const pctW = Math.max(4, Math.min(100, pyRound(c * 100)));

    let pnum_ = 0;
    let pside_ = "";
    if (published) {
      pnum_ = String(adiv ?? "") === "Makushita" ? i(anum, 0) : 0;
      pside_ = String(aside ?? "");
    } else {
      pnum_ = String(division) === "Makushita" ? i(num, 0) : 0;
      pside_ = String(side);
    }
    const cond = pnum_ ? promo.condition(pnum_) : [];
    const ptxt = promoText(cond, lg);
    if (ptxt) {
      const k = `${pnum_}|${pside_}`;
      const arr = promoWho.get(k) ?? [];
      arr.push(<RikishiLink key={`${idx}`} lg={lg} id={rid}>{disp}</RikishiLink>);
      promoWho.set(k, arr);
    }

    const cell = (
      <div className="yz-one" key={idx}>
        <div className="bz-name"><RikishiLink lg={lg} id={rid}>{disp}</RikishiLink></div>
        {sub ? <div className="bz-ja">{sub}</div> : null}
        {hy ? <div className="bz-heya">{hy}</div> : null}
        <div className="yz-line"><span className="bt-day">{t("직전", lg)}</span><span>{prev || "—"}</span>
          <RecordHtml lg={lg} w={w} l={l} a={a} /></div>
        <div className="yz-line yz-why">
          <span className="conf" title={t("확신도", lg)}><Conf pctW={pctW} /><span>{pct(c, 0)}</span></span>
          {basisTxt ? <span className="yz-basis">{basisTxt}</span> : null}
        </div>
        {ptxt ? <div className="yz-line yz-promo"><span className="bt-day">{t("쥬료 승진", lg)}</span><span>{ptxt}</span></div> : null}
        {actHtml}
      </div>
    );

    // 헤야별 표의 한 줄 / 部屋別表の一行
    const hslug = String(heyaSlug ?? "");
    if (hslug) {
      heyaName.set(hslug, pick(lg, heya, heyaJa, heyaEn) || hslug);
      const pv = i(prv);
      const prevV = pkind ? rankValue(String(pdiv), String(pkind), i(pnum, 1), String(pside)) : null;
      const mv = prevV === null ? "" : pv < prevV ? <span className="move-up">▲</span>
        : pv > prevV ? <span className="move-down">▼</span> : "=";
      const list = heyaRows.get(hslug) ?? [];
      list.push(
        <tr key={idx}>
          <td className="rk">{rankText(kind, num, side, division, lg)}
            {ptxt ? <span className="sub yz-promo">{t("쥬료 승진", lg)}: {ptxt}</span> : null}</td>
          <td><RikishiLink lg={lg} id={rid}>{disp}</RikishiLink>{sub ? <span className="sub">{sub}</span> : null}</td>
          <td>{prev || "—"} <RecordHtml lg={lg} w={w} l={l} a={a} /></td>
          <td className="num">{mv}</td>
          <td><span className="conf"><Conf pctW={pctW} /><span>{pct(c, 0)}</span></span>
            {basisTxt ? <span className="sub">{basisTxt}</span> : null}</td>
          {published ? <td>{actCell}</td> : null}
        </tr>,
      );
      heyaRows.set(hslug, list);
    }

    const key = `${division}|${kind}|${i(num, 1)}`;
    if (!slots.has(key)) {
      slots.set(key, { E: [], W: [] });
      order.push([String(division), String(kind), i(num, 1)]);
    }
    slots.get(key)![wside ? "W" : "E"].push(cell);
  });

  const sideCell = (cells: ReactNode[], side: "E" | "W") => {
    const cls = "bz-side" + (side === "W" ? " w" : "");
    const label = side === "E" ? "東" : "西";
    if (!cells.length) return <div className={cls + " empty"} data-side={label}></div>;
    return <div className={cls} data-side={label}>{cells}</div>;
  };

  const grid: ReactNode[] = [];
  const seenDiv = new Set<string>();
  for (const [div, kind, num] of order) {
    if (!seenDiv.has(div)) {
      seenDiv.add(div);
      const head = divName(div, lg);
      const kanji = nameSub(lg, nameOf(DIV_NAMES, div, "ja"), head);
      grid.push(
        <div className="div-break" id={DIV_ANCHOR[div] ?? div.toLowerCase()} data-division={div} key={`d-${div}`}>
          {head}{kanji ? ` · ${kanji}` : ""}
        </div>,
      );
      if (div === "Makushita" && promoWho.size) {
        grid.push(<PromoSummary key="promo" lg={lg} promo={promo} who={promoWho} source={src} published={published} />);
      }
    }
    const [head, numtxt] = rankDisplay(kind, num, div, lg);
    const kanji = nameSub(lg, rankKanji(kind, div), head);
    const rkCls = "rk-" + (kind !== "Numbered" ? kind.toLowerCase() : div.toLowerCase());
    const s = slots.get(`${div}|${kind}|${num}`)!;
    grid.push(
      <div className="bz-row" data-division={div} key={`${div}|${kind}|${num}`}>
        {sideCell(s.E, "E")}
        <div className={`bz-rank ${rkCls}`}><span className="k">{head}</span>
          <span className="n">{kanji}{numtxt ? " " + numtxt : ""}</span></div>
        {sideCell(s.W, "W")}
      </div>,
    );
  }

  // 발표 여부에 따라 머리글과 안내가 달라진다 / 発表の有無で見出しと案内が変わる
  let compare: ReactNode;
  if (published && tally.n) {
    const n = tally.n;
    compare = (
      <div className="note ok">
        <p><strong>{t("실제 반즈케가 발표되었습니다.", lg)}</strong>{" "}
          {t("'실제 지위'는 발표된 반즈케입니다. '차이'는", lg)}{" "}
          <span className="move-up">{t("▲ 실제가 예측보다 위", lg)}</span>{t("(=예측이 낮게 봤다)", lg)} ·{" "}
          <span className="move-down">{t("▼ 실제가 예측보다 아래", lg)}</span>{t("(=예측이 높게 봤다) 입니다.", lg)}</p>
        <p style={{ marginTop: ".5rem" }}>
          {t("대상 {n}명 중", lg, { n })} <strong>{t("적중 {n}명", lg, { n: tally.exact })}</strong>{" "}
          ({pct(tally.exact / n, 1)}) · <strong>{t("±1매 이내 {n}명", lg, { n: tally.within1 })}</strong>{" "}
          ({pct(tally.within1 / n, 1)}) · {t("평균 오차 {v}매", lg, { v: fixed(tally.err / n, 2) })}
        </p>
      </div>
    );
  } else if (published) {
    compare = <div className="note"><p>{t("실제 반즈케는 발표되었지만 예측한 선수와 맞춰볼 수 있는 항목이 없습니다.", lg)}</p></div>;
  } else {
    compare = (
      <details className="note note-fold"><summary><strong>{t("실제 반즈케 발표 전입니다.", lg)}</strong></summary>
        <p>{t("{basho} 반즈케가 발표되면 이 자리에 실제 지위와 예측과의 차이가 함께 표시됩니다. 반즈케는 보통 대회 개막 약 2주 전 월요일에 발표됩니다.", lg, { basho: bashoLabel(target, lg) })}</p>
      </details>
    );
  }

  // 단별 적중 / 段別の的中
  let divTable: ReactNode = null;
  if (published && [...byDiv.keys()].some((k) => k !== "Sekitori")) {
    const drows: ReactNode[] = [];
    for (const grp of ["Sekitori", "Makushita", "Sandanme", "Jonidan", "Jonokuchi"]) {
      const tl = byDiv.get(grp);
      if (!tl || !tl.n) continue;
      const label = grp === "Sekitori" ? t("세키토리 (마쿠우치·쥬료)", lg) : divName(grp, lg);
      const n_ = tl.n;
      drows.push(
        <tr key={grp}><td>{label}</td>
          <td className="num">{pct(tl.exact / n_, 1)}</td>
          <td className="num"><strong>{pct(tl.within1 / n_, 1)}</strong></td>
          <td className="num">{t("{v}매", lg, { v: fixed(tl.err / n_, 2) })}</td>
          <td className="num">{t("총 {n}명", lg, { n: n_ })}</td></tr>,
      );
    }
    divTable = (
      <>
        <h2>{t("단별 적중", lg)}</h2>
        <div className="table-scroll"><table>
          <thead><tr><th>{t("단", lg)}</th><th>{t("완전 일치", lg)}</th><th>{t("±1매 이내", lg)}</th>
            <th>{t("평균 오차", lg)}</th><th>{t("대상", lg)}</th></tr></thead>
          <tbody>{drows}</tbody>
        </table></div>
      </>
    );
  }

  const lowerNote = rows.some((r) => ["Sandanme", "Jonidan", "Jonokuchi"].includes(String(r.division))) ? (
    <details className="note note-fold"><summary><strong>{t("신입은 예측하지 않습니다.", lg)}</strong></summary>
      <p>{t("마에즈모를 거쳐 처음 이름을 올리는 신입과 반즈케 밖에서 돌아오는 선수는 직전 대회 성적이 없어 자리를 계산할 수 없습니다. 실제 반즈케에서는 이들이 조노쿠치 아래쪽에 붙으므로, 조노쿠치의 매수와 인원은 실제와 몇 매 어긋날 수 있습니다.", lg)}</p>
    </details>
  ) : null;

  // 헤야별 보기 / 部屋別表示
  let heyaHtml: ReactNode = null;
  let tabs: ReactNode = null;
  if (heyaRows.size) {
    const orderH = [...heyaRows.keys()].sort((x, y) => {
      const a = heyaName.get(x)!, b = heyaName.get(y)!;
      return a < b ? -1 : a > b ? 1 : 0;
    });
    const head = (
      <thead><tr><th>{t("예상 지위", lg)}</th><th>{t("이름", lg)}</th><th>{t("직전", lg)}</th><th>{t("변동", lg)}</th>
        <th>{t("확신도", lg)} · {t("근거", lg)}</th>{published ? <th>{t("실제", lg)}</th> : null}</tr></thead>
    );
    heyaHtml = (
      <section id="yz-heya" hidden>
        <label className="yz-pick">{t("헤야 고르기", lg)}
          <select id="yz-heya-pick">
            <option value="">{t("— 헤야를 고르세요 —", lg)}</option>
            {orderH.map((k) => (
              <option value={k} key={k}>{heyaName.get(k)} ({t("{n}명", lg, { n: heyaRows.get(k)!.length })})</option>
            ))}
          </select>
        </label>
        <p className="bz-note" id="yz-heya-hint">{t("헤야를 고르면 그 헤야 선수들의 예상 지위가 위에서부터 나옵니다.", lg)}</p>
        {orderH.map((k) => (
          <div className="yz-heya" data-heya={k} hidden key={k}>
            <h3>{heyaName.get(k)}<span>{t("{n}명", lg, { n: heyaRows.get(k)!.length })}</span></h3>
            <div className="table-scroll"><table>{head}<tbody>{heyaRows.get(k)}</tbody></table></div>
          </div>
        ))}
      </section>
    );
    tabs = (
      <nav className="jumpbar yz-tabs" aria-label={t("보기 고르기", lg)}>
        <button type="button" className="jump is-on" data-yz-tab="grid" aria-pressed="true">{t("반즈케", lg)}</button>
        <button type="button" className="jump" data-yz-tab="heya" aria-pressed="false">{t("헤야별", lg)} <span>{heyaRows.size}</span></button>
      </nav>
    );
  }

  const accHtml = acc.length ? (
    <>
      <h2>{t("적중률", lg)}</h2>
      <p>{t("발표된 반즈케와 맞춰본 결과입니다.", lg)} {t("세키토리(마쿠우치·쥬료) 기준입니다.", lg)}{" "}
        <strong>{t("±1매 이내", lg)}</strong>{t("가 실제로 체감하는 정확도이고, 완전 일치는 동·서까지 맞아야 하는 가장 엄격한 기준입니다.", lg)}</p>
      <div className="table-scroll"><table>
        <thead><tr><th>{t("대회", lg)}</th><th>{t("완전 일치", lg)}</th><th>{t("±1매 이내", lg)}</th>
          <th>{t("평균 오차", lg)}</th><th>{t("대상", lg)}</th><th>{t("모델", lg)}</th></tr></thead>
        <tbody>{acc.map((r, k) => (
          <tr key={k}>
            <td className="num">{bashoLabel(r.targetBashoId, lg)}</td>
            <td className="num">{pct(f(r.exactRate), 1)}</td>
            <td className="num"><strong>{pct(f(r.within1Rate), 1)}</strong></td>
            <td className="num">{t("{v}매", lg, { v: fixed(f(r.maeRanks), 2) })}</td>
            <td className="num">{t("총 {n}명", lg, { n: i(r.gradedCount) })}</td>
            <td className="num" style={{ color: "var(--ink-3)" }}>{r.modelVersion ?? ""}</td>
          </tr>
        ))}</tbody>
      </table></div>
    </>
  ) : (
    <>
      <h2>{t("적중률", lg)}</h2>
      <div className="note"><p>{t("아직 채점된 예측이 없습니다. 예측한 대회의 반즈케가 실제로 발표되면 자동으로 채점됩니다.", lg)}</p></div>
    </>
  );

  const howNote = tx("칸마다 이름 아래에 {a}, 그리고 그 자리를 예상한 {b}가 붙어 있습니다.", lg, {
    a: <strong key="a">{t("직전 대회의 지위와 성적", lg)}</strong>,
    b: <strong key="b">{t("근거와 확신도", lg)}</strong>,
  });

  return (
    <Page lg={lg} path="yosou" current="yosou" generated={genLine(lg)} scripts={["filter.js", "yosou.js"]}>
      <div className="page-head">
        <p className="eyebrow">{t("예상 반즈케", lg)} · {model ?? ""}</p>
        <h1>{t("{basho} 예상 반즈케", lg, { basho: bashoLabel(target, lg) })}</h1>
        <p className="sub">{t("{basho} 성적을 근거로 계산했습니다.", lg, { basho: bashoLabel(source, lg) })}{" "}
          {learned}{" "}
          {t("{when} 생성 · 공식 발표가 아닙니다.", lg, { when: String(created ?? "") })}</p>
      </div>
      <main>
        <details className="note note-fold">
          <summary><strong>{t("반즈케에는 정확한 규칙이 거의 없습니다.", lg)}</strong></summary>
          <p>{t("성문 규정은 오제키 강등·복귀(편성요령 8조), 각 단 정원, 산야쿠 최소 정원 정도이고 매수 변동은 대부분 관례입니다. 그래서 이 예측은 정답이 아니라", lg)}{" "}
            <strong>{t("재현 가능한 계산과 정직한 적중률", lg)}</strong>{t("을 목표로 합니다.", lg)}</p>
        </details>
        {compare}
        {divTable}
        {lowerNote}
        {tabs}
        <section id="yz-grid">
          <p className="bz-note">{howNote}</p>
          <DivisionJump lg={lg} rows={rows} target="yosou" />
          <div className="banzuke" id="yosou">
            <div className="bz-head"><div>{sideName("E", lg)}</div><div className="c">{t("예상 지위", lg)}</div>
              <div style={{ textAlign: "right" }}>{sideName("W", lg)}</div></div>
            {grid}
          </div>
        </section>
        {heyaHtml}
        {accHtml}
      </main>
    </Page>
  );
}
