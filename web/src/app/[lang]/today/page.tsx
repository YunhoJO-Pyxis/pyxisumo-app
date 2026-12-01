/**
 * 오늘의 대전 (/ko/today/)
 * 今日の取組（/ko/today/）
 * 실제 화면은 src/site/pages/TodayPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/TodayPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as TodayPage, meta } from "../../../site/pages/TodayPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <TodayPage lg={lg} />;
}
