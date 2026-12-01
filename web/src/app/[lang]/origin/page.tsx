/**
 * 출신지별 리키시 목록 (/ko/origin/)
 * 出身地別の力士一覧（/ko/origin/）
 * 실제 화면은 src/site/pages/OriginPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/OriginPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { OriginListPage, listMeta } from "../../../site/pages/OriginPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params: p }: Props) {
  const lg = asLang((await p).lang);
  return toMetadata(listMeta(lg), lg);
}

export default async function Page({ params: p }: Props) {
  const lg = asLang((await p).lang);
  return <OriginListPage lg={lg} />;
}
