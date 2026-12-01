/**
 * Java 가 내보낸 자료(web/data)를 읽는다 — 화면은 DB 에 직접 닿지 않는다.
 * Java が書き出したデータ（web/data）を読む — 画面は DB に直接触れない。
 *
 *   read("basho/202609/banzuke")  → data/api/basho/202609/banzuke.json
 *                                   (= 서버 모드의 GET /api/basho/202609/banzuke)
 *
 * 무엇을 읽을 수 있는지는 api.ts 의 Api 에 모여 있다 (페이지는 read 대신 Api.이름(...) 을 쓴다).
 * 何を読めるかは api.ts の Api にまとまっている（ページは read の代わりに Api.名前(...) を使う）。
 * 빌드 중에만 쓰인다 (브라우저로 가지 않는다). / ビルド中だけ使われる（ブラウザへは行かない）。
 */
import fs from "node:fs";
import path from "node:path";

export const DATA_DIR = process.env.PYXISUMO_DATA || path.join(process.cwd(), "data");

const cache = new Map<string, unknown>();

/**
 * data/api/{apiPath}.json 을 읽는다 (한 번 읽은 것은 기억). 파일이 없으면 무엇을 하면 되는지 알려 주고 멈춘다.
 * data/api/{apiPath}.json を読む（一度読んだものは覚える）。ファイルがなければ何をすればよいか知らせて止まる。
 */
export function read<T>(apiPath: string): T {
  if (cache.has(apiPath)) return cache.get(apiPath) as T;
  const file = path.join(DATA_DIR, "api", `${apiPath}.json`);
  if (!fs.existsSync(file)) {
    throw new Error(
      `자료 파일이 없습니다 / データファイルがありません: ${file}\n` +
        "  → Java 로 'export-site' 를 먼저 실행하세요 (L3_사이트자료만들기.bat).\n" +
        "  → 先に Java の 'export-site' を実行してください（L3_사이트자료만들기.bat）。",
    );
  }
  const data = JSON.parse(fs.readFileSync(file, "utf-8")) as T;
  cache.set(apiPath, data);
  return data;
}

export type Manifest = { generated: string; gen_time: string; current: string; files: string[] };

let manifest: Manifest | null = null;
export function readManifest(): Manifest {
  if (!manifest) {
    const file = path.join(DATA_DIR, "manifest.json");
    if (!fs.existsSync(file)) {
      throw new Error(`자료가 없습니다 / データがありません: ${file} — export-site 를 먼저 / export-site を先に`);
    }
    manifest = JSON.parse(fs.readFileSync(file, "utf-8")) as Manifest;
  }
  return manifest;
}
