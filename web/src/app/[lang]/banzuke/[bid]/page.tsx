/**
 * 대회 하나의 반즈케 (/ko/banzuke/202609/)
 * 一場所の番付（/ko/banzuke/202609/）
 * 실제 화면은 src/site/pages/BanzukePage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/BanzukePage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as BanzukePage, meta, params } from "../../../../site/pages/BanzukePage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string; bid: string }> };

// 미리 만들 페이지만 있다 (목록에 없는 주소는 404) / 事前に作るページだけ（一覧にないアドレスは 404）
export const dynamicParams = false;

export function generateStaticParams() {
  return params().map((bid) => ({ bid }));
}

export async function generateMetadata({ params: p }: Props) {
  const { lang, bid } = await p;
  const lg = asLang(lang);
  return toMetadata(meta(lg, bid), lg);
}

export default async function Page({ params: p }: Props) {
  const { lang, bid } = await p;
  const lg = asLang(lang);
  return <BanzukePage lg={lg} bid={bid} />;
}
