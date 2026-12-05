// 빌드 뒤 마무리 — 'npm run build' 가 next build 다음에 부른다.
// ビルド後の仕上げ — 'npm run build' が next build の次に呼ぶ。
//
// 1) Next.js 가 넣는 자바스크립트(_next/static/chunks, 인라인 스크립트)를 걷어낸다.
//    이 사이트의 페이지는 전부 미리 만든 HTML 이라 React 를 브라우저에서 다시 돌릴 필요가 없다.
//    걷어내야 화면을 움직이는 작은 스크립트(assets/*.js)가 React 와 부딪치지 않고,
//    아래 3)의 엄격한 보안 설정도 지킬 수 있다.
//    Next.js が入れる JavaScript（_next/static/chunks、インラインスクリプト）を取り除く。
//    このサイトのページはすべて事前に作った HTML なので、ブラウザで React を再実行する必要がない。
//    取り除けば画面を動かす小さなスクリプト（assets/*.js）が React とぶつからず、
//    下の 3) の厳しいセキュリティ設定も守れる。
// 2) <html lang> 을 주소에 맞춘다 (/ja/… → ja). / <html lang> をアドレスに合わせる。
// 3) 보안 설정(Content-Security-Policy)을 넣는다 — 파이썬판과 같은 'default-src none'.
//    セキュリティ設定（CSP）を入れる — Python 版と同じ 'default-src none'。
// 4) 걷어낸 자바스크립트가 남긴 파일(.txt 자료, chunks)과 빈 폴더를 지운다. / 不要になったファイルと空フォルダを消す。
// 5) 공개 도메인(PYXISUMO_DOMAIN)이 있으면 검색엔진용 정보 — canonical·hreflang·og:url, sitemap.xml
//    公開ドメインがあれば検索エンジン用の情報 — canonical・hreflang・og:url、sitemap.xml
// 6) Cloudflare Pages 용 보안 머리글 파일(_headers) / Cloudflare Pages 用のセキュリティヘッダーファイル
import fs from "node:fs";
import path from "node:path";


function walk(dir, acc = []) {
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    const p = path.join(dir, e.name);
    if (e.isDirectory()) walk(p, acc);
    else acc.push(p);
  }
  return acc;
}

/**
 * 언어 폴더 → <html lang>·hreflang 값과 og:locale (src/lib/i18n.ts 의 LANGS·HTML_LANG 과 맞출 것)
 * 言語フォルダ → <html lang>・hreflang の値と og:locale（src/lib/i18n.ts の LANGS・HTML_LANG と合わせること）
 */
export const LANG_TAG = { ko: "ko", ja: "ja", en: "en", fr: "fr", es: "es", de: "de", zh: "zh-Hans", mn: "mn", uk: "uk" };
const LOCALE = { ko: "ko_KR", ja: "ja_JP", en: "en_US", fr: "fr_FR", es: "es_ES", de: "de_DE", zh: "zh_TW", mn: "mn_MN", uk: "uk_UA" };
const LANG_DIRS = Object.keys(LANG_TAG);

/** Cloudflare Pages 무료판의 사이트당 파일 수 한도 / Cloudflare Pages 無料版のサイトあたりファイル数上限 */
const FILE_LIMIT = 20000;

/** AdSense 광고 스크립트 주소인가 / AdSense 広告スクリプトのアドレスか */
const ADSENSE_SRC = /^https:\/\/pagead2\.googlesyndication\.com\/pagead\/js\/adsbygoogle\.js\?client=ca-pub-\d+$/;

/**
 * 보안 설정 (CSP).
 * セキュリティ設定（CSP）。
 * - 광고가 없으면: 이 사이트와 글꼴·정해진 통신처만 허락하는 엄격한 설정.
 *   広告なし: このサイトとフォント・決まった通信先だけを許す厳しい設定。
 * - 광고가 있으면: AdSense 는 여러 Google 주소에서 스크립트·이미지·프레임을 불러와 목록으로 묶을 수 없다.
 *   그래서 위험한 것(플러그인·<base> 바꾸기·다른 곳으로 양식 보내기)만 막고, http 는 https 로 올린다.
 *   이 사이트에는 입력란이 없어 스크립트 주입 위험이 낮다.
 *   広告あり: AdSense は多数の Google のアドレスから読み込むため一覧にできない。危険なものだけ止め、http は https に上げる。
 *   このサイトには入力欄がなく、スクリプト注入の危険は低い。
 */
