/**
 * 사이트 첫 주소(/) — 언어 고르기. 브라우저 언어에 맞춰 자동으로 넘겨 준다 (assets/lang-redirect.js).
 * サイトの最初のアドレス（/）— 言語の選択。ブラウザの言語に合わせて自動で移動（assets/lang-redirect.js）。
 */
import type { Metadata } from "next";
import { LANGS, LANG_LABEL, t } from "../lib/i18n";
import { asset, href } from "../lib/paths";

export const metadata: Metadata = {
  title: { absolute: "PyxiSUMO" },
  description: "PyxiSUMO — 일본 스모 반즈케와 예측 · 大相撲の番付と予想 · sumo banzuke and predictions",
};

export default function Root() {
  return (
    <div className="wrap">
      <div className="page-head">
        <h1>PyxiSUMO</h1>
        <p className="sub">{LANGS.map((lg) => t("언어를 고르세요", lg)).join(" · ")}</p>
      </div>
      <main>
        <div className="cards">
          {LANGS.map((lg) => (
            <a className="card" href={href(lg, "")} hrefLang={lg} key={lg}><div className="t">{LANG_LABEL[lg]}</div></a>
          ))}
        </div>
      </main>
      <script src={asset("assets/lang-redirect.js")}></script>
    </div>
  );
}
