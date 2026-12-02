/**
 * 개인정보 처리방침 (/ko/privacy/) — 무엇을 모으지 않는지, 밖으로 보내지는 정보(외부 송신), 쿠키와 광고, 문의.
 * プライバシーポリシー（/ko/privacy/）— 何を集めないか、外部に送信される情報（外部送信）、Cookie と広告、問い合わせ。
 *
 * 왜 필요한가 / なぜ必要か
 *  - AdSense 정책: 광고를 실으려면 '제3자가 쿠키를 놓고 읽을 수 있다' 는 것을 알리는 개인정보 처리방침이 있어야 한다.
 *    AdSense のポリシー: 広告を載せるには「第三者が Cookie を置いて読むことがある」と知らせるプライバシーポリシーが必要。
 *  - 일본 전기통신사업법의 외부 송신 규율: 이용자의 정보가 어디로·무엇이·왜 보내지는지 알기 쉽게 공표한다.
 *    電気通信事業法の外部送信規律: 利用者の情報がどこへ・何が・なぜ送られるかを分かりやすく公表する。
 *
 * AdSense 줄은 게시자 번호(PYXISUMO_ADSENSE_PUB)를 넣었을 때만 나온다 — 광고가 없는데 광고가 있다고 적지 않으려고.
 * AdSense の行は運営者 ID を入れたときだけ出る — 広告がないのにあると書かないため。
 * 방문 통계 줄도 같은 방식 — PYXISUMO_ANALYTICS=cloudflare 일 때만. / 訪問統計の行も同じ — PYXISUMO_ANALYTICS=cloudflare のときだけ。
 */
import { Fragment } from "react";
import { isCore, trDeep, type CoreLang, type Lang } from "../../lib/i18n";
import { adsenseClient, webAnalytics } from "../../lib/site";
import { Page, type Meta } from "../Chrome";
import { ContactLine } from "./AboutPage";

/** 시행일 — 내용을 바꾸면 함께 바꾼다 / 施行日 — 内容を変えたら一緒に変える */
const EFFECTIVE = "2026-12-02";

type Row = { who: string; url: string; what: string; why: string };
type Text = {
  title: string; sub: string; effective: string;
  noCollectH: string; noCollect: string[];
  sendH: string; sendIntro: string; th: [string, string, string, string];
  rows: Row[]; analyticsRow: Row; adsRow: Row;
  adsH: string; ads: string[]; adsLinks: [string, string][];
  logsH: string; logs: string; logsAnalytics: string;
  changeH: string; change: string;
  contactH: string;
};

