#!/usr/bin/env bash
# PyxiSUMO 자동 갱신 한 바퀴 — GitHub Actions 가 부른다 (.github/workflows/auto.yml).
# 서버도 노트북도 없이, GitHub 의 클라우드에서 수집 → 화면 자료 → 빌드 → Cloudflare Pages 공개.
# PyxiSUMO 自動更新の一巡 — GitHub Actions が呼ぶ。サーバーもノート PC もなしで、
# GitHub のクラウドで収集 → 画面データ → ビルド → Cloudflare Pages へ公開。
#
#   gh-cycle.sh tick            10분마다: ingest-auto (반즈케 발표 기다림 · 대회 중 · 대회 뒤 3일). 바뀌었을 때만 공개
#                               10分ごと: ingest-auto。変わったときだけ公開
#   gh-cycle.sh daily           매일 05:40 (일본·한국 시각): ingest-daily → 자료가 바뀌었으면 공개
#                               毎日 05:40: ingest-daily → データが変わっていれば公開
#   gh-cycle.sh publish [force] 화면 자료만 다시 만들어 공개 (코드를 고쳐 main 에 올렸을 때는 force)
#                               画面データだけ作り直して公開（コードを直して main に上げたときは force）
#
# '지금 사이트에 올라간 자료' 는 사이트의 /data-hash.txt 로 안다 — 상태 파일을 따로 두지 않는다.
# 「今サイトにあるデータ」はサイトの /data-hash.txt で分かる — 状態ファイルを別に持たない。
#
# 필요한 값 (GitHub → Settings → Secrets and variables → Actions):
#   DATABASE_URL          Supabase 접속 주소 (Secret)
#   CLOUDFLARE_API_TOKEN  Cloudflare Pages 올리기 권한 토큰 (Secret)
# 그 밖의 공개 설정 (도메인·광고 번호 등)은 auto.yml 의 env 에 있다 — 모두 사이트에 그대로 보이는 값이다.
set -euo pipefail

MODE="${1:-tick}"
FORCE="${2:-}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
JAR="$ROOT/app/build/libs/pyxisumo.jar"
DATA="$ROOT/web/data"

log() { echo "[$(date '+%F %T %Z')] $*"; }
java_run() { java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "$JAR" "$@"; }

[ -f "$JAR" ] || { log "[!!] $JAR 가 없습니다 / ありません"; exit 1; }
DATABASE_URL="$(printf '%s' "${DATABASE_URL:-}" | tr -d '[:space:]')"
export DATABASE_URL
[ -n "${DATABASE_URL:-}" ] || { log "[!!] DATABASE_URL (Secret) 이 없습니다 / 未設定"; exit 1; }

changed=0
case "$MODE" in
  tick)
    out="$(java_run ingest-auto 2>&1)" || { echo "$out"; exit 1; }
    echo "$out" | grep -v '^\s*$' | tail -n 15
    if grep -q "PYXISUMO_RESULT=changed" <<< "$out"; then changed=1; fi
    ;;
  daily)
    java_run ingest-daily
    changed=1
    ;;
  publish)
    changed=1
    ;;
  *)
    echo "사용법 / 使い方: gh-cycle.sh tick | daily | publish [force]"; exit 2
    ;;
esac

if [ "$changed" != 1 ]; then
  log "할 일 없음 — 공개하지 않습니다 / やることなし — 公開しません"
  exit 0
fi

log "화면 자료 내보내기 / 画面データの書き出し"
java_run export-site --out "$DATA"

# 화면 자료의 지문 (manifest 의 시각은 빼고) / 画面データの指紋（manifest の時刻は除く）
hash="$(cd "$DATA" && find api -type f -name '*.json' -print0 | sort -z | xargs -0 sha256sum | sha256sum | cut -c1-64)"
live="$(curl -fsS -m 15 "https://${PYXISUMO_DOMAIN}/data-hash.txt" 2>/dev/null | tr -d '[:space:]' || true)"
if [ "$FORCE" != "force" ] && [ "$hash" = "$live" ]; then
  log "자료가 사이트와 같아 공개하지 않습니다 / データがサイトと同じため公開しません"
  exit 0
fi

cd "$ROOT/web"
log "부품 설치 / 部品のインストール"
npm ci --no-audit --no-fund
log "빌드 / ビルド"
npm run build
echo "$hash" > out/data-hash.txt

# 붙여 넣을 때 따라 들어온 줄바꿈·공백을 지운다 (토큰에는 공백이 없다) / 貼り付け時の改行・空白を除く
CLOUDFLARE_API_TOKEN="$(printf '%s' "${CLOUDFLARE_API_TOKEN:-}" | tr -d '[:space:]')"
export CLOUDFLARE_API_TOKEN
[ -n "${CLOUDFLARE_API_TOKEN:-}" ] || { log "[!!] CLOUDFLARE_API_TOKEN (Secret) 이 없습니다 / 未設定"; exit 1; }
log "Cloudflare Pages 에 올리기 / アップロード (${CF_PAGES_PROJECT})"
npx --yes wrangler@4 pages deploy out --project-name "$CF_PAGES_PROJECT" --branch main --commit-dirty=true
log "[OK] 공개 끝 / 公開完了 → https://${PYXISUMO_DOMAIN}/"
