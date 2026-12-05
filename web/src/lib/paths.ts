/**
 * 주소 만들기 — 모든 페이지 주소는 여기서만 만든다.
 * アドレス作り — すべてのページアドレスはここでだけ作る。
 *
 *   href("ko", "rikishi/123") → "/ko/rikishi/123/"
 *   href("ja", "")            → "/ja/"
 *   href("en", "h2h", "#12-34") → "/en/h2h/#12-34"
 *
 * 끝에 '/' 를 붙이는 것은 next.config.mjs 의 trailingSlash: true 와 맞추기 위해서다
 * (어느 정적 호스팅에서도 '폴더/index.html' 로 열린다).
 * 末尾に '/' を付けるのは next.config.mjs の trailingSlash: true に合わせるため
 * （どの静的ホスティングでも「フォルダ/index.html」として開ける）。
 *
 * 사이트를 하위 경로(예: /pyxisumo)에 올릴 때는 PYXISUMO_BASE_PATH 로 정한다.
 * サイトをサブパス（例: /pyxisumo）に置くときは PYXISUMO_BASE_PATH で指定する。
 */
import type { Lang } from "./i18n";

export const BASE = (process.env.PYXISUMO_BASE_PATH || "").replace(/\/+$/, "");

/** 페이지 주소 / ページのアドレス */
export function href(lg: Lang, path: string, hash = ""): string {
  const p = path.replace(/^\/+|\/+$/g, "");
  return `${BASE}/${lg}/${p ? p + "/" : ""}${hash}`;
}

/** 자산(스크립트·자료 파일) 주소 — 언어와 상관없음 / 資産（スクリプト・データ）のアドレス — 言語に依存しない */
export function asset(path: string): string {
  const p = `${BASE}/${path.replace(/^\/+/, "")}`;
  // 스크립트는 판 번호를 붙인다 — 브라우저가 옛 파일을 몇 시간 붙잡고 있지 않게 (Cloudflare 기본 4시간)
  // スクリプトには版番号を付ける — ブラウザが古いファイルを数時間保持しないように
  return /\.js$/.test(p) && ASSET_VERSION ? `${p}?v=${ASSET_VERSION}` : p;
}

/** 빌드마다 바뀌는 판 번호 (GitHub 커밋 → 없으면 빌드 시각) / ビルドごとの版番号 */
const ASSET_VERSION = (process.env.GITHUB_SHA || "").slice(0, 8) || String(Date.now().toString(36));
