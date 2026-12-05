/** 대회 일정 (/ko/schedule/) — 실제 화면은 src/site/pages/RecordsPage.tsx / 実際の画面は src/site/pages/RecordsPage.tsx */
import { SchedulePage, scheduleMeta } from "../../../site/pages/RecordsPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(scheduleMeta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <SchedulePage lg={lg} />;
}