export function csp(connect, ads = false, analytics = webAnalytics()) {
  if (ads) {
    return ["base-uri 'self'", "object-src 'none'", "form-action 'self'", "upgrade-insecure-requests"].join("; ");
  }
  // Cloudflare Web Analytics — Cloudflare 가 전송할 때 끼워 넣는 계측 스크립트와 그 보고처
  // Cloudflare Web Analytics — Cloudflare が配信時に差し込む計測スクリプトとその送信先
  const script = analytics ? ["'self'", CF_BEACON_SCRIPT] : ["'self'"];
  const conn = analytics ? ["'self'", ...connect, CF_BEACON_REPORT] : ["'self'", ...connect];
  return [
    "default-src 'none'",
    "base-uri 'self'",
    "form-action 'none'",
    "img-src 'self' data:",
    "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com",
    "font-src https://fonts.gstatic.com",
    `script-src ${script.join(" ")}`,
    `connect-src ${conn.join(" ")}`,
  ].join("; ");
}

/** Cloudflare Web Analytics 의 스크립트·보고 주소 / スクリプト・送信先のアドレス */
const CF_BEACON_SCRIPT = "https://static.cloudflareinsights.com";
const CF_BEACON_REPORT = "https://cloudflareinsights.com";

/**
 * 방문 통계(Cloudflare Web Analytics)를 쓰는가 — PYXISUMO_ANALYTICS=cloudflare.
 * 계측 스크립트는 Cloudflare 가 전송할 때 자동으로 끼워 넣는다 (대시보드의 Web Analytics 설정).
 * 여기서는 보안 설정이 그것을 막지 않게만 한다. 개인정보 처리방침도 같은 값을 보고 문장을 바꾼다 (src/lib/site.ts).
 * 訪問統計を使うか。計測スクリプトは Cloudflare が配信時に自動で差し込む。ここでは CSP がそれを止めないようにするだけ。
 */
export function webAnalytics() {
  return String(process.env.PYXISUMO_ANALYTICS || "").trim().toLowerCase() === "cloudflare";
}

const esc = (s) => s.replace(/&/g, "&amp;").replace(/"/g, "&quot;").replace(/</g, "&lt;");

/** HTML 한 장을 고친다 / HTML 一枚を直す */
export function finalizeHtml(html, rel) {
  let out = html;
  let removed = 0;

  // 1) 스크립트 — 자료(JSON) 블록과 우리 스크립트(/assets/)는 남기고 나머지를 걷어낸다
  //    スクリプト — データ（JSON）ブロックと自前のスクリプト（/assets/）は残し、それ以外を取り除く
  out = out.replace(/<script\b([^>]*)>([\s\S]*?)<\/script>/gi, (m, attrs) => {
    if (/type\s*=\s*"application\/json"/i.test(attrs)) return m;
    const src = /\bsrc\s*=\s*"([^"]*)"/i.exec(attrs);
    if (src && /\/assets\//.test(src[1]) && !/\/_next\//.test(src[1])) return m;
    if (src && ADSENSE_SRC.test(src[1].replace(/&amp;/g, "&"))) return m;   // AdSense 광고 / AdSense 広告
    removed++;
    return "";
  });
  out = out.replace(/<link\b[^>]*\brel\s*=\s*"(?:preload|modulepreload)"[^>]*\bas\s*=\s*"script"[^>]*\/?>/gi, () => { removed++; return ""; });
  out = out.replace(/<link\b[^>]*\bas\s*=\s*"script"[^>]*\brel\s*=\s*"(?:preload|modulepreload)"[^>]*\/?>/gi, () => { removed++; return ""; });
  out = out.replace(/<link\b[^>]*\brel\s*=\s*"modulepreload"[^>]*\/?>/gi, () => { removed++; return ""; });

  // 2) 언어 / 言語
  const seg = rel.split(/[\\/]/)[0];
  const lang = LANG_TAG[seg] ?? "ko";
  out = out.replace(/<html\b([^>]*)>/i, (m, attrs) => `<html${attrs.replace(/\s*lang="[^"]*"/i, "")} lang="${lang}">`);

  // 3) 보안 설정 — 페이지가 표시해 둔 통신처(pyx-csp-connect)를 더한다
  //    セキュリティ設定 — ページが示した通信先（pyx-csp-connect）を足す
  let connect = [];
  out = out.replace(/<meta\b[^>]*name="pyx-csp-connect"[^>]*\/?>/gi, (m) => {
    const c = /content="([^"]*)"/i.exec(m);
    if (c) connect = c[1].split(/\s+/).filter(Boolean);
    return "";
  });
  out = out.replace(/<meta\b[^>]*http-equiv="Content-Security-Policy"[^>]*\/?>/gi, "");
  const ads = /pagead2\.googlesyndication\.com\/pagead\/js\/adsbygoogle\.js/.test(out);
  const meta = `<meta http-equiv="Content-Security-Policy" content="${esc(csp(connect, ads))}"/>`;
  if (/<meta\s+charSet="utf-8"\s*\/?>/i.test(out)) out = out.replace(/(<meta\s+charSet="utf-8"\s*\/?>)/i, `$1${meta}`);
  else out = out.replace(/<head>/i, `<head>${meta}`);

  // 남은 실행 스크립트가 없는지 / 実行スクリプトが残っていないか
  const left = [...out.matchAll(/<script\b([^>]*)>/gi)].filter(([, a]) =>
    !/type\s*=\s*"application\/json"/i.test(a) && !/\bsrc\s*=\s*"[^"]*\/assets\//i.test(a)
    && !/\bsrc\s*=\s*"https:\/\/pagead2\.googlesyndication\.com\//i.test(a));
  return { html: out, removed, left: left.length };
}

