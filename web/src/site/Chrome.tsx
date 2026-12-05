/**
 * 페이지 뼈대 — 머리(탭·언어·밝기), 본문, 꼬리말, 광고 자리. (파이썬판 build.page)
 * ページの骨組み — ヘッダー（タブ・言語・明るさ）、本文、フッター、広告枠。（Python 版 build.page）
 *
 * <html>·<head> 는 Next.js 의 레이아웃(src/app/layout.tsx)이 만든다. 여기서는 <body> 안쪽만.
 * <html>·<head> は Next.js のレイアウト（src/app/layout.tsx）が作る。ここでは <body> の内側だけ。
 */
import type { ReactNode } from "react";
import { FONT_CSS, HTML_LANG, LANGS, LANG_LABEL, THEME_WORDS, pick3, t, type Lang } from "../lib/i18n";
import { asset, href } from "../lib/paths";
import { adsMode, adsenseClient, adsenseSlot, liveLabel, yosouLabel } from "../lib/site";

/** 탭 목록 — [열쇠, 이름, 경로] / タブ一覧 — [キー, 名前, パス] */
/** 새 메뉴 두 개의 글자 (9개 언어) / 新メニュー二つの文言（9言語） */
const NAV_X: Record<"schedule" | "records", Record<Lang, string>> = {
  schedule: { ko: "대회 일정", ja: "本場所日程", en: "Schedule", fr: "Calendrier", es: "Calendario", de: "Turnierkalender", zh: "赛程", mn: "Тэмцээний хуваарь", uk: "Розклад турнірів" },
  records: { ko: "역대 기록", ja: "歴代記録", en: "Records", fr: "Records", es: "Récords", de: "Rekorde", zh: "历代纪录", mn: "Түүхэн амжилт", uk: "Рекорди" },
};

/** 메뉴 — 많이 찾는 순서 / メニュー — よく見られる順 */
function navItems(lg: Lang): [string, string, string][] {
  return [
    ["", t("현재 반즈케", lg), ""],
    ["yosou", yosouLabel(lg), "yosou"],
    ["today", t("오늘의 대전", lg), "today"],
    ["basho", liveLabel(lg), "basho"],
    ["rikishi", t("선수 검색", lg), "rikishi"],
    ["schedule", NAV_X.schedule[lg], "schedule"],
    ["records", NAV_X.records[lg], "records"],
    ["h2h", t("역대 상대전적 검색", lg), "h2h"],
    ["heya", t("헤야", lg), "heya"],
    ["banzuke", t("지난 대회", lg), "banzuke"],
    ["guide", t("스모 기초 지식", lg), "guide"],
  ];
}

/**
 * 지금 보고 있는 그 페이지의 다른 언어판으로 — 언어가 아홉이라 펼침 목록 (스크립트 없이 <details>).
 * 今見ているページの別言語版へ — 言語が九つあるので開閉リスト（スクリプトなしの <details>）。
 * 그 언어에 이 페이지가 없으면 fallback 경로로 (예: 더한 언어에 없는 선수 페이지 → 선수 검색).
 * その言語にこのページがなければ fallback のパスへ（例: 追加言語にない力士ページ → 力士検索）。
 */
function LangSwitch({ lg, path, langs, fallback }: { lg: Lang; path: string; langs: Lang[]; fallback: string }) {
  return (
    <details className="lang-menu">
      <summary aria-label={t("언어 고르기", lg)} title={t("언어 고르기", lg)}>
        <svg aria-hidden="true" width="14" height="14" viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.3">
          <circle cx="8" cy="8" r="6.5" /><path d="M1.5 8h13M8 1.5c2 2 2.8 4.2 2.8 6.5S10 12.5 8 14.5M8 1.5C6 3.5 5.2 5.7 5.2 8S6 12.5 8 14.5" />
        </svg>
        <span>{LANG_LABEL[lg]}</span>
      </summary>
      <nav className="lang-switch" aria-label={t("언어 고르기", lg)}>
        {LANGS.map((code) => {
          const on = code === lg;
          return (
            <a key={code} href={href(code, langs.includes(code) ? path : fallback)} hrefLang={HTML_LANG[code]} lang={HTML_LANG[code]}
              className={on ? "is-on" : undefined} aria-current={on ? "true" : undefined}>
              {LANG_LABEL[code]}
            </a>
          );
        })}
      </nav>
    </details>
  );
}

