/**
 * Next.js 와 이어 주는 작은 도우미 — 페이지 머리 정보(Metadata)와 언어 값 검사.
 * Next.js との橋渡し — ページのメタ情報（Metadata）と言語値の検査。
 */
import type { Metadata } from "next";
import { isLang, type Lang } from "../lib/i18n";
import { defaultDescription, type Meta } from "./Chrome";

export function asLang(v: string): Lang {
  if (!isLang(v)) throw new Error(`모르는 언어 / 不明な言語: ${v}`);
  return v;
}

/**
 * 머리 정보. connect 는 그 페이지만 더 열어 줄 통신처 — 빌드 뒤 scripts/finalize.mjs 가 보안 설정(CSP)으로 바꾼다.
 * メタ情報。connect はそのページだけ追加で許す通信先 — ビルド後 scripts/finalize.mjs が CSP に変える。
 */
export function toMetadata(m: Meta, lg: Lang): Metadata {
  const title = `${m.title} · PyxiSUMO`;
  const description = m.description || defaultDescription(lg);
  return {
    title: { absolute: title },
    description,
    referrer: "strict-origin-when-cross-origin",
    openGraph: { title, description, type: "website" },
    other: m.connect && m.connect.length ? { "pyx-csp-connect": m.connect.join(" ") } : {},
  };
}
