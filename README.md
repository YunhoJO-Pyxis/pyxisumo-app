# PyxiSUMO — Java 판 (Java 21 · Spring Boot · Gradle)

> **저작권 / 著作権 / Copyright** — 오픈 소스가 아닙니다. 무단 복제·배포·사이트 운영 금지 ([LICENSE](LICENSE)). / オープンソースではありません。無断転載・複製禁止。/ Not open source — all rights reserved, no reuse without permission.


파이썬으로 된 PyxiSUMO 를 Java/Spring(백엔드)과 TypeScript/React(화면)로 옮기는 프로젝트입니다.
Python で書かれた PyxiSUMO を Java/Spring（バックエンド）と TypeScript/React（画面）に移すプロジェクトです。

- **★ 새 판을 내 PC 에서 돌려 보기 (0부터) / 新しい版を自分の PC で動かす（ゼロから）:** [docs/03_로컬환경_수순서.md](docs/03_로컬환경_수순서.md)
- Java 만 설치·세팅 / Java だけの導入: [docs/01_설치와_세팅.md](docs/01_설치와_세팅.md)
- 전환 계획·진행 상황 / 移行計画・進捗: [docs/02_전환계획.md](docs/02_전환계획.md)
- Java 구조와 DB 표 / Java の構成と DB テーブル: [docs/04_자바구조와_DB표보기.md](docs/04_자바구조와_DB표보기.md)
- **★ 미니 PC 24시간 운영 · pyxisumo.win 공개 / ミニ PC で24時間運用・公開:** [docs/05_미니PC_24시간_운영.md](docs/05_미니PC_24시간_운영.md)
- 보안·저작권·광고 점검표 / セキュリティ・著作権・広告: [docs/06_보안_저작권_광고.md](docs/06_보안_저작권_광고.md)
- **GitHub 관리 (비공개 저장소 `pyxisumo-app`) / GitHub での管理:** [docs/07_GitHub_관리.md](docs/07_GitHub_관리.md)

| 폴더 / フォルダ | |
|---|---|
| `C:\dev\pyxisumo` | **이 새 판** / この新しい版 |
| `C:\pyxisumo` | 지금 GitHub 판 (파이썬) — 건드리지 않음 / 今の GitHub 版（Python）— 触らない |

| 코드 보기 / コードを見る | 여는 폴더 / 開くフォルダ |
|---|---|
| 백엔드 (Java) — **IntelliJ IDEA** | `C:\dev\pyxisumo` |
| 프론트엔드 (TypeScript) — **VS Code** | `C:\dev\pyxisumo\web` |

자세한 것은 docs/03 의 5장 / 詳しくは docs/03 の 5 章。

| 더블클릭 / ダブルクリック | 하는 일 / 内容 |
|---|---|
| `J1_빌드와테스트.bat` | 빌드 + 테스트 (파이썬판과 같은지) / ビルド＋テスト（Python 版と同じか） |
| `J2_비교해보기.bat` | **읽기 전용** — Java 수집 결과를 지금 DB 와 비교 / **読み取り専用** — 現在の DB と比較 |
| `J3_장중수집.bat` | 장중 갱신 (DB 에 씀) / 場所中の更新（DB に書く） |
| `J4_매일수집.bat` | 매일 갱신 (DB 에 씀) / 毎日の更新（DB に書く） |
| `J5_예상반즈케.bat` | 예상 반즈케 만들기 (DB 에 씀) / 予想番付を作る（DB に書く） |
| `J6_자동갱신한번.bat` | 자동 갱신 한 바퀴 — 미니 PC 가 10분마다 하는 일 (DB 에 씀) / 自動更新を一回（DB に書く） |
| `J9_서버모드.bat` | 서버 모드 (나중의 미니 PC) / サーバーモード（将来のミニ PC） |
| `L1_DB켜기.bat` | 내 PC 의 PostgreSQL 켜기 (Docker) + `.env` 만들기 / 自分の PC の PostgreSQL を起動＋`.env` 作成 |
| `L2_Supabase에서복사.bat` | (옛 파일 — 파이썬판이 멈춰 이제 쓰지 않음) Supabase → 내 PC DB 복사 / （旧 — Python 版停止のため不要）Supabase → 自分の DB にコピー |
| `L3_사이트자료만들기.bat` | Java: DB → `web\data` (화면용 자료) / 画面用データの書き出し |
| `L4_화면준비.bat` | `web` 에 Next.js 설치 (처음 한 번) / Next.js のインストール（初回のみ） |
| `L5_화면만들기.bat` | 모든 페이지를 `web\out` 에 / 全ページを `web\out` に |
| `L6_미리보기.bat` | http://localhost:3000/ko/ |
| `L7_한번에_자료부터_미리보기.bat` | L3 → L5 → L6 |
| `L8_DB표보기.bat` | 내 PC 의 DB 표 보기 (psql) / 自分の PC の DB テーブルを見る |
| `L9_DB끄기.bat` | DB 끄기 (자료는 남음) / DB 停止（データは残る） |
| `L10_공개하기.bat` | DB → 화면 자료 → 빌드 → Cloudflare Pages 에 올리기 (손으로 바로) / 公開（手動ですぐ） |
| `L11_자동갱신켜기.bat` | 자동 갱신 켜기 — 작업 스케줄러: 10분마다 + 매일 05:40, 바뀌면 자동 공개 / 自動更新オン（10分ごと＋毎日 05:40、変われば自動公開） |
| `L12_자동갱신끄기.bat` | 자동 갱신 끄기 / 自動更新オフ |
| `L13_자동갱신기록보기.bat` | 자동 갱신 상태와 기록 (메모장) / 自動更新の状態と記録（メモ帳） |

> `L1` 이 `.env` 를 만든 뒤로 이 폴더의 Java 명령은 모두 **내 PC 의 DB** 를 씁니다 (Supabase 에 쓰지 않음).
> `L1` が `.env` を作った後、このフォルダの Java コマンドはすべて**自分の PC の DB** を使う（Supabase には書かない）。

```
core/    순수 Java 규칙 (지위·이름 표기·승진 조건·예측 시점 …) / 純粋な Java のルール
app/     Spring Boot — Sumo-API 수집, DB, 명령, 화면용 자료 내보내기, 서버 모드
         収集、DB、コマンド、画面用データの書き出し、サーバーモード
web/     Next.js + TypeScript + React — 화면 (정적 HTML 로 내보냄) / 画面（静的 HTML に書き出す）
docker/  내 PC·미니 PC 의 PostgreSQL / 自分の PC・ミニ PC の PostgreSQL
server/  미니 PC 24시간 운영 (Ubuntu 설정·타이머·백업) / ミニ PC の24時間運用（Ubuntu 設定・タイマー・バックアップ）
docs/    설치 안내, 전환 계획, Java 구조와 DB 표(04) / 導入手順、移行計画、Java の構成と DB テーブル（04）
```

Java(`app/`) 는 **entity · repository · dto · service · controller** 로 나뉩니다 — 그림과 DB 표 목록은 `docs/04_자바구조와_DB표보기.md`.
Java（`app/`）は **entity · repository · dto · service · controller** に分かれています — 図と DB テーブル一覧は docs/04。