/**
 * 검색엔진용 정보를 <head> 에 넣는다 — 이 페이지의 정식 주소(canonical)와 다른 언어판(hreflang).
 * 検索エンジン用の情報を <head> に入れる — このページの正式なアドレス（canonical）と他言語版（hreflang）。
 *
 * @param rel  out 안의 위치 (ko/rikishi/1/index.html) / out 内の位置
 * @param site 'https://pyxisumo.win' (+ 하위 경로) / （+ サブパス）
 * @returns 이 페이지의 정식 주소 (언어 페이지가 아니면 null) / このページの正式なアドレス（言語ページでなければ null）
 */
export function seoHead(html, rel, site, exists = () => true) {
  const parts = rel.split(/[\\/]/);
  if (parts[parts.length - 1] !== "index.html") return { html, url: null };
  const lang = parts[0];
  if (!LANG_DIRS.includes(lang)) return { html, url: null };
  const inner = parts.slice(1, -1).join("/");
  const at = (lg) => `${site}/${lg}/${inner ? inner + "/" : ""}`;
  const url = at(lang);
  const locale = LOCALE[lang];
  // 다른 언어판은 실제로 있는 것만 (더한 언어에는 없는 선수 페이지가 있다) / 他言語版は実在するものだけ
  const alts = LANG_DIRS.filter((lg) => lg === lang || exists(lg, inner));
  const tags = [
    `<link rel="canonical" href="${esc(url)}"/>`,
    ...alts.map((lg) => `<link rel="alternate" hreflang="${LANG_TAG[lg]}" href="${esc(at(lg))}"/>`),
    // 언어를 모를 때는 언어 고르기 화면(/)으로 / 言語が不明なときは言語選択画面（/）へ
    ...(inner === "" ? [`<link rel="alternate" hreflang="x-default" href="${esc(site + "/")}"/>`] : []),
    `<meta property="og:url" content="${esc(url)}"/>`,
    `<meta property="og:locale" content="${locale}"/>`,
    `<meta property="og:site_name" content="PyxiSUMO"/>`,
  ].join("");
  const out = html
    .replace(/<link\b[^>]*rel="canonical"[^>]*\/?>/gi, "")
    .replace(/<link\b[^>]*rel="alternate"[^>]*hreflang=[^>]*\/?>/gi, "")
    .replace(/<\/head>/i, `${tags}</head>`);
  return { html: out, url };
}

/** sitemap.xml — 모든 페이지의 정식 주소 / 全ページの正式なアドレス */
export function sitemapXml(urls) {
  const body = [...urls].sort().map((u) => `  <url><loc>${esc(u)}</loc></url>`).join("\n");
  return `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${body}\n</urlset>\n`;
}

/**
 * Cloudflare Pages 가 읽는 머리글 파일 (_headers). 다른 곳에 올리면 그냥 무시된다.
 * Cloudflare Pages が読むヘッダーファイル（_headers）。他の場所では無視される。
 */
/**
 * 머리글로 보내는 CSP — 페이지 안의 meta CSP 와 함께 둘 다 지켜진다 (더 좁은 쪽이 이긴다).
 * 그래서 여기에는 모든 페이지를 합친 범위를 둔다: 광고가 없으면 엄격한 설정 + 오늘의 대전이 부르는 Sumo-API.
 * ヘッダーで送る CSP — ページ内の meta CSP と両方守られる（狭い方が勝つ）。全ページを合わせた範囲を置く。
 */
export function headerCsp(ads = false) {
  const base = ads ? csp([], true) : csp(["https://sumo-api.com"], false);
  return `${base}; frame-ancestors 'none'; object-src 'none'`;
}

