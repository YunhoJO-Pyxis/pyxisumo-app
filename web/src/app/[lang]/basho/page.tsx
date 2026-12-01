/**
 * 진행 중 바쇼 (/ko/basho/)
 * 開催中の場所（/ko/basho/）
 * 실제 화면은 src/site/pages/BashoPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/BashoPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as BashoPage, meta } from "../../../site/pages/BashoPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <BashoPage lg={lg} />;
}
