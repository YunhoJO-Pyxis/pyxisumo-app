/**
 * 모든 페이지의 목록 — Next.js 의 app/ 폴더와 검사 스크립트(scripts/render-check.tsx)가 함께 쓴다.
 * 全ページの一覧 — Next.js の app/ フォルダと検査スクリプト（scripts/render-check.tsx）が共用する。
 *
 * path   언어 안에서의 주소 (끝 '/' 없이) / 言語内のアドレス（末尾 '/' なし）
 * params 만들 페이지의 값들 (없으면 한 장) / 作るページの値（なければ一枚）
 */
import type { ReactNode } from "react";
import type { Lang } from "../lib/i18n";
import type { Meta } from "./Chrome";
import AboutPage, * as about from "./pages/AboutPage";
import BanzukeListPage, * as banzukeList from "./pages/BanzukeListPage";
import BanzukePage, * as banzuke from "./pages/BanzukePage";
import BashoPage, * as basho from "./pages/BashoPage";
import GuidePage, * as guide from "./pages/GuidePage";
import H2hPage, * as h2h from "./pages/H2hPage";
import HeyaPage, * as heya from "./pages/HeyaPage";
import IndexPage, * as index from "./pages/IndexPage";
import OriginPage, * as origin from "./pages/OriginPage";
import * as records from "./pages/RecordsPage";
import RacePage, * as race from "./pages/RacePage";
import HeyaOnePage, * as heyaOne from "./pages/HeyaOnePage";
import PrivacyPage, * as privacy from "./pages/PrivacyPage";
import RikishiPage, * as rikishi from "./pages/RikishiPage";
import TodayPage, * as today from "./pages/TodayPage";
import YosouPage, * as yosou from "./pages/YosouPage";

export type Route = {
  name: string;
  path: (p: string) => string;
  /** 그 언어에서 만들 페이지의 값들 (언어마다 다를 수 있다 — 더한 언어의 선수 페이지) / 言語ごとに異なりうる */
  params: (lg: Lang) => string[];
  meta: (lg: Lang, p: string) => Meta;
  render: (lg: Lang, p: string) => ReactNode;
};

const one = () => [""];

export const ROUTES: Route[] = [
  { name: "index", path: () => "", params: one, meta: (lg) => index.meta(lg), render: (lg) => <IndexPage lg={lg} /> },
  { name: "basho", path: () => "basho", params: one, meta: (lg) => basho.meta(lg), render: (lg) => <BashoPage lg={lg} /> },
  { name: "today", path: () => "today", params: one, meta: (lg) => today.meta(lg), render: (lg) => <TodayPage lg={lg} /> },
  { name: "days", path: (d) => `days/${d}`, params: today.params, meta: (lg, d) => today.dayMeta(lg, d), render: (lg, d) => <today.DayPage lg={lg} day={d} /> },
  { name: "yosou", path: () => "yosou", params: one, meta: (lg) => yosou.meta(lg), render: (lg) => <YosouPage lg={lg} /> },
  { name: "rikishi-search", path: () => "rikishi", params: one, meta: (lg) => rikishi.searchMeta(lg), render: (lg) => <rikishi.SearchPage lg={lg} /> },
  { name: "rikishi", path: (id) => `rikishi/${id}`, params: (lg) => rikishi.params(lg), meta: (lg, id) => rikishi.meta(lg, id), render: (lg, id) => <RikishiPage lg={lg} id={id} /> },
  { name: "origin-list", path: () => "origin", params: one, meta: (lg) => origin.listMeta(lg), render: (lg) => <origin.OriginListPage lg={lg} /> },
  { name: "origin", path: (s) => `origin/${s}`, params: () => origin.params(), meta: (lg, s) => origin.meta(lg, s), render: (lg, s) => <OriginPage lg={lg} slug={s} /> },
  { name: "race", path: () => "race", params: one, meta: (lg) => race.meta(lg), render: (lg) => <RacePage lg={lg} /> },
  { name: "schedule", path: () => "schedule", params: one, meta: (lg) => records.scheduleMeta(lg), render: (lg) => <records.SchedulePage lg={lg} /> },
  { name: "records", path: () => "records", params: one, meta: (lg) => records.recordsMeta(lg), render: (lg) => <records.RecordsPage lg={lg} /> },
  { name: "records-yusho", path: () => "records/yusho", params: one, meta: (lg) => records.yushoMeta(lg), render: (lg) => <records.YushoPage lg={lg} /> },
  { name: "records-yokozuna", path: () => "records/yokozuna", params: one, meta: (lg) => records.yokozunaMeta(lg), render: (lg) => <records.YokozunaPage lg={lg} /> },
  { name: "h2h", path: () => "h2h", params: one, meta: (lg) => h2h.meta(lg), render: (lg) => <H2hPage lg={lg} /> },
  { name: "heya", path: () => "heya", params: one, meta: (lg) => heya.meta(lg), render: (lg) => <HeyaPage lg={lg} /> },
  { name: "heya-one", path: (s) => `heya/${s}`, params: () => heyaOne.params(), meta: (lg, s) => heyaOne.meta(lg, s), render: (lg, s) => <HeyaOnePage lg={lg} slug={s} /> },
  { name: "banzuke-list", path: () => "banzuke", params: one, meta: (lg) => banzukeList.meta(lg), render: (lg) => <BanzukeListPage lg={lg} /> },
  { name: "banzuke", path: (b) => `banzuke/${b}`, params: banzuke.params, meta: (lg, b) => banzuke.meta(lg, b), render: (lg, b) => <BanzukePage lg={lg} bid={b} /> },
  { name: "guide", path: () => "guide", params: one, meta: (lg) => guide.meta(lg), render: (lg) => <GuidePage lg={lg} /> },
  { name: "about", path: () => "about", params: one, meta: (lg) => about.meta(lg), render: (lg) => <AboutPage lg={lg} /> },
  { name: "privacy", path: () => "privacy", params: one, meta: (lg) => privacy.meta(lg), render: (lg) => <PrivacyPage lg={lg} /> },
];
