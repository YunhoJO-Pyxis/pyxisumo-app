/**
 * 맨 바깥 뼈대 — <html>·<head>. 언어(lang 속성)는 빌드 뒤 scripts/finalize.mjs 가 주소를 보고 고친다.
 * 一番外側の骨組み — <html>·<head>。言語（lang 属性）はビルド後 finalize.mjs がアドレスを見て直す。
 *
 * theme.js 는 <head> 에 둔다 — 저장해 둔 화면 밝기를 본문이 그려지기 전에 적용해야 깜빡이지 않는다.
 * theme.js は <head> に置く — 保存した明るさを本文描画前に適用しないとちらつく。
 */
import type { ReactNode } from "react";
import "./globals.css";
import { asset } from "../lib/paths";
import { adsenseClient, adsMode, naverVerify } from "../lib/site";

export default function RootLayout({ children }: { children: ReactNode }) {
  // AdSense — 게시자 번호가 있으면 '이 사이트는 내 것' 표시(meta)를 늘 넣고, 광고 방식이 adsense 일 때만 광고 스크립트를 넣는다
  // AdSense — 運営者 ID があれば「このサイトは自分のもの」の表示（meta）を常に入れ、モードが adsense のときだけ広告スクリプトを入れる
  const client = adsenseClient();
  const naver = naverVerify();   // 네이버 검색 소유 확인 / NAVER 検索の所有確認
  return (
    <html lang="ko">
      <head>
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="" />
        <script src={asset("assets/theme.js")}></script>
        {/* 사이트 아이콘 — 탭·즐겨찾기·검색 결과 / サイトアイコン — タブ・ブックマーク・検索結果 */}
        <link rel="icon" href={asset("favicon.ico")} sizes="48x48" />
        <link rel="icon" href={asset("icon.svg")} type="image/svg+xml" />
        <link rel="apple-touch-icon" href={asset("apple-touch-icon.png")} />
        {client ? <meta name="google-adsense-account" content={client} /> : null}
        {naver ? <meta name="naver-site-verification" content={naver} /> : null}
        {client && adsMode() === "adsense"
          ? <script async src={`https://pagead2.googlesyndication.com/pagead/js/adsbygoogle.js?client=${client}`} crossOrigin="anonymous"></script>
          : null}
      </head>
      <body>{children}</body>
    </html>
  );
}