/** 화면 밝기 단추 (시스템 → 밝게 → 어둡게) — 글자는 data- 속성으로 넘긴다 (assets/theme.js) */
function ThemeSwitch({ lg }: { lg: Lang }) {
  const attrs: Record<string, string> = {};
  for (const [mode, [labels, aria]] of Object.entries(THEME_WORDS)) {
    attrs[`data-l-${mode}`] = pick3(lg, labels);
    attrs[`data-a-${mode}`] = pick3(lg, aria);
  }
  const aria0 = pick3(lg, THEME_WORDS.system[1]);
  return (
    <button type="button" className="theme-switch" id="theme-switch" aria-label={aria0} title={aria0} {...attrs}>
      {pick3(lg, THEME_WORDS.system[0])}
    </button>
  );
}

/**
 * 광고 자리 (PYXISUMO_ADS 로 고른다 — lib/site.ts 의 adsMode).
 * 広告枠（PYXISUMO_ADS で選ぶ — lib/site.ts の adsMode）。
 *   placeholder  점선 상자만 (위치 확인용) / 点線の箱だけ（位置確認用）
 *   adsense      광고 단위 번호가 있으면 그 자리에 AdSense 광고. 없으면 아무것도 두지 않는다 (자동 광고가 알아서 자리를 고른다)
 *                広告ユニット番号があればその位置に AdSense 広告。なければ何も置かない（自動広告が位置を選ぶ）
 * 단추와 28px 이상 떨어져 있다 (잘못 누르게 만드는 배치는 AdSense 정책 위반).
 * ボタンから28px以上離れている（誤クリックを招く配置は AdSense のポリシー違反）。
 */
export function AdSlot({ lg, slot }: { lg: Lang; slot: "top" | "bottom" }) {
  const mode = adsMode();
  if (mode === "off") return null;
  if (mode === "adsense") {
    const id = adsenseSlot(slot);
    if (!id) return null;
    return (
      <aside className={`ad-slot ad-slot--${slot} ad-live`} aria-label={t("광고", lg)}>
        {/* '광고' 표시 — 본문과 헷갈리지 않게 (AdSense 가 허락하는 표기) / 「広告」表示 — 本文と紛れないように */}
        <span className="ad-label">{t("광고", lg)}</span>
        <ins className="adsbygoogle" style={{ display: "block" }} data-ad-client={adsenseClient()} data-ad-slot={id}
          data-ad-format="auto" data-full-width-responsive="true"></ins>
      </aside>
    );
  }
  const label = t("광고 자리", lg);
  return (
    <aside className={`ad-slot ad-slot--${slot}`} data-ad-slot={slot} aria-label={label}>
      <span>{label} · AD</span>
    </aside>
  );
}

/** 이 페이지에 AdSense 광고 단위가 하나라도 있나 / このページに AdSense 広告ユニットがあるか */
function hasAdUnits(): boolean {
  return adsMode() === "adsense" && !!(adsenseSlot("top") || adsenseSlot("bottom"));
}

export type PageProps = {
  lg: Lang;
  /** 언어 안에서의 이 페이지 경로 ('', 'rikishi/123') — 언어 전환 링크에 쓴다 */
  path: string;
  /** 이 페이지가 있는 언어 (기본: 모두) / このページがある言語（既定: すべて） */
  langs?: Lang[];
  /** 이 페이지가 없는 언어로 바꿀 때 갈 경로 / このページがない言語に切り替えるときのパス */
  fallback?: string;
  /** 눌려 있는 탭 / 押されているタブ */
  current: string;
  /** 생성 시각 줄 (날마다 바뀌는 페이지에만) / 生成時刻の行（毎日変わるページだけ） */
  generated?: string;
  /** 본문 끝에 붙일 스크립트 / 本文の最後に付けるスクリプト */
  scripts?: string[];
  children: ReactNode;
};

