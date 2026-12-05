# PyxiSUMO — Claude 작업 안내 / Claude 作業ガイド

스모 반즈케·예상 반즈케·선수 성적 사이트 **https://pyxisumo.win** 의 새 판(Java + TypeScript).
相撲の番付・予想番付・力士成績サイト **pyxisumo.win** の新しい版（Java + TypeScript）。

## 사용자와 답변 방식 / ユーザーと回答のしかた

- 사용자: **JO**. 답변은 작업 중 짧은 안내까지 모두 **한국어로만** 씁니다. 영어·일본어 번역을 덧붙이지 않습니다 (2026-12-04 요청). 코드 주석·문서는 지금처럼 한국어·일본어 함께.
- 쉬운 말로. 전문용어는 줄이고, 결과·지금 상태·JO 님이 할 일 순서로 짧게.
- JO 님이 정해야 할 것은 **번호 선택지**로 묻습니다.
- **개선·추가·수정·삭제 제안은 Claude 가 먼저 생각해서 알린다** (2026-12-06 요청). 작업이 끝날 때마다, 그리고 Search Console·사이트를 볼 때 눈에 띈 것을 우선순위와 함께 짧게 제안한다.
- 비밀값(토큰·비밀번호·`.env` 내용·Cloudflare 계정 메일)은 채팅·로그·커밋에 남기지 않습니다.
- 화면 조작(computer use)은 꼭 필요할 때만, 허가를 받고. 거절되면 JO 님이 직접 할 순서를 적어 드립니다.
- 커밋은 해도 되지만 **GitHub 푸시는 JO 님이 IntelliJ 에서** 하는 것이 기본입니다.

## 구성 / 構成

| 곳 | 내용 |
|---|---|
| `C:\dev\pyxisumo` | 이 저장소. GitHub 비공개 `YunhoJO-Pyxis/pyxisumo-app` (main) |
| `C:\pyxisumo` | 옛 파이썬판 — 건드리지 않음 (2026-12-03 부터 멈춤) |
| `core/` | 순수 Java 규칙 (지위·이름 표기·승진 조건·예측) |
| `app/` | Spring Boot — Sumo-API 수집, DB, 명령, `web/data` 내보내기 |
| `web/` | Next.js + React — 정적 HTML 을 `web/out` 에 만듦 (9개 언어, 약 7,700 페이지) |
| `docker/` | 내 PC 의 PostgreSQL (localhost:5433) |
| `server/windows/cycle.ps1` | 노트북 자동 갱신·공개 본체 (작업 스케줄러: 10분마다 + 매일 05:40) |
| `server/*.sh` | 나중의 미니 PC(Ubuntu)용 |
| `docs/01~07` | 설치, 전환 계획, 로컬 환경, Java 구조, 24시간 운영, 보안·광고, GitHub |

**자동 갱신은 GitHub Actions** (`.github/workflows/auto.yml` → `server/gh-cycle.sh`, 2026-12-05~): 10분마다 ingest-auto, 매일 05:40 ingest-daily, main 에 코드를 올리면 다시 빌드·공개. DB 는 Supabase (Secret `DATABASE_URL`), 올리기는 Secret `CLOUDFLARE_API_TOKEN`. 저장소는 공개. GitHub 자체 예약은 자주 빠져서 **Cloudflare Worker `pyxisumo-cron`** (기록: `server/pyxisumo-cron.js`, 비밀값 GH_TOKEN)이 10분마다·매일 05:40 에 workflow_dispatch 로 부른다. 노트북 작업 스케줄러(L11)는 켜지 않는다 — 같은 DB 에 둘이 쓰게 된다.

**DB 는 실행마다 복사본으로** (2026-12-05~): Supabase 무료 한도는 egress(읽어 가는 양) 월 5GB 인데, 화면 자료 한 번에 수십 MB 를 읽어서 대회 중 10분마다 하면 하루 만에 넘는다. 그래서 GitHub 캐시(`build/dbcache/db.dump`)의 DB 를 실행 안의 PostgreSQL 18 에 넣어 읽고 쓰고, Supabase 에는 **daily 때 하루 한 번 통째로 백업**한다 (쓰기는 한도 밖). 백업은 basho·banzuke_entry·torikumi·rikishi 수가 Supabase 보다 줄었으면 하지 않는다. 노트북에서 Supabase 를 고쳤으면(L14) Actions → Run workflow 에서 **reload** 를 켜고 한 번 돌린다 — 안 그러면 다음 daily 가 덮어쓴다. 사용량: Supabase → Organization → Usage.

흐름: Sumo-API → Java → DB(PostgreSQL, Docker) → `web/data`(JSON) → Next.js 빌드 → `web/out` → **Cloudflare Pages (pyxisumo.win)**.
방문자는 Cloudflare 만 봅니다. 노트북이 잠들어도 사이트는 마지막 공개판으로 보입니다.

## 자주 쓰는 것 / よく使うもの

- `L10_공개하기.bat` — DB → 화면 자료 → 빌드(약 12분) → Cloudflare 에 올리기 (손으로 바로)
- `L11/L12/L13` — 자동 갱신 켜기 / 끄기 / 기록 보기. 기록: `build\auto\log\YYYY-MM-DD.log`, 상태: `build\auto\status.txt`
- `L1/L9` — DB 켜기/끄기, `L6` — 미리보기 http://localhost:3000/ko/
- `J1_빌드와테스트.bat` — Gradle 빌드 + 테스트
- 웹 타입 검사: `web` 에서 `npx tsc --noEmit`

## 외부 서비스 / 外部サービス

- 도메인·호스팅: Cloudflare (Pages, DNS, Web Analytics — 쿠키 없음). www → 루트, HTTPS, DNSSEC 설정 완료
- 광고: Google AdSense (`pub-9192573375469611`, 번호는 `.env` 에서 읽음) — 심사 진행 중
- 검색: Google Search Console

## 지금 상태 (2026-12-04 기준) / 今の状態

- 검색용 페이지 제목 개선(대회 이름에 해, 선수 제목에 「프로필·성적」, 시코나만) — 커밋 `c9b3dbe`, `8d96ab5`. **origin 보다 2개 앞, 푸시 전.**
- 노트북 `web/out` 은 새 제목으로 빌드됨(12/4 19:37). **Cloudflare 올리기는 Ctrl+C 로 끊겨 아직 반영 안 됨.** 사이트는 12/3 23:38 공개판.
- `build\build_now.bat` 는 임시 파일 — 공개가 끝나면 지웁니다.
- 반영 확인: https://pyxisumo.win/ja/yosou/ 의 탭 제목이 `2027年初場所の予想番付 · PyxiSUMO`
- 반영 뒤: Search Console 에서 /ja/, /ko/, /ja/yosou/ 색인 생성 요청
- 다음 일정: **12/21 2027년 하츠 바쇼 반즈케 발표** — 그 전에 노트북을 "전원 연결 시 잠자기 안 함"으로. 미니 PC 이전은 2027년 1월 대회 전 (docs/05).
- 구조화 데이터(JSON-LD)는 효과가 작아 넣지 않기로 함.
