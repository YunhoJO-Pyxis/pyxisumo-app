/**
 * 이름·지위·대회를 사람이 읽는 글자로 — 파이썬판 build.py 의 작은 도우미들을 옮긴 것.
 * 名前・地位・場所を人が読む文字に — Python 版 build.py の小さな補助関数を移したもの。
 */
import {
  BASIS_NAMES, BASHO_BY_MONTH, BASHO_SPECIAL, DIV_NAMES, RANK_NAMES, SIDE_NAMES,
  STATUS_NAMES, VENUE_EN, dayMonthWord, joinsTight, monthWord, nameLang, nameOf, pick, pick3, t, type Lang,
} from "./i18n";
import { i } from "./util";

// ── 이름 / 名前 ────────────────────────────────────────────────────────
const READING_RE = /^(.*?)\s*[(（]([ぁ-ゖァ-ヺー・ 　]+)[)）]\s*$/u;

/** '旭富士(あさひふじ)' → ['旭富士', 'あさひふじ'] (romaji.split_reading) */
export function splitReading(name: unknown): [string, string | null] {
  const s = String(name ?? "").trim();
  const m = READING_RE.exec(s);
  if (!m || !m[1].trim()) return [s, null];
  return [m[1].trim(), m[2].trim()];
}

/**
 * 시코나만 남기고 본명을 뗀다 — '照ノ富士　春雄' → '照ノ富士' (romaji.shikona_only).
 * 四股名だけ残して本名を外す。
 */
export function shikonaOnly(name: unknown): string {
  const s = splitReading(name)[0];
  if (!s) return "";
  for (const sep of ["　", " "]) {
    if (s.includes(sep)) return s.split(sep)[0].trim();
  }
  return s;
}

/** '니쇼노세키 (二所ノ関)' — 한자를 모르거나 같으면 하나만. / 漢字が不明か同じなら一つだけ。 */
export function withJa(ko: unknown, ja: unknown): string {
  const k = String(ko ?? "").trim();
  const j = String(ja ?? "").trim();
  if (!k) return j;
  if (!j || j === k) return k;
  return `${k} (${j})`;
}

/** 그 화면에 맞는 이름 한 덩어리 (build.name_pair) / その画面に合う名前（build.name_pair） */
export function namePair(lg: Lang, ko: unknown, ja: unknown, en?: unknown): string {
  const n = nameLang(lg);   // 중국어는 한자, 나머지 더한 언어는 로마자 / 中国語は漢字、他の追加言語はローマ字
  if (n === "ko") return withJa(pick("ko", ko, ja, en), ja);
  if (n === "ja") return shikonaOnly(pick(lg, ko, ja, en));
  return pick(lg, ko, ja, en);
}

/** 이름 아래 작은 한자. 큰 글씨가 이미 한자면 빈 글자. / 名前の下の小さな漢字。 */
export function nameSub(lg: Lang, ja: unknown, main: string): string {
  const j = shikonaOnly(String(ja ?? "").trim());
  return !j || nameLang(lg) === "ja" || j === main ? "" : j;
}

// ── 지위 / 地位 ────────────────────────────────────────────────────────
export const rankName = (kind: unknown, lg: Lang) => nameOf(RANK_NAMES, kind, lg);
export const divName = (division: unknown, lg: Lang) => nameOf(DIV_NAMES, division, lg);
export const sideName = (side: unknown, lg: Lang) => (side ? nameOf(SIDE_NAMES, side, lg) : "");
export const statusName = (status: unknown, lg: Lang) => nameOf(STATUS_NAMES, status, lg);

/** 예측 근거 — 하위 단의 기본 근거는 칸마다 적지 않는다. / 下位の既定の根拠はマスごとに書かない。 */
export function basisName(basis: unknown, lg: Lang): string {
  if (!basis || basis === "history_table") return "";
  return nameOf(BASIS_NAMES, basis, lg);
}

/** 반즈케 표의 지위 칸에 붙는 한자 / 番付表の地位欄に付く漢字 */
export function rankKanji(kind: unknown, division: unknown): string {
  return nameOf(RANK_NAMES, kind, "ja") || nameOf(DIV_NAMES, division, "ja");
}

