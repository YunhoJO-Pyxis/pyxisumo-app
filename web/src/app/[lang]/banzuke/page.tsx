/**
 * 지난 대회 목록 (/ko/banzuke/)
 * 過去の場所一覧（/ko/banzuke/）
 * 실제 화면은 src/site/pages/BanzukeListPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/BanzukeListPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as BanzukeListPage, meta } from "../../../site/pages/BanzukeListPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <BanzukeListPage lg={lg} />;
}
