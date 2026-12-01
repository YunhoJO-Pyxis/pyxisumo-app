/**
 * 역대 상대전적 검색 (/ko/h2h/)
 * 対戦成績検索（/ko/h2h/）
 * 실제 화면은 src/site/pages/H2hPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/H2hPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as H2hPage, meta } from "../../../site/pages/H2hPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <H2hPage lg={lg} />;
}
