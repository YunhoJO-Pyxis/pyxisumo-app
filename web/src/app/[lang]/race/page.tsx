/** 우승 경쟁 (/ko/race/) — 실제 화면은 src/site/pages/RacePage.tsx / 実際の画面は src/site/pages/RacePage.tsx */
import { default as RacePage, meta } from "../../../site/pages/RacePage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <RacePage lg={lg} />;
}
