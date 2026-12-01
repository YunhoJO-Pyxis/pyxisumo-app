/**
 * 일문(一門) 표 (파이썬판 ichimon.py). / 一門の表（Python 版 ichimon.py）。
 */
import data from "../content/ichimon.json";

const NAMES = data.ICHIMON_NAMES as Record<string, string[]>;
export const ICHIMON_ORDER = data.ICHIMON_ORDER as string[];
const HEYA_ICHIMON = data.HEYA_ICHIMON as Record<string, string>;

function normalize(name: unknown): string {
  return String(name ?? "").toLowerCase().replace(/[^a-z0-9]/g, "");
}

/** 헤야 영문 이름 → 일문 코드. 모르면 null. / 部屋の英名 → 一門コード。不明なら null。 */
export function ichimonFor(nameEn: unknown): string | null {
  const key = normalize(nameEn);
  if (!key) return null;
  if (key in HEYA_ICHIMON) return HEYA_ICHIMON[key];
  if (key.endsWith("beya") && key.slice(0, -4) in HEYA_ICHIMON) return HEYA_ICHIMON[key.slice(0, -4)];
  return null;
}

/** 일문 코드 → [한국어, 한자] / 一門コード → [韓国語, 漢字] */
export function ichimonLabel(code: string | null): [string, string] {
  const r = NAMES[String(code ?? "")];
  return r ? [r[0], r[1]] : ["", ""];
}