export function headersFile(ads = false) {
  return [
    "# 보안 머리글 — 모든 페이지 / セキュリティヘッダー — 全ページ",
    "/*",
    // https 로만 (1년) / https のみ（1年）
    "  Strict-Transport-Security: max-age=31536000; includeSubDomains",
    // 파일 종류를 추측하지 않게 / ファイルの種類を推測させない
    "  X-Content-Type-Options: nosniff",
    // 다른 사이트에 주소 전체를 넘기지 않게 / 他サイトにアドレス全体を渡さない
    "  Referrer-Policy: strict-origin-when-cross-origin",
    // 카메라·마이크·위치 등은 쓰지 않는다 / カメラ・マイク・位置情報などは使わない
    "  Permissions-Policy: camera=(), microphone=(), geolocation=(), payment=(), usb=()",
    // 다른 사이트가 이 페이지를 틀(iframe) 안에 넣지 못하게 (클릭 가로채기 막기) / 他サイトの iframe に入れさせない
    "  X-Frame-Options: DENY",
    `  Content-Security-Policy: ${headerCsp(ads)}`,
    // 다른 사이트가 이 사이트의 파일을 몰래 끌어다 쓰지 못하게 / 他サイトがこのサイトのファイルを読み込めないように
    "  Cross-Origin-Resource-Policy: same-origin",
    "  X-Permitted-Cross-Domain-Policies: none",
    // 광고를 누르면 새 창이 열리므로 popups 는 허락 / 広告クリックで新しいウィンドウが開くので popups は許可
    "  Cross-Origin-Opener-Policy: same-origin-allow-popups",
    "",
    "# Next.js 의 CSS — 파일 이름에 내용 지문이 있어 오래 두어도 된다 / ファイル名に内容の指紋があるので長く保存してよい",
    "/_next/static/*",
    "  Cache-Control: public, max-age=31536000, immutable",
    "",
    "# 맞대결 자료 — 검색 결과에 나오지 않게 / 対戦データ — 検索結果に出さない",
    "/h2h/*",
    "  X-Robots-Tag: noindex",
    "",
  ].join("\n");
}

/**
 * 내 PC 미리보기(serve out, L6)도 같은 보안 머리글을 보내게 — serve 가 읽는 serve.json.
 * 개발 환경에서 보안 검사(ZAP 등)를 해도 운영과 같은 결과가 나오도록.
 * PC のプレビュー（serve out）も同じセキュリティヘッダーを送るように — serve が読む serve.json。
 */
export function serveJson(ads = false) {
  const lines = headersFile(ads).split("\n");
  const start = lines.indexOf("/*");
  const headers = [];
  for (const l of lines.slice(start + 1)) {
    if (!l.startsWith("  ")) break;
    const i = l.indexOf(":");
    headers.push({ key: l.slice(2, i).trim(), value: l.slice(i + 1).trim() });
  }
  return JSON.stringify({ headers: [{ source: "**/*", headers }] }, null, 2) + "\n";
}

/** 빈 폴더를 지운다 (안쪽부터) / 空のフォルダを消す（内側から） */
function removeEmptyDirs(dir) {
  let n = 0;
  for (const e of fs.readdirSync(dir, { withFileTypes: true })) {
    if (e.isDirectory()) n += removeEmptyDirs(path.join(dir, e.name));
  }
  if (fs.readdirSync(dir).length === 0) { fs.rmdirSync(dir); n++; }
  return n;
}

