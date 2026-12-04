/**
 * 화면 글자를 여러 언어로 — 파이썬판 site/i18n.py 를 옮긴 것에 언어 6개를 더했다.
 * 画面の文字を多言語で — Python 版 site/i18n.py を移したものに 6 言語を加えた。
 *
 * t("스모 헤야", "ja") → "相撲部屋"
 * 열쇠는 한국어 원문 그대로다 (어떤 글자가 나가는지 코드에서 바로 보이게).
 * キーは韓国語の原文そのまま（どの文字が出るかコードで直接見えるように）。
 *
 *   기본 세 언어 (ko·ja·en) — src/content/i18n.json (파이썬판에서 그대로 옮김)
 *   基本三言語（ko·ja·en）— src/content/i18n.json（Python 版からそのまま移した）
 *   더한 여섯 언어 (fr·es·de·zh·mn·uk) — src/content/lang/<언어>.json
 *     영어 문장 → 그 언어 문장의 번역표. 영어를 거쳐 찾는다 (한국어 열쇠 → 영어 → 번역).
 *     英語の文 → その言語の文の翻訳表。英語を経由して引く（韓国語キー → 英語 → 翻訳）。
 *     번역이 없으면 영어로 물러나고, MISSING 에 남긴다 (npm run check 가 0 개인지 본다).
 *     翻訳がなければ英語に戻り、MISSING に残す（npm run check が 0 件か確認する）。
 */
import type { ReactNode } from "react";
import data from "../content/i18n.json";
// 파이썬판에 없던 새 글자 (사이트 소개·개인정보·광고 등) / Python 版になかった新しい文言
import extra from "../content/i18n-extra.json";
import fr from "../content/lang/fr.json";
import es from "../content/lang/es.json";
import de from "../content/lang/de.json";
import zh from "../content/lang/zh.json";
import mn from "../content/lang/mn.json";
import uk from "../content/lang/uk.json";

/** 기본 세 언어 — 파이썬판과 같은 화면 / 基本三言語 — Python 版と同じ画面 */
export type CoreLang = "ko" | "ja" | "en";
/** 더한 언어 — 프랑스어·스페인어·독일어·중국어(간체)·몽골어·우크라이나어 / 追加言語 */
export type ExtraLang = "fr" | "es" | "de" | "zh" | "mn" | "uk";
export type Lang = CoreLang | ExtraLang;

export const CORE_LANGS: CoreLang[] = ["ko", "ja", "en"];
export const EXTRA_LANGS: ExtraLang[] = ["fr", "es", "de", "zh", "mn", "uk"];
export const LANGS: Lang[] = [...CORE_LANGS, ...EXTRA_LANGS];
const LANG_INDEX: Record<CoreLang, number> = { ko: 0, ja: 1, en: 2 };

type Table = Record<string, Record<string, string>>;
const STRINGS = { ...(data.STRINGS as Table), ...(extra as Table) };
/** 영어 문장 → 그 언어 / 英語の文 → その言語 */
const DICT: Record<ExtraLang, Record<string, string>> = { fr, es, de, zh, mn, uk };

/** 언어 고르기에 보이는 이름 (그 언어 스스로의 이름) / 言語切り替えに見える名前（その言語自身の名前） */
export const LANG_LABEL: Record<Lang, string> = {
  ...(data.LANG_LABEL as Record<CoreLang, string>),
  fr: "Français", es: "Español", de: "Deutsch", zh: "简体中文", mn: "Монгол", uk: "Українська",
};
/** <html lang> · hreflang 값 / <html lang>・hreflang の値 */
export const HTML_LANG: Record<Lang, string> = {
  ...(data.HTML_LANG as Record<CoreLang, string>),
  fr: "fr", es: "es", de: "de", zh: "zh-Hans", mn: "mn", uk: "uk",
};
const PLEX = "family=IBM+Plex+Sans:wght@300;400;500;600;700";
/** 언어마다 불러올 글꼴 (Google Fonts) / 言語ごとに読み込むフォント */
export const FONT_CSS: Record<Lang, string> = {
  ...(data.FONT_CSS as Record<CoreLang, string>),
  fr: PLEX, es: PLEX, de: PLEX, mn: PLEX, uk: PLEX,
  zh: "family=Noto+Sans+SC:wght@300;400;500;700",
};
export const RANK_NAMES = data.RANK_NAMES as Table;
export const DIV_NAMES = data.DIV_NAMES as Table;
export const SIDE_NAMES = data.SIDE_NAMES as Table;
export const STATUS_NAMES = data.STATUS_NAMES as Table;
export const BASIS_NAMES = data.BASIS_NAMES as Table;
export const VENUE_EN = data.VENUE_EN as Record<string, string>;
export const BASHO_BY_MONTH = data.BASHO_BY_MONTH as Record<string, string[]>;
export const BASHO_SPECIAL = data.BASHO_SPECIAL as Record<string, string[]>;
export const THEME_WORDS = data.THEME_WORDS as Record<string, string[][]>;
export const NAME_NOTE_TITLE = data.NAME_NOTE_TITLE as string[];
export const NAME_NOTE = data.NAME_NOTE as string[][];
export const AWARD_NAMES = data.AWARD_NAMES as Record<string, string>;
export const BADGE_TEXT = data.BADGE_TEXT as Record<string, string>;
export const SEARCH_TEXTS = data.SEARCH_TEXTS as Record<string, string>;
export const H2H_TEXTS = data.H2H_TEXTS as Record<string, string>;
export const RESULTS_TEXTS = data.RESULTS_TEXTS as Record<string, string>;

