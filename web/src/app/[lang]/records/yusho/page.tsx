/** 마쿠우치 우승자 (/ko/records/yusho/) — 실제 화면은 src/site/pages/RecordsPage.tsx / 実際の画面は src/site/pages/RecordsPage.tsx */
import { YushoPage, yushoMeta } from "../../../../site/pages/RecordsPage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(yushoMeta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <YushoPage lg={lg} />;
}