/** (지위 이름, 매수 표시) / （地位名、枚数表示） */
export function rankDisplay(kind: unknown, num: unknown, division: unknown, lg: Lang): [string, string] {
  if (kind && kind !== "Numbered") {
    const showNum = i(num, 1) > 1 || kind === "Maegashira";
    return [rankName(kind, lg), showNum ? (num === null || num === undefined ? "None" : String(num)) : ""];
  }
  return [divName(division, lg), num ? String(num) : ""];
}

/** '마에가시라 5' / '前頭5' — 동서를 뺀 지위 / 東西を除いた地位 */
export function rankShort(kind: unknown, num: unknown, division: unknown, lg: Lang): string {
  if (!kind) return "";
  const [head, n] = rankDisplay(kind, num, division, lg);
  return [head, n].filter(Boolean).join(joinsTight(lg) ? "" : " ");
}

/** '동 마에가시라 3' / '東前頭3' / 'East Maegashira 3' */
export function rankText(kind: unknown, num: unknown, side: unknown, division: unknown, lg: Lang): string {
  if (!kind) return "";
  const [head, n] = rankDisplay(kind, num, division, lg);
  return [sideName(side, lg), head, n].filter(Boolean).join(joinsTight(lg) ? "" : " ");
}

// ── 대회 / 場所 ────────────────────────────────────────────────────────
/** '202609' → '2026년 9월' / '2026年9月' / 'September 2026' */
export function bashoLabel(bashoId: unknown, lg: Lang): string {
  const s = String(bashoId ?? "");
  if (s.length < 6 || !/^\d\d$/.test(s.slice(4, 6))) return s;
  const m = parseInt(s.slice(4, 6), 10);
  return t("{y}년 {m}월", lg, { y: s.slice(0, 4), m: monthWord(lg, m) });
}

/** 협회가 붙인 이름 — '아키 바쇼' / '秋場所' / 'Aki Basho' */
export function traditionalName(bashoId: unknown, lg: Lang): string {
  const s = String(bashoId ?? "");
  if (s.length !== 6 || !/^\d+$/.test(s)) return "";
  const row = BASHO_SPECIAL[s] || BASHO_BY_MONTH[String(parseInt(s.slice(4), 10))];
  return row ? pick3(lg, row) : "";
}

/** 대회 이름 (build.basho_name) / 場所名 */
export function bashoName(name: unknown, nameJa: unknown, bashoId: unknown, lg: Lang): string {
  const made = traditionalName(bashoId, lg) || t("{when} 바쇼", lg, { when: bashoLabel(bashoId, lg) });
  if (lg === "ko") {
    const got = String(name ?? "").trim();
    return !got || got === String(bashoId ?? "").trim() ? made : got;
  }
  if (lg === "ja") return String(nameJa ?? "").trim() || made;
  return made;   // 영어·더한 언어 / 英語・追加言語
}

/**
 * 검색에 걸리기 쉬운 대회 이름 — 해를 붙인다 (페이지 제목·설명용).
 * 検索されやすい場所名 — 年を付ける（ページのタイトル・説明用）。
 *   ko: '2027년 1월 하츠 바쇼'   ja·zh: '2027年初場所'   en 등: 'Hatsu Basho 2027'
 * 전통 이름이 없는 대회(이름에 이미 해·달이 들어 있음)는 그대로 둔다.
 * 伝統名のない場所（名前に年・月が入っている）はそのまま。
 */
export function bashoTitle(name: unknown, nameJa: unknown, bashoId: unknown, lg: Lang): string {
  const s = String(bashoId ?? "");
  const bname = bashoName(name, nameJa, bashoId, lg);
  if (s.length !== 6 || !/^\d+$/.test(s) || !traditionalName(s, lg)) return bname;
  const y = s.slice(0, 4);
  // 특별한 이름(3월 바쇼 등)은 이미 달이 들어 있어 해만 붙인다 / 特別な名前は月を含むので年だけ付ける
  if (lg === "ko") return BASHO_SPECIAL[s] ? `${y}년 ${bname}` : `${bashoLabel(s, lg)} ${bname}`;
  if (joinsTight(lg)) return `${y}年${bname}`;
  return `${bname} ${y}`;
}

