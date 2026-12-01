/**
 * 선수 페이지 (/ko/rikishi/123/)
 * 力士ページ（/ko/rikishi/123/）
 * 실제 화면은 src/site/pages/RikishiPage.tsx 에 있다. 여기는 Next.js 와 잇는 자리일 뿐이다.
 * 実際の画面は src/site/pages/RikishiPage.tsx にある。ここは Next.js とつなぐだけ。
 */
import { default as RikishiPage, meta, params } from "../../../../site/pages/RikishiPage";
import { asLang, toMetadata } from "../../../../site/next";

type Props = { params: Promise<{ lang: string; id: string }> };

// 미리 만들 페이지만 있다 (목록에 없는 주소는 404) / 事前に作るページだけ（一覧にないアドレスは 404）
export const dynamicParams = false;

// 언어마다 만들 선수가 다르다 (더한 언어는 세키토리 경험자만) / 言語ごとに作る力士が違う（追加言語は関取経験者のみ）
export async function generateStaticParams({ params: p }: { params: { lang: string } }) {
  return params(asLang(p.lang)).map((id) => ({ id }));
}

export async function generateMetadata({ params: p }: Props) {
  const { lang, id } = await p;
  const lg = asLang(lang);
  return toMetadata(meta(lg, id), lg);
}

export default async function Page({ params: p }: Props) {
  const { lang, id } = await p;
  const lg = asLang(lang);
  return <RikishiPage lg={lg} id={id} />;
}
