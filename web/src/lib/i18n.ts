/**
 * 화면 글자를 세 언어로 — 파이썬판 site/i18n.py 를 옮긴 것.
 * 画面の文字を三言語で — Python 版 site/i18n.py を移したもの。
 *
 * t("스모 헤야", "ja") → "相撲部屋"
 * 열쇠는 한국어 원문 그대로다 (어떤 글자가 나가는지 코드에서 바로 보이게).
 * キーは韓国語の原文そのまま（どの文字が出るかコードで直接見えるように）。
 * 번역표는 src/content/i18n.json (파이썬판에서 그대로 옮김).
 */
import type { ReactNode } from "react";
import data from "../content/i18n.json";
// 파이썬판에 없던 새 글자 (사이트 소개·개인정보·광고 등) / Python 版になかった新しい文言
import extra from "../content/i18n-extra.json";

export type Lang = "ko" | "ja" | "en";
export const LANGS: Lang[] = ["ko", "ja", "en"];
const LANG_INDEX: Record<Lang, number> = { ko: 0, ja: 1, en: 2 };

type Table = Record<string, Record<string, string>>;
const STRINGS = { ...(data.STRINGS as Table), ...(extra as Table) };

export const LANG_LABEL = data.LANG_LABEL as Record<Lang, string>;
export const HTML_LANG = data.HTML_LANG as Record<Lang, string>;
export const FONT_CSS = data.FONT_CSS as Record<Lang, string>;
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
  return v === "ko" || v === "ja" || v === "en";
}

export function langIndex(lg: Lang): number {
  return LANG_INDEX[lg] ?? 0;
}

type Kw = Record<string, string | number>;

/** 한국어 원문 → 그 언어의 글자. {이름} 자리를 채운다. / 韓国語原文 → その言語の文字。{名前} を埋める。 */
export function t(ko: string, lg: Lang, kw?: Kw): string {
  const row = STRINGS[ko];
  const s = (row && row[lg]) || ko;
  if (!kw) return s;
  return s.replace(/\{(\w+)\}/g, (m, k) => (k in kw ? String(kw[k]) : m));
}

/**
 * t() 와 같지만 자리에 React 요소(<b> 등)를 넣을 수 있다.
 * t() と同じだが、埋める値に React 要素（<b> など）を入れられる。
 */
export function tx(ko: string, lg: Lang, kw: Record<string, ReactNode>): ReactNode[] {
  const row = STRINGS[ko];
  const s = (row && row[lg]) || ko;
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
  return row[lg] || row.ko || "";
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
  if (lg === "ja") return j || e || k;
  if (lg === "en") return e || j || k;
  return k || j || e;
}

/** 세 언어 묶음에서 그 언어 것 / 三言語の組からその言語のもの */
export function pick3(lg: Lang, triple: string[]): string {
  return pick(lg, triple[0], triple[1], triple[2]);
}
