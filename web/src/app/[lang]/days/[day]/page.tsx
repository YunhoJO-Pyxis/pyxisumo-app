/**
 * 날짜별 대전 (/ko/days/13/)
 * 日付別の取組（/ko/days/13/）
 * 실제 화면은 src/site/pages/TodayPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/TodayPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { DayPage, dayMeta, params } from "../../../../site/pages/TodayPage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string; day: string }> };

// 미리 만들 페이지만 있다 (목록에 없는 주소는 404) / 事前に作るページだけ（一覧にないアドレスは 404）
export const dynamicParams = false;

export function generateStaticParams() {
  return params().map((day) => ({ day }));
}

export async function generateMetadata({ params: p }: Props) {
  const { lang, day } = await p;
  const lg = asLang(lang);
  return toMetadata(dayMeta(lg, day), lg);
}

export default async function Page({ params: p }: Props) {
  const { lang, day } = await p;
  const lg = asLang(lang);
  return <DayPage lg={lg} day={day} />;
}