export function isLang(v: string): v is Lang {
  return (LANGS as string[]).includes(v);
}

/** 기본 세 언어인가 / 基本三言語か */
export function isCore(lg: Lang): lg is CoreLang {
  return lg === "ko" || lg === "ja" || lg === "en";
}

/**
 * 선수·헤야 이름처럼 DB 가 세 언어로만 가진 것을 어느 표기로 보일까.
 * 力士・部屋の名前のように DB が三言語でしか持たないものを、どの表記で見せるか。
 *   중국어 → 일본어 한자 (한자를 그대로 읽을 수 있다) / 中国語 → 日本語の漢字（そのまま読める）
 *   나머지 → 영어 로마자 / その他 → 英語のローマ字
 */
export function nameLang(lg: Lang): CoreLang {
  if (isCore(lg)) return lg;
  return lg === "zh" ? "ja" : "en";
}

/** 띄어 쓰지 않고 붙여 쓰는 언어 (前頭5·東前頭3) / 分かち書きしない言語 */
export function joinsTight(lg: Lang): boolean {
  return lg === "ja" || lg === "zh";
}

export function langIndex(lg: Lang): number {
  return LANG_INDEX[nameLang(lg)] ?? 0;
}

/** 번역이 없어 영어로 물러난 문장 (언어별) — 검사용 / 翻訳がなく英語に戻った文（言語別）— 検査用 */
export const MISSING = new Map<Lang, Set<string>>();

/** 영어 문장 → 더한 언어. 없으면 영어 그대로 + 기록. / 英語の文 → 追加言語。なければ英語のまま + 記録 */
export function fromEn(lg: Lang, en: string): string {
  if (isCore(lg)) return en;
  if (!en) return en;
  const got = DICT[lg][en];
  if (got !== undefined) return got;
  if (!MISSING.has(lg)) MISSING.set(lg, new Set());
  MISSING.get(lg)!.add(en);
  return en;
}

type Kw = Record<string, string | number>;

function raw(ko: string, lg: Lang): string {
  const row = STRINGS[ko];
  if (isCore(lg)) return (row && row[lg]) || ko;
  return fromEn(lg, (row && row.en) || ko);
}

/** 한국어 원문 → 그 언어의 글자. {이름} 자리를 채운다. / 韓国語原文 → その言語の文字。{名前} を埋める。 */
export function t(ko: string, lg: Lang, kw?: Kw): string {
  const s = raw(ko, lg);
  if (!kw) return s;
  return s.replace(/\{(\w+)\}/g, (m, k) => (k in kw ? String(kw[k]) : m));
}

/**
 * t() 와 같지만 자리에 React 요소(<b> 등)를 넣을 수 있다.
 * t() と同じだが、埋める値に React 要素（<b> など）を入れられる。
 */
export function tx(ko: string, lg: Lang, kw: Record<string, ReactNode>): ReactNode[] {
  const s = raw(ko, lg);
  const out: ReactNode[] = [];
  let last = 0;
  s.replace(/\{(\w+)\}/g, (m: string, k: string, at: number) => {
    if (at > last) out.push(s.slice(last, at));
    out.push(k in kw ? kw[k] : m);
    last = at + m.length;
    return m;
  });
  if (last < s.length) out.push(s.slice(last));
  return out;
}