export function Page({ lg, path, langs = LANGS, fallback = "", current, generated = "", scripts = [], children }: PageProps) {
  const font = FONT_CSS[lg] ?? FONT_CSS.ko;
  return (
    <>
      {/* 언어마다 다른 글꼴 — React 가 <head> 로 올려 준다 / 言語ごとのフォント — React が <head> へ移す */}
      <link rel="stylesheet" precedence="default"
        href={`https://fonts.googleapis.com/css2?${font}&family=IBM+Plex+Mono:wght@400;500&family=Noto+Serif+JP:wght@700;900&display=swap`} />
      <header className="site-head" id="top">
        <div className="wrap">
          <a className="brand" href={href(lg, "")}><b>PyxiSUMO</b><span>{t("스모의 나침반", lg)}</span></a>
          <nav className="site-nav">
            {navItems(lg).map(([key, label, p]) => (
              <a key={key || "index"} href={href(lg, p)} aria-current={key === current ? "page" : undefined}>{label}</a>
            ))}
          </nav>
          <div className="head-tools"><LangSwitch lg={lg} path={path} langs={langs} fallback={fallback} /><ThemeSwitch lg={lg} /></div>
        </div>
      </header>
      <div className="wrap">
        <AdSlot lg={lg} slot="top" />
        {children}
        <AdSlot lg={lg} slot="bottom" />
        {scripts.map((s) => <script key={s} src={asset(`assets/${s}`)}></script>)}
        {/* 광고 단위를 채우는 작은 스크립트 (인라인 스크립트를 쓰지 않으려고 파일로) / 広告ユニットを埋める小さなスクリプト */}
        {hasAdUnits() ? <script src={asset("assets/ads.js")}></script> : null}
      </div>
      <footer className="site-foot">
        <div className="wrap">
          <p>
            {t("성적·반즈케 데이터 출처:", lg)} <a href="https://www.sumo-api.com/">Sumo-API</a>.{" "}
            {t("대전 결과와 서열은 사실 정보이며, 이 사이트는 그것을 구조화해 제공합니다.", lg)}
          </p>
          <p>{t("예측은 공식 발표가 아닙니다. 반즈케는 일본스모협회(日本相撲協会) 심판부가 편성하며, 매수 변동의 대부분은 성문 규정이 아닌 관례입니다.", lg)}</p>
          <p>{t("PyxiSUMO는 개인이 운영하는 비공식 팬 사이트이며, 일본스모협회(日本相撲協会)와 관계가 없습니다.", lg)}</p>
          <p className="foot-links">
            <a href={href(lg, "about")}>{t("사이트 소개", lg)}</a>
            <span aria-hidden="true"> · </span>
            <a href={href(lg, "privacy")}>{t("개인정보 처리방침", lg)}</a>
          </p>
          {generated ? <p>{generated}</p> : null}
        </div>
      </footer>
      {/* 맨 위로 — 스크립트가 없어도 #top 링크로 동작 / ページトップへ — スクリプトなしでも #top リンクとして動く */}
      <a href="#top" className="to-top" id="to-top" aria-label={t("맨 위로", lg)} title={t("맨 위로", lg)}>
        <svg viewBox="0 0 24 24" width="22" height="22" aria-hidden="true"><path d="M12 5l-7 7h4.5v7h5v-7H19z" fill="currentColor" /></svg>
      </a>
      <script src={asset("assets/page-ui.js")}></script>
    </>
  );
}

/** 페이지 머리 정보 — title 은 'X · PyxiSUMO' 로 붙는다 / ページのメタ情報 */
export type Meta = { title: string; description?: string; connect?: string[]; /** 공유 그림 (public 안의 경로, 예: og/yosou.png) / 共有画像 */ image?: string };

export function defaultDescription(lg: Lang): string {
  return t("{site} — 일본 스모 반즈케와 예측", lg, { site: "PyxiSUMO" });
}
