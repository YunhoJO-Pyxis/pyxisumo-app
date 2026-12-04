/**
 * 빌드 전에 public/ 에 파일을 만든다 ('npm run build' 가 자동으로 먼저 부른다).
 * ビルド前に public/ にファイルを作る（'npm run build' が自動で先に呼ぶ）。
 *
 *   public/assets/{ko,ja,en}/search.js · h2h.js · results.js   그 언어의 글자를 채운 스크립트 / その言語の文字を入れたスクリプト
 *   public/h2h/<번호>.json   선수별 역대 대전 (세 언어 공용) / 力士別の対戦（三言語共用）
 *   public/live.json         자료 시각·지금 대회 (감시용) / データ時刻・現在の場所（監視用）
 *   public/robots.txt
 *   public/CNAME             PYXISUMO_DOMAIN 이 있을 때 / PYXISUMO_DOMAIN があるとき
 *   public/ads.txt           PYXISUMO_ADSENSE_PUB 이 있을 때 / PYXISUMO_ADSENSE_PUB があるとき
 */
import fs from "node:fs";
import path from "node:path";
import { readManifest } from "../src/lib/db";
import { H2H_TEXTS, LANGS, RESULTS_TEXTS, SEARCH_TEXTS, t, type Lang } from "../src/lib/i18n";
import { resultDay } from "../src/site/pages/BashoPage";
import { collectH2h, h2hMembers } from "../src/site/pages/H2hPage";
import { Api } from "../src/lib/api";
import { recentBoutLines } from "../src/lib/bouts";
import { BASE } from "../src/lib/paths";
import { currentBasho, siteDomain } from "../src/lib/site";

const ROOT = path.resolve(__dirname, "..");
const PUB = path.join(ROOT, "public");

function write(rel: string, text: string) {
  const file = path.join(PUB, rel);
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, text, "utf-8");
}

/** 스크립트의 __TXT_..__ 자리에 그 언어의 글자를 넣는다 / スクリプトの __TXT_..__ にその言語の文字を入れる */
function fill(template: string, texts: Record<string, string>, lg: Lang): string {
  let js = template;
  for (const [token, ko] of Object.entries(texts)) js = js.split(token).join(JSON.stringify(t(ko, lg)));
  return js;
}

function main() {
  const tpl = (name: string) => fs.readFileSync(path.join(ROOT, "src/client", name), "utf-8");
  for (const lg of LANGS) {
    fs.rmSync(path.join(PUB, "assets", lg), { recursive: true, force: true });
    write(`assets/${lg}/search.js`, fill(tpl("search.template.js"), SEARCH_TEXTS, lg));
    write(`assets/${lg}/h2h.js`, fill(tpl("h2h.template.js"), H2H_TEXTS, lg));
    write(`assets/${lg}/results.js`, fill(tpl("results.template.js"), RESULTS_TEXTS, lg));
  }

  // 맞대결 자료 — 지금 반즈케의 모든 선수에게 (아무와도 붙은 적 없으면 {})
  // 対戦データ — 今の番付の全力士に（誰とも対戦がなければ {}）
  fs.rmSync(path.join(PUB, "h2h"), { recursive: true, force: true });
  const h2h = collectH2h();
  let n = 0;
  for (const rid of h2hMembers()) {
    const mine = h2h.per.get(rid) ?? new Map();
    write(`h2h/${rid}.json`, JSON.stringify(Object.fromEntries(mine)));
    n++;
  }

  const m = readManifest();
  const cur = currentBasho();
  // 자료 지문 — 자료가 바뀌었을 때만 달라진다 (다시 만들 필요가 있는지 판단용)
  // データの指紋 — データが変わったときだけ変わる（作り直しが必要かの判断用）
  const fp = Api.findFingerprint(String(cur.id));
  // 대진표가 들어온 가장 늦은 날 (결과가 아직 없어도) / 取組表が入った最も遅い日（結果がまだでも）
  const recent = recentBoutLines(String(cur.id), "ko");
  write("live.json", JSON.stringify({
    stamp: fp && fp.stamp ? String(fp.stamp) : "0",
    basho: String(cur.id), day: recent.length ? recent[recent.length - 1][0] : 0,
    updated: m.gen_time.slice(11, 16), generated: m.generated,
    start: String(cur.startDate ?? ""), end: String(cur.endDate ?? ""), status: String(cur.status ?? ""),
    result_day: resultDay(),
  }));

  // 공개 주소가 있으면 사이트맵 위치도 알려 준다 (sitemap.xml 은 빌드 뒤 finalize 가 만든다)
  // 公開アドレスがあればサイトマップの場所も知らせる（sitemap.xml はビルド後 finalize が作る）
  const site = siteDomain() ? `https://${siteDomain()}${BASE}` : "";
  write("robots.txt", [
    "# PyxiSUMO",
    "# 사람이 보는 페이지는 모두 공개입니다. 검색 로봇도 환영합니다.",
    "User-agent: *",
    "Allow: /",
    "Disallow: /h2h/",
    "",
    "Crawl-delay: 5",
    ...(site ? ["", `Sitemap: ${site}/sitemap.xml`] : []),
    // 다음(Daum) 웹마스터도구 소유 확인 줄 (PYXISUMO_DAUM_ROBOTS) / Daum ウェブマスターツールの所有確認の行
    ...(/^#DaumWebMasterTool:[A-Za-z0-9:_-]{8,200}$/.test(String(process.env.PYXISUMO_DAUM_ROBOTS || "").trim())
      ? ["", String(process.env.PYXISUMO_DAUM_ROBOTS).trim()] : []),
    "",
  ].join("\n"));

  // 자기 도메인 · 광고 (값이 없으면 파일도 없다) / 独自ドメイン · 広告（値がなければファイルもない）
  for (const f of ["CNAME", "ads.txt"]) fs.rmSync(path.join(PUB, f), { force: true });
  const domain = String(process.env.PYXISUMO_DOMAIN || "").trim().toLowerCase()
    .replace(/^https?:\/\//, "").replace(/\/+$/, "");
  if (/^(?=.{4,253}$)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\.)+[a-z]{2,63}$/.test(domain)) write("CNAME", domain + "\n");
  const pub = String(process.env.PYXISUMO_ADSENSE_PUB || "").trim().toLowerCase().replace(/^ca-/, "");
  if (/^pub-\d{10,20}$/.test(pub)) write("ads.txt", `google.com, ${pub}, DIRECT, f08c47fec0942fa0\n`);

  console.log(`  prebuild: 스크립트 ${LANGS.length * 3}개 · 맞대결 ${n}개 · 자료 시각 ${m.gen_time}`);
  console.log(`  prebuild: スクリプト ${LANGS.length * 3} · 対戦 ${n} · データ時刻 ${m.gen_time}`);
}

main();
