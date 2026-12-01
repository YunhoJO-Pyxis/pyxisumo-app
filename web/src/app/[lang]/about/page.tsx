/**
 * 사이트 소개 (/ko/about/)
 * サイトについて（/ko/about/）
 * 실제 화면은 src/site/pages/AboutPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/AboutPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as AboutPage, meta } from "../../../site/pages/AboutPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <AboutPage lg={lg} />;
}