const TEXT: Record<CoreLang, Text> = {
  ko: {
    title: "개인정보 처리방침", sub: "이 사이트를 볼 때 어떤 정보가 어디로 가는지 적었습니다.", effective: "시행일",
    noCollectH: "직접 모으는 정보",
    noCollect: [
      "이 사이트에는 회원 가입, 로그인, 입력 양식이 없습니다. 이름·메일 주소 같은 개인정보를 직접 모으지 않습니다.",
      "화면 밝기 설정(시스템·밝게·어둡게)만 보는 사람의 브라우저 안(localStorage)에 저장합니다. 이 값은 어디로도 보내지 않습니다.",
    ],
    sendH: "밖으로 보내지는 정보 (외부 송신)",
    sendIntro: "페이지를 보여 주기 위해, 보는 사람의 브라우저가 아래 곳에 직접 접속합니다. 그때 아래 정보가 그곳으로 보내집니다.",
    th: ["보내는 곳", "보내지는 정보", "목적", "그곳의 개인정보 정책"],
    rows: [
      { who: "Cloudflare, Inc. (사이트 전송·호스팅)", url: "https://www.cloudflare.com/privacypolicy/", what: "IP 주소, 브라우저 정보, 본 페이지 주소, 접속 시각", why: "페이지 전송, 공격 막기" },
      { who: "Google LLC (Google Fonts)", url: "https://policies.google.com/privacy", what: "IP 주소, 브라우저 정보", why: "글꼴 받기" },
      { who: "Sumo-API (sumo-api.com)", url: "https://www.sumo-api.com/", what: "IP 주소, 브라우저 정보 — '오늘의 대전' 에서 '최신 결과 받기' 단추를 누를 때만", why: "최신 경기 결과 받기" },
    ],
    analyticsRow: { who: "Cloudflare, Inc. (Cloudflare Web Analytics — 방문 통계)", url: "https://www.cloudflare.com/privacypolicy/", what: "본 페이지 주소, 들어온 곳(리퍼러), 브라우저·기기 종류, 페이지 표시 속도 (쿠키를 쓰지 않고, 한 사람을 따라가지 않습니다)", why: "많이 보는 페이지와 방문 수 파악, 사이트 개선" },
    adsRow: { who: "Google LLC (Google AdSense) 및 광고 제공 업체", url: "https://policies.google.com/technologies/ads", what: "쿠키·광고 식별자, IP 주소, 브라우저 정보, 본 페이지 주소", why: "광고 표시와 효과 측정, 관심사에 맞춘 광고" },
    adsH: "쿠키와 광고",
    ads: [
      "이 사이트는 Google AdSense 광고를 싣습니다. Google 등 제3자 광고 업체는 쿠키를 써서, 이 사이트와 다른 사이트에 방문한 기록을 바탕으로 광고를 보여 줍니다.",
      "Google 이 광고 쿠키를 쓰기 때문에 Google 과 그 파트너는 이 사이트나 다른 사이트 방문 기록에 맞춘 광고를 보여 줄 수 있습니다.",
      "맞춤 광고는 아래 '광고 설정' 에서 끌 수 있습니다. 다른 광고 업체의 쿠키는 aboutads.info 에서 끌 수 있습니다.",
    ],
    adsLinks: [
      ["Google 광고 설정 (맞춤 광고 끄기)", "https://adssettings.google.com/"],
      ["Google 이 파트너 사이트의 정보를 쓰는 방법", "https://policies.google.com/technologies/partner-sites"],
      ["aboutads.info (다른 광고 업체 끄기)", "https://www.aboutads.info/choices/"],
    ],
    logsH: "접속 기록과 분석",
    logs: "이 사이트는 따로 방문 분석 도구를 쓰지 않습니다. 사이트를 전송하는 Cloudflare 가 보안과 운영을 위해 접속 기록을 남길 수 있습니다.",
    logsAnalytics: "많이 보는 페이지와 방문 수를 알기 위해 Cloudflare Web Analytics 를 씁니다. 쿠키나 브라우저 저장소를 쓰지 않고, IP 주소로 한 사람을 따라가지 않으며, 모은 정보는 합계로만 봅니다. 사이트를 전송하는 Cloudflare 가 보안과 운영을 위해 접속 기록을 남길 수도 있습니다.",
    changeH: "바뀔 때",
    change: "내용을 바꾸면 이 페이지를 고치고 시행일을 새로 적습니다.",
    contactH: "문의",
  },
  ja: {
    title: "プライバシーポリシー", sub: "このサイトを見るとき、どの情報がどこへ送られるかをまとめました。", effective: "施行日",
    noCollectH: "直接集める情報",
    noCollect: [
      "このサイトには会員登録、ログイン、入力フォームがありません。氏名・メールアドレスなどの個人情報を直接集めることはありません。",
      "画面の明るさ設定（システム・明るく・暗く）だけを閲覧者のブラウザ内（localStorage）に保存します。この値はどこにも送りません。",
    ],
    sendH: "外部に送信される情報（外部送信）",
    sendIntro: "ページを表示するため、閲覧者のブラウザが以下の事業者に直接接続します。その際、以下の情報が送信されます。",
    th: ["送信先", "送信される情報", "利用目的", "送信先のプライバシーポリシー"],
    rows: [
      { who: "Cloudflare, Inc.（サイトの配信・ホスティング）", url: "https://www.cloudflare.com/privacypolicy/", what: "IP アドレス、ブラウザの情報、閲覧したページのアドレス、アクセス日時", why: "ページの配信、攻撃の防止" },
      { who: "Google LLC（Google Fonts）", url: "https://policies.google.com/privacy", what: "IP アドレス、ブラウザの情報", why: "フォントの取得" },
      { who: "Sumo-API（sumo-api.com）", url: "https://www.sumo-api.com/", what: "IP アドレス、ブラウザの情報 —「今日の取組」で「最新の結果を取得」ボタンを押したときのみ", why: "最新の取組結果の取得" },
    ],
    analyticsRow: { who: "Cloudflare, Inc.（Cloudflare Web Analytics — アクセス統計）", url: "https://www.cloudflare.com/privacypolicy/", what: "閲覧したページのアドレス、参照元（リファラー）、ブラウザ・端末の種類、ページの表示速度（Cookie を使わず、個人を追跡しません）", why: "よく見られるページと訪問数の把握、サイトの改善" },
    adsRow: { who: "Google LLC（Google AdSense）および広告配信事業者", url: "https://policies.google.com/technologies/ads", what: "Cookie・広告識別子、IP アドレス、ブラウザの情報、閲覧したページのアドレス", why: "広告の表示と効果測定、興味関心に基づく広告" },
    adsH: "Cookie と広告",
    ads: [
      "このサイトは Google AdSense の広告を掲載しています。Google などの第三者配信事業者は Cookie を使用して、このサイトや他のサイトへの過去のアクセス情報に基づいて広告を配信します。",
      "Google が広告 Cookie を使用することにより、Google やそのパートナーは、このサイトや他のサイトへのアクセス情報に基づいて適切な広告を表示できます。",
      "パーソナライズ広告は下の「広告設定」で無効にできます。他の第三者配信事業者の Cookie は aboutads.info で無効にできます。",
    ],
    adsLinks: [
      ["Google の広告設定（パーソナライズ広告を無効にする）", "https://adssettings.google.com/"],
      ["Google によるパートナーサイトの情報の使用", "https://policies.google.com/technologies/partner-sites"],
      ["aboutads.info（他の配信事業者を無効にする）", "https://www.aboutads.info/choices/"],
    ],
    logsH: "アクセス記録と分析",
    logs: "このサイトはアクセス解析ツールを使用していません。サイトを配信する Cloudflare が、セキュリティと運用のためにアクセス記録を残すことがあります。",
    logsAnalytics: "よく見られるページと訪問数を知るため、Cloudflare Web Analytics を使用しています。Cookie やブラウザの保存領域は使わず、IP アドレスで個人を追跡することもなく、集めた情報は集計値としてのみ確認します。サイトを配信する Cloudflare が、セキュリティと運用のためにアクセス記録を残すこともあります。",
    changeH: "変更について",
    change: "内容を変更した場合は、このページを更新し施行日を改めます。",
    contactH: "お問い合わせ",
  },
  en: {
    title: "Privacy policy", sub: "What information goes where when you view this site.", effective: "Effective",
    noCollectH: "Information we collect directly",
    noCollect: [
      "This site has no sign-up, no login and no input forms. We do not directly collect personal information such as names or email addresses.",
      "Only your display setting (system, light, dark) is stored inside your browser (localStorage). It is never sent anywhere.",
    ],
    sendH: "Information sent to third parties",
    sendIntro: "To show the pages, your browser connects directly to the services below, and the following information is sent to them.",
    th: ["Recipient", "Information sent", "Purpose", "Their privacy policy"],
    rows: [
      { who: "Cloudflare, Inc. (delivery and hosting)", url: "https://www.cloudflare.com/privacypolicy/", what: "IP address, browser information, page address, time of access", why: "Delivering pages, blocking attacks" },
      { who: "Google LLC (Google Fonts)", url: "https://policies.google.com/privacy", what: "IP address, browser information", why: "Loading fonts" },
      { who: "Sumo-API (sumo-api.com)", url: "https://www.sumo-api.com/", what: "IP address, browser information — only when you press 'Get latest results' on Today's bouts", why: "Fetching the latest results" },
    ],
    analyticsRow: { who: "Cloudflare, Inc. (Cloudflare Web Analytics — visit statistics)", url: "https://www.cloudflare.com/privacypolicy/", what: "Page address, referrer, browser and device type, page load speed (no cookies, no tracking of individuals)", why: "Knowing which pages are read and how many visits there are, improving the site" },
    adsRow: { who: "Google LLC (Google AdSense) and ad vendors", url: "https://policies.google.com/technologies/ads", what: "Cookies and ad identifiers, IP address, browser information, page address", why: "Showing and measuring ads, interest-based ads" },
    adsH: "Cookies and advertising",
    ads: [
      "This site shows Google AdSense ads. Third-party vendors, including Google, use cookies to serve ads based on your prior visits to this site or other websites.",
      "Google's use of advertising cookies enables it and its partners to serve ads to you based on your visits to this site and/or other sites on the Internet.",
      "You can opt out of personalized advertising in Google's Ads Settings below, and out of other vendors' cookies at aboutads.info.",
    ],
    adsLinks: [
      ["Google Ads Settings (turn off personalized ads)", "https://adssettings.google.com/"],
      ["How Google uses information from partner sites", "https://policies.google.com/technologies/partner-sites"],
      ["aboutads.info (opt out of other vendors)", "https://www.aboutads.info/choices/"],
    ],
    logsH: "Access logs and analytics",
    logs: "This site does not use an analytics tool. Cloudflare, which delivers the site, may keep access logs for security and operation.",
    logsAnalytics: "To see which pages are read and how many visits there are, this site uses Cloudflare Web Analytics. It uses no cookies or browser storage, does not track individuals by IP address, and we only look at aggregate numbers. Cloudflare, which delivers the site, may also keep access logs for security and operation.",
    changeH: "Changes",
    change: "If this policy changes, we will update this page and its effective date.",
    contactH: "Contact",
  },
};

