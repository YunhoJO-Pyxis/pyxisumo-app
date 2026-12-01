// Next.js 설정 / Next.js の設定
//
// output: 'export'   서버 없이 올릴 수 있는 정적 파일(out/)로 만든다 / サーバーなしで置ける静的ファイル（out/）を作る
// trailingSlash      /ko/rikishi/123/ → out/ko/rikishi/123/index.html (어느 호스팅에서도 열린다 / どのホスティングでも開ける)
// basePath           하위 경로에 올릴 때만 (PYXISUMO_BASE_PATH=/pyxisumo) / サブパスに置くときだけ
//
// typescript.ignoreBuildErrors
//   타입 검사는 'npm run typecheck' 로 따로 한다. 화면이 올바른지는 'npm run check' 와
//   파이썬판 비교로 확인했으므로, 타입 경고 하나로 빌드 전체가 멈추지 않게 한다.
//   型チェックは 'npm run typecheck' で別に行う。画面の正しさは 'npm run check' と
//   Python 版との比較で確認したので、型の警告一つでビルド全体が止まらないようにする。
const basePath = (process.env.PYXISUMO_BASE_PATH || "").replace(/\/+$/, "");

/** @type {import('next').NextConfig} */
const nextConfig = {
  output: "export",
  trailingSlash: true,
  basePath: basePath || undefined,
  images: { unoptimized: true },
  poweredByHeader: false,
  reactStrictMode: true,
  typescript: { ignoreBuildErrors: true },
  // 선수 페이지가 수천 장이라 한 번에 만드는 일꾼 수를 조금 줄인다 (메모리 절약)
  // 力士ページが数千枚あるので同時に作るワーカー数を少し減らす（メモリ節約）
  experimental: { cpus: 4 },
};

export default nextConfig;
