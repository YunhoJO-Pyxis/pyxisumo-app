/**
 * 작은 도우미 — 파이썬판 build.py 의 i() · f() · tf() 와 숫자 모양.
 * 小さな補助関数 — Python 版 build.py の i() · f() · tf() と数値の書式。
 *
 * 자료(api.ts 의 DTO)의 값은 숫자·글자·참거짓 또는 null 이다. 아래 함수는 어느 것이 와도 안전하게 바꾼다.
 * データ（api.ts の DTO）の値は数値・文字列・真偽値または null。下の関数はどれが来ても安全に変換する。
 */
export type Cell = string | number | boolean | null;

/** 정수로. 안 되면 기본값. / 整数に。できなければ既定値。 */
export function i(v: unknown, def = 0): number {
  if (v === null || v === undefined || v === "") return def;
  if (typeof v === "number") return Number.isFinite(v) ? Math.trunc(v) : def;
  const s = String(v).trim();
  if (!/^[+-]?\d+$/.test(s)) return def;
  return parseInt(s, 10);
}

/** 실수로. / 実数に。 */
export function f(v: unknown, def = 0): number {
  if (v === null || v === undefined || v === "") return def;
  const n = typeof v === "number" ? v : Number(String(v).trim());
  return Number.isFinite(n) ? n : def;
}

/** PostgreSQL 의 참/거짓('t'/'f')을 boolean 으로. / PostgreSQL の真偽値（'t'/'f'）を boolean に。 */
export function tf(v: unknown): boolean {
  return ["t", "true", "1"].includes(String(v).trim().toLowerCase());
}

/** 빈 값인가 (파이썬의 'if not x') / 空の値か（Python の 'if not x'） */
export function empty(v: unknown): boolean {
  return v === null || v === undefined || v === "" || v === 0 || v === false;
}

/** 1,234 처럼 세 자리 쉼표 / 1,234 のように三桁区切り */
export function comma(n: number): string {
  const s = String(Math.trunc(Math.abs(n)));
  return (n < 0 ? "-" : "") + s.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

/**
 * 파이썬 format(x, '.Nf') 와 같은 반올림 (정확히 반이면 짝수 쪽).
 * Python の format(x, '.Nf') と同じ丸め（ちょうど半分なら偶数側）。
 */
export function fixed(x: number, d: number): string {
  const p = 10 ** d;
  const s = x * p;
  if (Number.isFinite(s) && Number.isInteger(s * 2) && !Number.isInteger(s) && s / p === x) {
    let r = Math.floor(s);
    if (r % 2 !== 0) r += 1;           // 짝수 쪽으로 / 偶数側へ
    return (r / p).toFixed(d);
  }
  return x.toFixed(d);
}

/** 파이썬 f"{x:.N%}" / Python の f"{x:.N%}" */
export function pct(x: number, d: number): string {
  return fixed(x * 100, d) + "%";
}

/** 파이썬 round() (반은 짝수 쪽) / Python の round()（半分は偶数側） */
export function pyRound(x: number): number {
  const r = Math.round(x);
  if (Math.abs(x % 1) === 0.5) return r % 2 === 0 ? r : r - 1;
  return r;
}

/** 순서를 지키는 묶기 / 順序を保ってまとめる */
export function groupBy<T>(xs: T[], key: (x: T) => string): Map<string, T[]> {
  const m = new Map<string, T[]>();
  for (const x of xs) {
    const k = key(x);
    const a = m.get(k);
    if (a) a.push(x);
    else m.set(k, [x]);
  }
  return m;
}
