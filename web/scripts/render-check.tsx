/**
 * 빠른 검사 — Next.js 없이 모든 페이지를 한 번씩 그려 본다 ('npm run check').
 * 素早い検査 — Next.js なしで全ページを一度ずつ描いてみる（'npm run check'）。
 *
 *   · 페이지를 그리다 오류가 나는 곳이 없는지 / ページ描画でエラーが出ないか
 *   · 일본어·영어 페이지에 한글이 섞이지 않았는지 / 日本語・英語ページにハングルが混ざっていないか
 *   · 모든 링크가 실제로 있는 페이지를 가리키는지 / すべてのリンクが実在するページを指すか
 *
 * 결과는 check-out/ 에 정적 사이트로 남는다 — 'npx serve check-out' 으로 열어 볼 수 있다.
 * 結果は check-out/ に静的サイトとして残る — 'npx serve check-out' で開ける。
 * (실제 공개용은 'npm run build' 의 out/ 이다 / 実際の公開用は 'npm run build' の out/)
 */
import fs from "node:fs";
import path from "node:path";
import { renderToStaticMarkup } from "react-dom/server";
import { LANGS, MISSING, type Lang } from "../src/lib/i18n";
import { defaultDescription } from "../src/site/Chrome";
import { ROUTES } from "../src/site/routes";
import { finalizeHtml } from "./finalize.mjs";

const ROOT = path.resolve(__dirname, "..");
const OUT = path.resolve(ROOT, process.argv[2] || "check-out");
const esc = (s: string) => s.replace(/&/g, "&amp;").replace(/"/g, "&quot;").replace(/</g, "&lt;").replace(/>/g, "&gt;");

function copyDir(src: string, dst: string) {
  if (!fs.existsSync(src)) return;
  fs.mkdirSync(dst, { recursive: true });
  for (const e of fs.readdirSync(src, { withFileTypes: true })) {
    const s = path.join(src, e.name), d = path.join(dst, e.name);
    if (e.isDirectory()) copyDir(s, d);
    else fs.copyFileSync(s, d);
  }
}

/** Next.js 의 레이아웃과 같은 뼈대 / Next.js のレイアウトと同じ骨組み */
function documentHtml(lg: Lang, body: string, title: string, description: string, connect: string[]): string {
  const head = [
    `<meta charSet="utf-8"/>`,
    `<meta name="viewport" content="width=device-width, initial-scale=1"/>`,
    `<title>${esc(title)} · PyxiSUMO</title>`,
    `<meta name="description" content="${esc(description)}"/>`,
    `<meta name="referrer" content="strict-origin-when-cross-origin"/>`,
    connect.length ? `<meta name="pyx-csp-connect" content="${esc(connect.join(" "))}"/>` : "",
    `<meta property="og:title" content="${esc(title)} · PyxiSUMO"/>`,
    `<meta property="og:description" content="${esc(description)}"/>`,
    `<meta property="og:type" content="website"/>`,
    `<link rel="stylesheet" href="/_check/globals.css"/>`,
  ].join("");
  // 본문 안의 <link precedence> 를 <head> 로 (Next.js/React 가 하는 일) / 本文内の <link precedence> を <head> へ
  const links: string[] = [];
  const bodyNoLinks = body.replace(/<link [^>]*\/?>/g, (m) => { links.push(m.replace(/ data-precedence="[^"]*"/, "")); return ""; });
  return `<!DOCTYPE html><html lang="ko"><head>${head}<link rel="preconnect" href="https://fonts.googleapis.com"/>` +
    `<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin=""/>${links.join("")}` +
    `<script src="/assets/theme.js"></script></head><body>${bodyNoLinks}</body></html>`;
}

function main() {
  fs.rmSync(OUT, { recursive: true, force: true });
  copyDir(path.join(ROOT, "public"), OUT);
  fs.mkdirSync(path.join(OUT, "_check"), { recursive: true });
  fs.copyFileSync(path.join(ROOT, "src/app/globals.css"), path.join(OUT, "_check/globals.css"));

  const made = new Set<string>();
  const errors: string[] = [];
  const hangul: string[] = [];
  let n = 0;
  const t0 = Date.now();
  for (const route of ROUTES) {
    for (const lg of LANGS) {
      for (const p of route.params(lg)) {
        const rel = `${lg}/${route.path(p)}`.replace(/\/$/, "");
        try {
          const m = route.meta(lg, p);
          const body = renderToStaticMarkup(<>{route.render(lg, p)}</>);
          const html = finalizeHtml(documentHtml(lg, body, m.title, m.description || defaultDescription(lg), m.connect ?? []), rel).html;
          const file = path.join(OUT, rel, "index.html");
          fs.mkdirSync(path.dirname(file), { recursive: true });
          fs.writeFileSync(file, html, "utf-8");
          made.add(`/${rel}/`);
          n++;
          if (lg !== "ko") {
            const text = html.replace(/<script[\s\S]*?<\/script>/g, "").replace(/<[^>]+>/g, " ");
            const hit = /[가-힣]+/.exec(text.replace(/한국어/g, ""));
            if (hit) hangul.push(`/${rel}/ — "${hit[0]}"`);
          }
        } catch (e) {
          errors.push(`/${rel}/ — ${(e as Error).stack || e}`);
        }
      }
    }
  }

  // 링크 검사 / リンク検査
  const broken: string[] = [];
  for (const rel of made) {
    const html = fs.readFileSync(path.join(OUT, rel, "index.html"), "utf-8");
    for (const [, href] of html.matchAll(/href="(\/[^"#?]*)/g)) {
      if (href.startsWith("/_check/") || href.startsWith("/assets/")) continue;
      if (!made.has(href) && !fs.existsSync(path.join(OUT, href))) broken.push(`${rel} → ${href}`);
    }
  }

  console.log(`  페이지 ${n}장 · ${((Date.now() - t0) / 1000).toFixed(1)}초 → ${OUT}`);
  console.log(`  ページ ${n} 枚`);
  const report = (title: string, xs: string[]) => {
    if (!xs.length) return;
    console.log(`  [!!] ${title} ${xs.length}건`);
    xs.slice(0, 15).forEach((x) => console.log("     " + x.split("\n").slice(0, 4).join("\n     ")));
  };
  report("그리다 오류 / 描画エラー", errors);
  report("한국어 밖 페이지의 한글 / 韓国語以外のページのハングル", hangul);
  report("없는 곳을 가리키는 링크 / 存在しないリンク", [...new Set(broken)]);
  // 더한 언어에서 번역이 없어 영어로 나간 문장 / 追加言語で翻訳がなく英語のまま出た文
  const missing: string[] = [];
  for (const [lg, xs] of MISSING) for (const x of xs) missing.push(`${lg}: ${x}`);
  report("번역 없음 (영어로 표시됨) / 翻訳なし（英語で表示）", missing);
  if (process.env.PYX_DUMP_MISSING) fs.writeFileSync(process.env.PYX_DUMP_MISSING, JSON.stringify(missing.map((m) => m.slice(m.indexOf(": ") + 2)).filter((v, k, a) => a.indexOf(v) === k), null, 1));
  if (errors.length || hangul.length || broken.length || missing.length) process.exit(1);
  console.log("  [OK] 모두 통과 / すべて合格");
}

main();
