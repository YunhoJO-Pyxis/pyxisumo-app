/**
 * 선수 검색 (/ko/rikishi/)
 * 力士検索（/ko/rikishi/）
 * 실제 화면은 src/site/pages/RikishiPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/RikishiPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { SearchPage, searchMeta } from "../../../site/pages/RikishiPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(searchMeta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <SearchPage lg={lg} />;
}
