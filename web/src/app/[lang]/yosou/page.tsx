/**
 * 반즈케 예측 (/ko/yosou/)
 * 番付予想（/ko/yosou/）
 * 실제 화면은 src/site/pages/YosouPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/YosouPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as YosouPage, meta } from "../../../site/pages/YosouPage";
import { asLang, toMetadata } from "../../../site/next";

type Props = { params: Promise<{ lang: string }> };

export async function generateMetadata({ params }: Props) {
  const lg = asLang((await params).lang);
  return toMetadata(meta(lg), lg);
}

export default async function Page({ params }: Props) {
  const lg = asLang((await params).lang);
  return <YosouPage lg={lg} />;
}
