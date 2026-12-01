/**
 * 개인정보 처리방침 (/ko/privacy/)
 * プライバシーポリシー（/ko/privacy/）
 * 실제 화면은 src/site/pages/PrivacyPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/PrivacyPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as PrivacyPage, meta } from "../../../site/pages/PrivacyPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <PrivacyPage lg={lg} />;
}
