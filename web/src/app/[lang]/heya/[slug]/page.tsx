/** 헤야 한 곳 (/ko/heya/{slug}/) — 실제 화면은 src/site/pages/HeyaOnePage.tsx / 実際の画面は src/site/pages/HeyaOnePage.tsx */
import { default as HeyaOnePage, meta, params } from "../../../../site/pages/HeyaOnePage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string; slug: string }> };

// 미리 만들 페이지만 있다 (목록에 없는 주소는 404) / 事前に作るページだけ
export const dynamicParams = false;

export async function generateStaticParams() {
  return params().map((slug) => ({ slug }));
}

export async function generateMetadata({ params: p }: Props) {
  const { lang, slug } = await p;
  const lg = asLang(lang);
  return toMetadata(meta(lg, slug), lg);
}

export default async function Page({ params: p }: Props) {
  const { lang, slug } = await p;
  return <HeyaOnePage lg={asLang(lang)} slug={slug} />;
}
