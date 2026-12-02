#!/usr/bin/env bash
# PyxiSUMO 미니 PC 의 한 바퀴 — systemd 타이머가 부른다 (server/systemd/*.timer).
# PyxiSUMO ミニ PC の一巡 — systemd タイマーが呼ぶ。
#
#   cycle.sh live     10분마다 자동 갱신 (ingest-auto): 반즈케 발표일부터 기다림 → 대회 중 → 대회 뒤 3일.
#                     센슈라쿠에 다 끝나는 즉시 예상 반즈케. 바뀌었으면 화면 자료 → 빌드·공개
#                     10分ごとの自動更新: 番付発表日から待機 → 場所中 → 場所後3日。千秋楽は終わり次第すぐ予想番付。
#                     (할 일이 없으면 Java 가 PYXISUMO_RESULT=skip 을 알리고 여기서 끝난다 / やることがなければここで終わる)
#   cycle.sh daily    매일 한 번: (전환 기간) Supabase 복사 → 결정수·선수·반즈케 → 화면 자료 → 빌드·공개
#                     毎日一回: （移行期間）Supabase コピー → 決まり手・力士・番付 → 画面データ → ビルド・公開
#   cycle.sh publish  자료가 바뀌었으면 빌드·공개만 / データが変わっていればビルド・公開だけ
#   cycle.sh publish --force   바뀌지 않아도 빌드·공개 / 変わっていなくてもビルド・公開
#
# 한 번에 하나만 돈다 (flock). 앞의 것이 아직 돌고 있으면 이번 것은 건너뛴다.
# 一度に一つだけ動く（flock）。前のものがまだ動いていれば今回はスキップする。
set -euo pipefail

APP_DIR="${PYXISUMO_APP_DIR:-/opt/pyxisumo/app}"
STATE_DIR="${PYXISUMO_STATE_DIR:-/opt/pyxisumo/state}"
JAR="$APP_DIR/app/build/libs/pyxisumo.jar"
DATA="$APP_DIR/web/data"
mkdir -p "$STATE_DIR"

log() { echo "[$(date '+%F %T')] $*"; }

# 실패하면 알림 (설정했을 때만) / 失敗したら通知（設定したときだけ）
ping_health() {
  [ -n "${PYXISUMO_HEALTHCHECK_URL:-}" ] || return 0
  curl -fsS -m 10 --retry 2 "${PYXISUMO_HEALTHCHECK_URL}${1:-}" >/dev/null 2>&1 || true
}
trap 'rc=$?; if [ $rc -ne 0 ]; then log "[!!] 실패 / 失敗 (rc=$rc)"; ping_health /fail; fi' EXIT

exec 9>"$STATE_DIR/cycle.lock"
if ! flock -n 9; then
  log "앞의 작업이 아직 돌고 있어 건너뜁니다 / 前の作業が実行中のためスキップ"
  exit 0
fi

java_run() { java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -jar "$JAR" "$@"; }

# 화면 자료 내보내기 (DB 는 읽기만) / 画面データの書き出し（DB は読むだけ）
export_site() {
  log "화면 자료 내보내기 / 画面データの書き出し"
  java_run export-site --out "$DATA"
}

# 화면 자료의 지문 (manifest 의 시각은 빼고) / 画面データの指紋（manifest の時刻は除く）
data_hash() {
  (cd "$DATA" && find api -type f -name '*.json' -print0 | sort -z | xargs -0 sha256sum | sha256sum | cut -c1-64)
}