/** DB 에 개최지가 없을 때 (build.default_venue) / DB に開催地がないとき */
export function defaultVenue(bashoId: unknown): string {
  const s = String(bashoId ?? "");
  if (s.length !== 6 || !/^\d+$/.test(s)) return "";
  const y = parseInt(s.slice(0, 4), 10);
  const m = parseInt(s.slice(4), 10);
  if (["202007", "202011", "202103"].includes(s) || [1, 5, 9].includes(m)) return "両国国技館";
  if (m === 3) return "大阪府立体育会館";
  if (m === 7) return y >= 2025 ? "IGアリーナ" : "愛知県体育館";
  if (m === 11) return "福岡国際センター";
  return "";
}

/** 개최지 한국어 / 開催地の韓国語 */
const VENUE_KO: Record<string, string> = {
  "両国国技館": "료고쿠 국기관",
  "エディオンアリーナ大阪": "에디온 아레나 오사카",
  "大阪府立体育会館": "오사카 부립 체육회관",
  "ドルフィンズアリーナ": "돌핀스 아레나",
  "愛知県体育館": "아이치현 체육관",
  "IGアリーナ": "IG 아레나",
  "福岡国際センター": "후쿠오카 국제센터",
};

/** 개최지 — 영어 화면에서는 로마자 / 開催地 — 英語画面ではローマ字 */
export function venueText(venue: unknown, lg: Lang): string {
  const v = String(venue ?? "").trim();
  if (!v) return "";
  if (lg === "ko") return VENUE_KO[v] ?? v;
  return nameLang(lg) === "en" ? VENUE_EN[v] ?? v : v;   // 한자를 못 읽는 언어는 로마자 / 漢字を読めない言語はローマ字
}

// ── 성적 / 成績 ────────────────────────────────────────────────────────
/** '12승 3패' / '12勝3敗' / '12-3' (성적이 없으면 빈 글자) */
export function recTxt(w: unknown, l: unknown, a: unknown, lg: Lang): string {
  const [W, L, A] = [i(w), i(l), i(a)];
  if (W + L + A === 0) return "";
  return t("{w}승 {l}패", lg, { w: W, l: L }) + (A ? t(" {a}휴", lg, { a: A }) : "");
}

/** 휴장 표시 / 休場表示 */
export function kyujoTxt(w: unknown, l: unknown, a: unknown, lg: Lang): string {
  const [W, L, A] = [i(w), i(l), i(a)];
  if (A <= 0) return "";
  return W + L === 0 ? t("전휴", lg) : t("{a}일 휴장", lg, { a: A });
}

/** 예측 대비 실제의 차이 → [표시, CSS 클래스] (build.move_txt) */
export function moveTxt(diffSlots: number | null, lg: Lang): [string, string] {
  if (diffSlots === null) return ["—", ""];
  if (diffSlots === 0) return [t("적중", lg), "hit"];
  const maisu = Math.abs(diffSlots) / 2;
  const txt = maisu.toFixed(1).replace(/0+$/, "").replace(/\.$/, "");
  return diffSlots > 0
    ? [t("▲ {n}매 (예측보다 상승)", lg, { n: txt }), "move-up"]
    : [t("▼ {n}매 (예측보다 하락)", lg, { n: txt }), "move-down"];
}

// ── 날짜 / 日付 ────────────────────────────────────────────────────────
/** 초일과 며칠째로 그날의 날짜 — '9월 16일' / 初日と何日目からその日の日付 */
export function dayDate(start: unknown, day: number, lg: Lang): string {
  if (!start || !day) return "";
  const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(String(start));
  if (!m) return "";
  const d = new Date(Date.UTC(+m[1], +m[2] - 1, +m[3] + day - 1));
  return t("{m}월 {d}일", lg, { m: dayMonthWord(lg, d.getUTCMonth() + 1), d: d.getUTCDate() });
}

/** '4일째 (9월 16일)' */
export function dayLabel(start: unknown, day: number, lg: Lang): string {
  const when = dayDate(start, day, lg);
  const base = t("{d}일째", lg, { d: day });
  return when ? `${base} (${when})` : base;
}
