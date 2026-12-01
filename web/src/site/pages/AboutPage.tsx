/**
 * 사이트 소개 (/ko/about/) — 무엇을 하는 사이트인지, 비공식이라는 것, 자료 출처, 예측, 저작권, 문의.
 * サイトについて（/ko/about/）— 何をするサイトか、非公式であること、データの出典、予想、著作権、問い合わせ。
 *
 * 광고 심사(AdSense)와 이용자 모두가 '누가 무엇을 근거로 만든 사이트인가' 를 알 수 있게 하는 페이지다.
 * 広告審査（AdSense）と利用者の両方が「誰が何を根拠に作ったサイトか」を分かるようにするページ。
 */
import type { ReactNode } from "react";
import { isCore, t, trDeep, type CoreLang, type Lang } from "../../lib/i18n";
import { href } from "../../lib/paths";
import { contact } from "../../lib/site";
import { Page, type Meta } from "../Chrome";

type Text = {
  eyebrow: string; title: string; sub: string;
  whatH: string; what: string[];
  unofficialH: string; unofficial: string;
  sourcesH: string; sumoApi: string; sumoApiCredit: string; refs: string; guideLink: string;
  updateH: string; update: string;
  yosouH: string; yosou: string;
  rightsH: string; rights: string[];
  contactH: string; contactMail: string; contactUrl: string; contactNone: string; contactUrlLabel: string;
  privacyLink: string;
};

