/**
 * Next.js 와 이어 주는 작은 도우미 — 페이지 머리 정보(Metadata)와 언어 값 검사.
 * Next.js との橋渡し — ページのメタ情報（Metadata）と言語値の検査。
 */
import type { Metadata } from "next";
import { HTML_LANG, isLang, joinsTight, t, type Lang } from "../lib/i18n";
import { siteDomain } from "../lib/site";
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
  // 페이지마다의 짧은 설명 + 사이트 소개 한 문장 — 검색 결과 아래 글이 너무 짧지 않게
  // ページごとの短い説明 + サイト紹介の一文 — 検索結果の説明文が短すぎないように
  const base = (m.description || defaultDescription(lg)).trim();
  const sep = /[.!?。！？]$/.test(base) ? " " : joinsTight(lg) ? "。" : ". ";
  const description = `${base}${sep}${siteTagline(lg)}`;
  return {
    title: { absolute: title },
    description,
    referrer: "strict-origin-when-cross-origin",
    openGraph: {
      title, description, type: "website", siteName: "PyxiSUMO", locale: HTML_LANG[lg].replace("-", "_"),
      ...shareImage(m.image),
    },
    twitter: { card: "summary_large_image", title, description, ...shareImage(m.image) },
    other: m.connect && m.connect.length ? { "pyx-csp-connect": m.connect.join(" ") } : {},
  };
}

/** 사이트 소개 한 문장 (9개 언어) / サイト紹介の一文（9言語） */
export function siteTagline(lg: Lang): string {
  return t("PyxiSUMO는 일본 대스모의 반즈케, 다음 대회 예상 반즈케, 선수 프로필과 성적을 9개 언어로 정리한 팬 사이트입니다.", lg);
}

/**
 * 링크를 붙였을 때 보이는 그림 (카카오톡·X·Reddit 등). 주소는 절대 주소여야 해서 도메인이 있을 때만.
 * リンクを貼ったときに出る画像。絶対 URL が必要なのでドメインがあるときだけ。
 */
export function shareImage(image = "og-image.png"): { images?: { url: string; width: number; height: number; alt: string }[] } {
  const d = siteDomain();
  return d ? { images: [{ url: `https://${d}/${image.replace(/^\/+/, "")}`, width: 1200, height: 630, alt: "PyxiSUMO" }] } : {};
}
