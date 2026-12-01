/**
 * 출신지 한 곳의 리키시 (/ko/origin/aomori/)
 * 出身地一つの力士（/ko/origin/aomori/）
 * 실제 화면은 src/site/pages/OriginPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/OriginPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as OriginPage, meta, params } from "../../../../site/pages/OriginPage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string; slug: string }> };

// 미리 만들 페이지만 있다 (목록에 없는 주소는 404) / 事前に作るページだけ（一覧にないアドレスは 404）
export const dynamicParams = false;

export function generateStaticParams() {
  return params().map((slug) => ({ slug }));
}

export async function generateMetadata({ params: p }: Props) {
  const { lang, slug } = await p;
  const lg = asLang(lang);
  return toMetadata(meta(lg, slug), lg);
}

export default async function Page({ params: p }: Props) {
  const { lang, slug } = await p;
  const lg = asLang(lang);
  return <OriginPage lg={lg} slug={slug} />;
}