const TEXT: Record<CoreLang, Text> = {
  ko: {
    eyebrow: "PyxiSUMO", title: "사이트 소개", sub: "이 사이트가 무엇이고, 무엇을 근거로 만들어지는지 적었습니다.",
    whatH: "무엇을 하는 사이트인가",
    what: [
      "PyxiSUMO는 일본 대스모(大相撲)의 반즈케(番付)·성적·대전 결과를 한국어·일본어·영어·프랑스어·스페인어·독일어·중국어(번체)·몽골어·우크라이나어, 9개 언어로 정리해 보여 주는 개인 팬 사이트입니다.",
      "대회 중의 우승 경쟁, 날짜별 대전, 선수별 성적 이력과 상대 전적, 출신지별 선수, 다음 대회 반즈케 예측을 한곳에서 볼 수 있게 했습니다.",
      "프랑스어·스페인어·독일어·중국어·몽골어·우크라이나어판에는 세키토리(쥬료 이상)를 지낸 선수의 페이지가 있고, 그 밖의 선수는 영어 페이지로 이어집니다. 선수 이름은 중국어판은 한자, 나머지는 로마자로 적습니다.",
    ],
    unofficialH: "비공식 사이트입니다",
    unofficial: "PyxiSUMO는 개인이 운영하는 비공식 사이트이며, 공익재단법인 일본스모협회(日本相撲協会)나 그 밖의 어떤 단체와도 관계가 없습니다. 공식 정보는 일본스모협회 공식 사이트에서 확인해 주세요.",
    sourcesH: "자료 출처",
    sumoApi: "반즈케·성적·대전·선수 정보는 Sumo-API가 공개하는 자료를 받아 씁니다.",
    sumoApiCredit: "Sumo data provided by Sumo-API.com",
    refs: "제도 설명(정원, 지위 이름 등)은 일본스모협회 공식 사이트와 위키백과를 참고해 이 사이트가 직접 정리한 글입니다. 참고한 곳은 기초 지식 페이지 끝에 적었습니다.",
    guideLink: "스모 기초 지식 — 출처",
    updateH: "갱신",
    update: "대회 기간에는 약 10분마다, 그 밖에는 하루 한 번 자료를 다시 받아 페이지를 새로 만듭니다. 공식 발표보다 늦거나 다를 수 있습니다.",
    yosouH: "반즈케 예측에 대해",
    yosou: "예측은 지난 반즈케 변화를 학습한 이 사이트의 계산이며, 공식 발표가 아닙니다. 실제 반즈케는 일본스모협회 심판부가 편성합니다.",
    rightsH: "저작권",
    rights: [
      "이 사이트의 글·디자인·예측 결과의 저작권은 PyxiSUMO 운영자에게 있습니다.",
      "선수 이름, 지위, 승패 같은 사실 정보는 누구의 저작물도 아닙니다. 이 사이트는 사진·로고·다른 사이트의 글을 쓰지 않습니다.",
      "잘못된 내용이나 권리 침해가 있으면 아래로 알려 주세요. 확인하는 대로 고치거나 내립니다.",
    ],
    contactH: "문의",
    contactMail: "메일:", contactUrl: "문의 양식:", contactUrlLabel: "문의 양식 열기",
    contactNone: "문의 창구는 준비 중입니다.",
    privacyLink: "개인정보 처리방침",
  },
  ja: {
    eyebrow: "PyxiSUMO", title: "サイトについて", sub: "このサイトが何で、何を根拠に作られているかをまとめました。",
    whatH: "どんなサイトか",
    what: [
      "PyxiSUMO は、大相撲の番付・成績・取組結果を、韓国語・日本語・英語・フランス語・スペイン語・ドイツ語・中国語（繁体字）・モンゴル語・ウクライナ語の9言語でまとめて見せる個人のファンサイトです。",
      "場所中の優勝争い、日別の取組、力士ごとの成績の履歴と対戦成績、出身地別の力士、次の場所の番付予想を一か所で見られるようにしました。",
      "フランス語・スペイン語・ドイツ語・中国語・モンゴル語・ウクライナ語版には関取（十両以上）経験者の力士ページがあり、それ以外の力士は英語ページにつながります。力士名は中国語版では漢字、その他ではローマ字で表記します。",
    ],
    unofficialH: "非公式サイトです",
    unofficial: "PyxiSUMO は個人が運営する非公式サイトで、公益財団法人日本相撲協会およびその他の団体とは関係ありません。公式情報は日本相撲協会の公式サイトでご確認ください。",
    sourcesH: "データの出典",
    sumoApi: "番付・成績・取組・力士の情報は、Sumo-API が公開するデータを利用しています。",
    sumoApiCredit: "Sumo data provided by Sumo-API.com",
    refs: "制度の説明（定員、地位の名前など）は、日本相撲協会公式サイトとウィキペディアを参考に、このサイトが独自にまとめた文章です。参考先は基礎知識ページの最後に記しています。",
    guideLink: "相撲の基礎知識 — 出典",
    updateH: "更新",
    update: "場所中は約10分ごと、それ以外は1日1回データを取り直してページを作り直します。公式発表より遅れたり異なったりすることがあります。",
    yosouH: "番付予想について",
    yosou: "予想は過去の番付の変化を学習したこのサイトの計算で、公式発表ではありません。実際の番付は日本相撲協会審判部が編成します。",
    rightsH: "著作権",
    rights: [
      "このサイトの文章・デザイン・予想結果の著作権は PyxiSUMO 運営者に帰属します。",
      "力士名・地位・勝敗などの事実情報は誰の著作物でもありません。このサイトは写真・ロゴ・他サイトの文章を使用していません。",
      "誤りや権利侵害がありましたら、下記までお知らせください。確認しだい修正または削除します。",
    ],
    contactH: "お問い合わせ",
    contactMail: "メール:", contactUrl: "お問い合わせフォーム:", contactUrlLabel: "フォームを開く",
    contactNone: "お問い合わせ窓口は準備中です。",
    privacyLink: "プライバシーポリシー",
  },
  en: {
    eyebrow: "PyxiSUMO", title: "About", sub: "What this site is and what it is built from.",
    whatH: "What this site does",
    what: [
      "PyxiSUMO is a fan site run by an individual. It presents the banzuke (rankings), results and bouts of professional sumo (大相撲) in nine languages: Korean, Japanese, English, French, Spanish, German, Chinese (Traditional), Mongolian and Ukrainian.",
      "It brings together the title race during a tournament, bouts by day, each wrestler's record and head-to-head history, wrestlers by birthplace, and a forecast of the next banzuke.",
      "The French, Spanish, German, Chinese, Mongolian and Ukrainian editions have pages for every wrestler who has reached sekitori rank (juryo or higher); other wrestlers link to their English page. Wrestler names are written in kanji in the Chinese edition and in romaji elsewhere.",
    ],
    unofficialH: "This is an unofficial site",
    unofficial: "PyxiSUMO is an unofficial site run by an individual. It is not affiliated with the Japan Sumo Association (日本相撲協会) or any other organization. Please check the Association's official website for official information.",
    sourcesH: "Data sources",
    sumoApi: "Banzuke, results, bouts and wrestler data come from the data published by Sumo-API.",
    sumoApiCredit: "Sumo data provided by Sumo-API.com",
    refs: "Explanations of the system (quotas, rank names and so on) were written by this site with reference to the Japan Sumo Association's official website and Wikipedia. The references are listed at the end of the guide page.",
    guideLink: "Sumo basics — sources",
    updateH: "Updates",
    update: "During a tournament the data is fetched about every 10 minutes, otherwise once a day, and the pages are rebuilt. It may be later than, or differ from, official announcements.",
    yosouH: "About the banzuke forecast",
    yosou: "The forecast is this site's own calculation, learned from past banzuke changes. It is not an official announcement. The actual banzuke is decided by the Japan Sumo Association's judging division.",
    rightsH: "Copyright",
    rights: [
      "The text, design and forecast results on this site are copyright of the PyxiSUMO operator.",
      "Facts such as wrestler names, ranks and results are nobody's copyrighted work. This site does not use photos, logos or text from other sites.",
      "If you find an error or an infringement of your rights, please let us know below. We will correct or remove it once confirmed.",
    ],
    contactH: "Contact",
    contactMail: "Email:", contactUrl: "Contact form:", contactUrlLabel: "Open the form",
    contactNone: "A contact channel is being prepared.",
    privacyLink: "Privacy policy",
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

/** 문의처 한 줄 (PYXISUMO_CONTACT) — 다른 페이지(개인정보 처리방침)도 쓴다 / 問い合わせ先一行 */
export function ContactLine({ lg }: { lg: Lang }): ReactNode {
  const x = textOf(lg);
  const c = contact();
  if (!c) return <p>{x.contactNone}</p>;
  if (c.kind === "mail") return <p>{x.contactMail} <a href={`mailto:${c.value}`}>{c.value}</a></p>;
  return <p>{x.contactUrl} <a href={c.value} target="_blank" rel="noopener">{x.contactUrlLabel}</a></p>;
}

export default function AboutPage({ lg }: { lg: Lang }) {
  const x = textOf(lg);
  return (
    <Page lg={lg} path="about" current="">
      <div className="page-head">
        <p className="eyebrow">{x.eyebrow}</p>
        <h1>{x.title}</h1>
        <p className="sub">{x.sub}</p>
      </div>
      <main className="doc">
        <section className="g-sec"><h2>{x.whatH}</h2>{x.what.map((p, n) => <p key={n}>{p}</p>)}</section>
        <section className="g-sec"><h2>{x.unofficialH}</h2>
          <div className="note"><p>{x.unofficial}</p></div>
          <p><a href="https://www.sumo.or.jp/" target="_blank" rel="noopener">日本相撲協会 (Japan Sumo Association)</a></p>
        </section>
        <section className="g-sec"><h2>{x.sourcesH}</h2>
          <p>{x.sumoApi}</p>
          {/* Sumo-API 이용 조건: 자료를 보여 주는 곳에 출처와 링크 / 利用条件: データを表示する所に出典とリンク */}
          <p><a href="https://www.sumo-api.com/" target="_blank" rel="noopener">{x.sumoApiCredit}</a></p>
          <p>{x.refs} <a href={href(lg, "guide", "#sources")}>{x.guideLink}</a></p>
        </section>
        <section className="g-sec"><h2>{x.updateH}</h2><p>{x.update}</p></section>
        <section className="g-sec"><h2>{x.yosouH}</h2><p>{x.yosou}</p></section>
        <section className="g-sec"><h2>{x.rightsH}</h2>{x.rights.map((p, n) => <p key={n}>{p}</p>)}</section>
        <section className="g-sec" id="contact"><h2>{x.contactH}</h2>
          <ContactLine lg={lg} />
          <p><a href={href(lg, "privacy")}>{t("개인정보 처리방침", lg)}</a></p>
        </section>
      </main>
    </Page>
  );
}
