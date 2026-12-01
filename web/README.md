# PyxiSUMO 화면 (Next.js · React · TypeScript)

설치·실행 순서는 [../docs/03_로컬환경_수순서.md](../docs/03_로컬환경_수순서.md) 를 보세요.
インストール・実行の手順は ../docs/03_로컬환경_수순서.md を参照。

| 명령 / コマンド | 하는 일 / 内容 |
|---|---|
| `npm install` | 부품 설치 (처음 한 번) / 部品のインストール（初回） |
| `npm run build` | `data/` → `out/` 정적 사이트 (prebuild → next build → finalize) |
| `npm run preview` | `out/` 를 http://localhost:3000 으로 |
| `npm run check` | Next.js 없이 모든 페이지를 빠르게 그려 검사 (`check-out/`) / 全ページを素早く描いて検査 |
| `npm run dev` | 개발용 (고치는 즉시 반영) / 開発用（修正が即反映） |
| `npm run typecheck` | TypeScript 형식 검사 / 型チェック |

`data/` 는 Java 의 `export-site` 가 만든다 (`../L3_사이트자료만들기.bat`).
`data/` は Java の `export-site` が作る。

```
data/manifest.json                 만든 시각·지금 대회 / 作成時刻・現在の場所
data/api/basho.json                = GET /api/basho
data/api/basho/202611/banzuke.json = GET /api/basho/202611/banzuke   …
```

페이지는 `src/lib/api.ts` 의 `Api.이름(...)` 으로 읽는다. 자료의 모양(`XxxDto`)은 Java 의 `dto/XxxDto.java` 와 같은 이름·같은 필드다.
ページは `src/lib/api.ts` の `Api.名前(...)` で読む。データの形（`XxxDto`）は Java の `dto/XxxDto.java` と同じ名前・同じフィールド。