/** 자료의 코드 → 그 언어의 말. 모르는 코드는 그대로. / データのコード → その言語の言葉。不明なコードはそのまま。 */
export function nameOf(table: Table, key: unknown, lg: Lang): string {
  const row = table[String(key ?? "")];
  if (!row) return String(key ?? "");
  if (isCore(lg)) return row[lg] || row.ko || "";
  return fromEn(lg, row.en || row.ko || "");
}

function s0(v: unknown): string {
  return v ? String(v).trim() : "";
}

/**
 * DB 가 세 언어로 들고 있는 이름 중 하나. 비어 있으면 있는 것으로 물러난다.
 * DB が三言語で持つ名前から一つ。空なら他の言語に下がる。
 */
export function pick(lg: Lang, ko: unknown, ja?: unknown, en?: unknown): string {
  const [k, j, e] = [s0(ko), s0(ja), s0(en)];
  const n = nameLang(lg);
  if (n === "ja") return j || e || k;
  if (n === "en") return e || j || k;
  return k || j || e;
}

/** 세 언어 묶음 [ko, ja, en] 에서 그 언어 것 (더한 언어는 영어를 번역) / 三言語の組からその言語のもの */
export function pick3(lg: Lang, triple: string[]): string {
  if (isCore(lg)) return pick(lg, triple[0], triple[1], triple[2]);
  return fromEn(lg, triple[2] || triple[1] || triple[0]);
}

/** 달 이름 — 영어처럼 달을 글자로 쓰는 언어만 (나머지는 숫자) / 月名 — 文字で書く言語のみ */
const MONTHS: Partial<Record<Lang, string[]>> = {
  en: ["January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"],
  fr: ["janvier", "février", "mars", "avril", "mai", "juin", "juillet", "août", "septembre", "octobre", "novembre", "décembre"],
  es: ["enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"],
  de: ["Januar", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember"],
  // 우크라이나어: '2026년 9월' 꼴은 주격 (вересень 2026) / ウクライナ語: 主格
  uk: ["січень", "лютий", "березень", "квітень", "травень", "червень", "липень", "серпень", "вересень", "жовтень", "листопад", "грудень"],
};
/** 우크라이나어 '9월 16일' 꼴은 생격 (16 вересня) / ウクライナ語の日付は生格 */
const MONTHS_GEN_UK = ["січня", "лютого", "березня", "квітня", "травня", "червня", "липня", "серпня", "вересня", "жовтня", "листопада", "грудня"];

/** 'YYYY년 M월' 의 달 — 글자 또는 숫자 / 「YYYY年M月」の月 — 文字か数字 */
export function monthWord(lg: Lang, m: number): string | number {
  const xs = MONTHS[lg];
  return xs && m >= 1 && m <= 12 ? xs[m - 1] : m;
}

/** 'M월 D일' 의 달 — 영어는 숫자 (9/16) 그대로 / 「M月D日」の月 — 英語は数字のまま */
export function dayMonthWord(lg: Lang, m: number): string | number {
  if (m < 1 || m > 12) return m;
  if (lg === "uk") return MONTHS_GEN_UK[m - 1];
  if (lg === "fr" || lg === "es" || lg === "de") return MONTHS[lg]![m - 1];
  return m;
}

/** 번역하지 않고 그대로 두는 영어 글자 — 주소, 숫자·기호뿐, 소문자 로마자 한 낱말(용어: yorikiri, sekitori) */
// 翻訳せずそのまま残す英語 — アドレス、数字・記号のみ、小文字ローマ字一語（用語）
function keepAsIs(s: string): boolean {
  return !/[A-Za-z]/.test(s) || /^(https?:|mailto:|\/|#)/.test(s) || /^[a-zāēīōū\-']+$/.test(s);
}

/**
 * 영어판 자료(글 묶음)를 통째로 그 언어로 — 기초 지식·사이트 소개·개인정보 처리방침에 쓴다.
 * 英語版のデータ（文章の束）を丸ごとその言語に — 基礎知識・サイト紹介・プライバシーポリシーに使う。
 */
export function trDeep<T>(lg: Lang, x: T): T {
  if (isCore(lg)) return x;
  const go = (v: unknown): unknown => {
    if (typeof v === "string") return keepAsIs(v) ? v : fromEn(lg, v);
    if (Array.isArray(v)) return v.map(go);
    if (v && typeof v === "object") return Object.fromEntries(Object.entries(v).map(([k, y]) => [k, go(y)]));
    return v;
  };
  return go(x) as T;
}