/** 그 언어의 글 — 더한 언어는 영어판을 번역 / その言語の文 — 追加言語は英語版を翻訳 */
function textOf(lg: Lang): Text {
  return isCore(lg) ? TEXT[lg] : trDeep(lg, TEXT.en);
}

export function meta(lg: Lang): Meta {
  const x = textOf(lg);
  return { title: x.title, description: x.sub };
}

export default function PrivacyPage({ lg }: { lg: Lang }) {
  const x = textOf(lg);
  const ads = !!adsenseClient();
  const wa = webAnalytics();
  const rows = [...x.rows, ...(wa ? [x.analyticsRow] : []), ...(ads ? [x.adsRow] : [])];
  return (
    <Page lg={lg} path="privacy" current="">
      <div className="page-head">
        <p className="eyebrow">PyxiSUMO</p>
        <h1>{x.title}</h1>
        <p className="sub">{x.sub} · {x.effective} {EFFECTIVE}</p>
      </div>
      <main className="doc">
        <section className="g-sec"><h2>{x.noCollectH}</h2>{x.noCollect.map((p, n) => <p key={n}>{p}</p>)}</section>
        <section className="g-sec"><h2>{x.sendH}</h2>
          <p>{x.sendIntro}</p>
          {/* 휴대폰에서도 다 보이게 표 대신 목록으로 / スマホでも全部見えるよう表ではなくリストで */}
          <dl className="g-dl">{rows.map((r, n) => (
            <Fragment key={n}>
              <dt>{r.who}</dt>
              <dd>
                {x.th[1]}: {r.what}<br />
                {x.th[2]}: {r.why}<br />
                {x.th[3]}: <a href={r.url} target="_blank" rel="noopener">{r.url.replace(/^https:\/\//, "").replace(/\/$/, "")}</a>
              </dd>
            </Fragment>
          ))}</dl>
        </section>
        {ads ? (
          <section className="g-sec" id="ads"><h2>{x.adsH}</h2>
            {x.ads.map((p, n) => <p key={n}>{p}</p>)}
            <ul className="g-src">{x.adsLinks.map(([label, u]) => (
              <li key={u}><a href={u} target="_blank" rel="noopener">{label}</a></li>
            ))}</ul>
          </section>
        ) : null}
        <section className="g-sec"><h2>{x.logsH}</h2><p>{wa ? x.logsAnalytics : x.logs}</p></section>
        <section className="g-sec"><h2>{x.changeH}</h2><p>{x.change}</p></section>
        <section className="g-sec" id="contact"><h2>{x.contactH}</h2><ContactLine lg={lg} /></section>
      </main>
    </Page>
  );
}