# 빌드해서 Cloudflare Pages 에 올린다 / ビルドして Cloudflare Pages に上げる
publish() {
  local force="${1:-}"
  local now; now="$(data_hash)"
  local last; last="$(cat "$STATE_DIR/published.hash" 2>/dev/null || true)"
  if [ "$force" != "--force" ] && [ "$now" = "$last" ]; then
    log "자료가 그대로라 공개하지 않습니다 / データが同じため公開しません"
    return 0
  fi
  cd "$APP_DIR/web"
  # package-lock.json 이 바뀌었을 때만 부품을 다시 설치 / package-lock.json が変わったときだけ再インストール
  local lock; lock="$(sha256sum package-lock.json | cut -c1-64)"
  if [ ! -d node_modules ] || [ "$lock" != "$(cat "$STATE_DIR/npm.lock.hash" 2>/dev/null || true)" ]; then
    log "npm ci (부품 설치 / 部品のインストール)"
    npm ci --no-audit --no-fund
    echo "$lock" > "$STATE_DIR/npm.lock.hash"
  fi
  log "빌드 / ビルド (PYXISUMO_ADS=${PYXISUMO_ADS:-off}, PYXISUMO_DOMAIN=${PYXISUMO_DOMAIN:-})"
  PYXISUMO_DATA="$DATA" npm run build
  if [ -z "${CLOUDFLARE_API_TOKEN:-}" ] || [ -z "${CLOUDFLARE_ACCOUNT_ID:-}" ]; then
    log "[!!] CLOUDFLARE_API_TOKEN / CLOUDFLARE_ACCOUNT_ID 가 없어 올리지 못했습니다 / 未設定のため公開できません"
    return 1
  fi
  log "Cloudflare Pages 에 올리기 / Cloudflare Pages へアップロード (${CF_PAGES_PROJECT:-pyxisumo})"
  npx --yes "wrangler@${WRANGLER_MAJOR:-4}" pages deploy out \
    --project-name "${CF_PAGES_PROJECT:-pyxisumo}" --branch main --commit-dirty=true
  echo "$now" > "$STATE_DIR/published.hash"
  log "[OK] 공개 끝 / 公開完了"
}

# (전환 기간) 파이썬판 Supabase 를 읽기만 해서 이 PC 의 DB 로 통째로 복사
# （移行期間）Python 版の Supabase を読むだけで、この PC の DB に丸ごとコピー
mirror_supabase() {
  [ "${PYXISUMO_MIRROR_SUPABASE:-0}" = "1" ] || return 0
  if [ -z "${SUPABASE_READONLY_URL:-}" ]; then
    log "[!!] SUPABASE_READONLY_URL 이 없어 복사를 건너뜁니다 / 未設定のためコピーをスキップ"
    return 0
  fi
  log "Supabase → 이 PC 의 DB 복사 / Supabase → この PC の DB へコピー"
  docker run --rm --network pyxisumo_default \
    -e DATABASE_URL="$SUPABASE_READONLY_URL" \
    -e LOCAL_ADMIN_URL="postgresql://pyxisumo:${PYXISUMO_DB_PASSWORD}@db:5432/postgres" \
    -e LOCAL_DB_URL="postgresql://pyxisumo:${PYXISUMO_DB_PASSWORD}@db:5432/pyxisumo" \
    -v "$APP_DIR/docker/scripts:/scripts:ro" postgres:18 bash /scripts/copy-from-supabase.sh
}

cmd="${1:-}"
case "$cmd" in
  live)
    # 자동 갱신 한 바퀴 — 반즈케 발표 기다림 / 대회 중 / 대회 뒤 3일 (Java 가 오늘 할 일을 고른다)
    # 自動更新の一巡 — 番付発表待ち／場所中／場所後3日（Java が今日やることを選ぶ）
    out="$(java_run ingest-auto 2>&1)" || { echo "$out"; exit 1; }
    echo "$out" | tail -n 20
    if ! grep -q "PYXISUMO_RESULT=changed" <<< "$out"; then
      exit 0                      # 할 일이 없었다 / やることがなかった
    fi
    export_site
    publish
    ;;
  daily)
    mirror_supabase
    java_run ingest-daily
    export_site
    publish --force
    ;;
  publish)
    publish "${2:-}"
    ;;
  *)
    echo "사용법 / 使い方: cycle.sh live | daily | publish [--force]"
    exit 2
    ;;
esac
ping_health ""
