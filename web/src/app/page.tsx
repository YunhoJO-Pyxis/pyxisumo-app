/**
 * 사이트 첫 주소(/) — 사이트 소개(한국어·일본어·영어)와 언어 고르기.
 * 자동으로 넘기지 않는다: 화면이 잠깐 떴다 사라지면 방문자도 검색·광고 심사 로봇도 내용 없는 페이지로 본다.
 * 브라우저 언어에 맞는 카드만 눈에 띄게 표시한다 (assets/lang-suggest.js).
 * サイトの最初のアドレス（/）— サイト紹介（韓国語・日本語・英語）と言語の選択。
 * 自動では移動しない: 一瞬表示されて消えると、訪問者にも検索・広告審査のロボットにも中身のないページに見える。
 * ブラウザの言語に合うカードだけを目立たせる（assets/lang-suggest.js）。
 */
import type { Metadata } from "next";
import { HTML_LANG, LANGS, LANG_LABEL, t } from "../lib/i18n";
import { asset, href } from "../lib/paths";
import { shareImage } from "../site/next";

export const metadata: Metadata = {
  title: { absolute: "PyxiSUMO — 스모 반즈케·예상 반즈케 · 大相撲の番付と予想番付 · Sumo banzuke and predictions" },
  description:
    "PyxiSUMO — 일본 대스모의 반즈케, 다음 대회 예상 반즈케, 선수 프로필과 성적을 9개 언어로. " +
    "大相撲の番付・次の場所の予想番付・力士のプロフィールと成績を9言語で。 " +
    "Sumo banzuke, next-tournament predictions and wrestler records in nine languages.",
  // 링크를 붙였을 때 보이는 제목·설명·그림 / リンクを貼ったときに出る題名・説明・画像
  openGraph: {
    title: "PyxiSUMO", type: "website", siteName: "PyxiSUMO",
    description: "스모 반즈케·예상 반즈케·선수 성적 · 大相撲の番付・予想番付・力士の成績 · Sumo banzuke, predictions and records",
    ...shareImage(),
  },
  twitter: { card: "summary_large_image", title: "PyxiSUMO", ...shareImage() },
};

type Intro = { lg: "ko" | "ja" | "en"; head: string; lead: string; items: [string, string][]; note: string };

/** 세 언어의 짧은 소개 — 항목은 [그 언어 페이지 경로, 설명] / 三言語の短い紹介 — 項目は [パス, 説明] */
const INTRO: Intro[] = [
  {
    lg: "ko", head: "PyxiSUMO는 어떤 사이트인가요",
    lead: "일본 대스모(大相撲)의 반즈케와 성적을 9개 언어로 정리한 개인 팬 사이트입니다.",
    items: [
      ["yosou", "예상 반즈케 — 다음 대회 반즈케를 성적으로 예측"],
      ["", "현재 반즈케와 지난 대회 반즈케"],
      ["today", "오늘의 대전과 우승 경쟁"],
      ["rikishi", "선수 프로필·성적과 역대 상대전적"],
      ["heya", "헤야(소속 도장)와 출신지별 선수"],
      ["guide", "처음 보는 분을 위한 스모 기초 지식"],
    ],
    note: "일본스모협회와 관계없는 비공식 사이트입니다.",
  },
  {
    lg: "ja", head: "PyxiSUMO について",
    lead: "大相撲の番付と成績を9言語でまとめた、個人運営のファンサイトです。",
    items: [
      ["yosou", "予想番付 — 次の場所の番付を成績から予想"],
      ["", "現在の番付と過去の場所の番付"],
      ["today", "本日の取組と優勝争い"],
      ["rikishi", "力士のプロフィール・成績と対戦成績"],
      ["heya", "部屋と出身地別の力士"],
      ["guide", "はじめての人のための相撲の基礎知識"],
    ],
    note: "日本相撲協会とは関係のない非公式サイトです。",
  },
  {
    lg: "en", head: "What is PyxiSUMO?",
    lead: "A fan site, run by an individual, that presents professional sumo (大相撲) rankings and results in nine languages.",
    items: [
      ["yosou", "Predicted banzuke — a forecast of the next tournament's rankings"],
      ["", "The current banzuke and past tournaments"],
      ["today", "Today's bouts and the title race"],
      ["rikishi", "Wrestler profiles, records and head-to-head history"],
      ["heya", "Stables (heya) and wrestlers by birthplace"],
      ["guide", "Sumo basics for newcomers"],
    ],
    note: "Unofficial — not affiliated with the Japan Sumo Association.",
  },
];

export default function Root() {
  return (
    <div className="wrap">
      <div className="page-head">
        <h1>PyxiSUMO</h1>
        <p className="sub">스모의 나침반 · 相撲の羅針盤 · A compass for sumo</p>
      </div>
      <main>
        <section className="root-intro">
          {INTRO.map((it) => (
            <div className="root-intro-col" lang={HTML_LANG[it.lg]} key={it.lg}>
              <h2>{it.head}</h2>
              <p>{it.lead}</p>
              <ul>
                {it.items.map(([p, label]) => <li key={p || "index"}><a href={href(it.lg, p)}>{label}</a></li>)}
              </ul>
              <p className="note">{it.note}</p>
            </div>
          ))}
        </section>

        <h2 className="root-lang-h">{["ko", "ja", "en"].map((lg) => t("언어를 고르세요", lg as "ko")).join(" · ")}</h2>
        <div className="cards">
          {/* 언어마다 그 언어로 '언어를 고르세요' 를 함께 / 言語ごとにその言語で「言語を選んでください」を添える */}
          {LANGS.map((lg) => (
            <a className="card" href={href(lg, "")} hrefLang={HTML_LANG[lg]} lang={HTML_LANG[lg]} data-lang={lg} key={lg}>
              <div className="t">{LANG_LABEL[lg]}</div><div className="m">{t("언어를 고르세요", lg)}</div>
            </a>
          ))}
        </div>
      </main>
      <script src={asset("assets/lang-suggest.js")}></script>
    </div>
  );
}
