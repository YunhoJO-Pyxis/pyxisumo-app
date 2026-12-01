/**
 * 언어 폴더 (/ko, /ja, /en) — 세 언어 페이지를 모두 미리 만든다.
 * 言語フォルダ（/ko, /ja, /en）— 三言語のページをすべて事前に作る。
 */
import type { ReactNode } from "react";
import { LANGS } from "../../lib/i18n";

export const dynamicParams = false;

export function generateStaticParams() {
  return LANGS.map((lang) => ({ lang }));
}

export default function LangLayout({ children }: { children: ReactNode }) {
  return children;
}