/** 공개 주소 'https://도메인/하위경로' — 도메인이 없으면 '' / 公開アドレス — ドメインがなければ '' */
export function siteUrl() {
  const d = String(process.env.PYXISUMO_DOMAIN || "").trim().toLowerCase().replace(/^https?:\/\//, "").replace(/\/+$/, "");
  if (!/^(?=.{4,253}$)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/.test(d)) return "";
  const base = String(process.env.PYXISUMO_BASE_PATH || "").replace(/\/+$/, "");
  return `https://${d}${base}`;
}

function main() {
  const OUT = path.resolve(process.argv[2] || "out");
  if (!fs.existsSync(OUT)) {
    console.error(`[!!] ${OUT} 가 없습니다 — 먼저 next build / ${OUT} がありません — 先に next build`);
    process.exit(1);
  }
  const files = walk(OUT);
  const site = siteUrl();
  const urls = [];
  let pages = 0, removed = 0, bad = 0, gone = 0;
  let anyAds = false;   // 광고가 붙은 페이지가 있으면 머리글 CSP 도 광고용으로 / 広告付きページがあればヘッダー CSP も広告用に
  for (const f of files) {
    const rel = path.relative(OUT, f);
    if (f.endsWith(".html")) {
      const r = finalizeHtml(fs.readFileSync(f, "utf-8"), rel);
      if (/pagead2\.googlesyndication\.com\/pagead\/js\/adsbygoogle\.js/.test(r.html)) anyAds = true;
      if (site) {
        const s = seoHead(r.html, rel, site, (lg, inner) => fs.existsSync(path.join(OUT, lg, inner, "index.html")));
        r.html = s.html;
        if (s.url) urls.push(s.url);
      }
      // 없는 페이지(404)는 검색 결과에 넣지 않는다 / 存在しないページ（404）は検索結果に入れない
      if (/^404(\.html|[\\/]index\.html)$/.test(rel) || /^_not-found[\\/]/.test(rel)) {
        r.html = r.html.replace(/<meta\b[^>]*name="robots"[^>]*\/?>/gi, "").replace(/<head>/i, '<head><meta name="robots" content="noindex"/>');
      }
      fs.writeFileSync(f, r.html, "utf-8");
      pages++;
      removed += r.removed;
      if (r.left) { bad++; console.error(`  [!!] 실행 스크립트가 남음 / 実行スクリプトが残存: ${rel}`); }
    } else if (f.endsWith(".txt") && !/^(robots|ads|security)\.txt$/.test(path.basename(f))) {
      fs.rmSync(f);   // React 화면 자료(RSC) — 이제 쓰지 않는다 / React の画面データ（RSC）— もう使わない
      gone++;
    }
  }
  // 걷어낸 스크립트의 원본(.js) — 어느 페이지도 가리키지 않으면 지운다 (CSS·글꼴은 남긴다)
  // 取り除いたスクリプトの元（.js）— どのページも指していなければ消す（CSS・フォントは残す）
  const nextDir = path.join(OUT, "_next");
  if (fs.existsSync(nextDir)) {
    const used = new Set();
    for (const f of walk(OUT).filter((x) => x.endsWith(".html"))) {
      for (const m of fs.readFileSync(f, "utf-8").matchAll(/\/_next\/[^"'\s)]+/g)) used.add(m[0].split("?")[0]);
    }
    for (const f of walk(nextDir)) {
      if (!f.endsWith(".js")) continue;
      const url = "/" + path.relative(OUT, f).split(path.sep).join("/");
      if (![...used].some((u) => u.endsWith(url))) { fs.rmSync(f); gone++; }
    }
  }
  const emptied = removeEmptyDirs(OUT);
  fs.writeFileSync(path.join(OUT, "_headers"), headersFile(anyAds), "utf-8");
  fs.writeFileSync(path.join(OUT, "serve.json"), serveJson(anyAds), "utf-8");
  if (site) fs.writeFileSync(path.join(OUT, "sitemap.xml"), sitemapXml(urls), "utf-8");
  const total = walk(OUT).length;
  if (site) console.log(`  finalize: 검색엔진용 주소 ${urls.length}개 (${site}) · sitemap.xml / 検索エンジン用アドレス ${urls.length} 件`);
  else console.log("  finalize: PYXISUMO_DOMAIN 이 없어 sitemap·canonical 은 만들지 않음 (내 PC 미리보기용) / ドメイン未設定のため省略");
  if (emptied) console.log(`  finalize: 빈 폴더 ${emptied}개 지움 / 空フォルダ ${emptied} 個を削除`);
  console.log(`  finalize: 페이지 ${pages}장 · 걷어낸 스크립트 ${removed}개 · 지운 파일 ${gone}개 · 남은 파일 ${total}개`);
  console.log(`  finalize: ページ ${pages} · 除去スクリプト ${removed} · 削除ファイル ${gone} · 残りファイル ${total}`);
  if (total > FILE_LIMIT * 0.95) {
    console.error(`  [!!] 파일 ${total}개 — Cloudflare Pages 무료판 한도 ${FILE_LIMIT}개에 가깝거나 넘었습니다 / ファイル ${total} 個 — 上限 ${FILE_LIMIT} に近いか超過`);
  }
  if (bad) {
    console.error(`  [!!] ${bad}장에 실행 스크립트가 남았습니다 / ${bad} ページに実行スクリプトが残りました`);
    process.exit(1);
  }
}

// 직접 실행했을 때만 (render-check 가 함수만 가져다 쓸 때는 돌지 않는다)
// 直接実行したときだけ（render-check が関数だけ使うときは動かない）
if (process.argv[1] && path.basename(process.argv[1]) === "finalize.mjs") main();
