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
# DB 는 '이 실행 안의 복사본' 으로 일한다 (PYXISUMO_LOCAL_DB 가 있을 때 — auto.yml 이 넣어 준다).
#   GitHub 캐시에 둔 DB 덤프 → 이 실행 안의 PostgreSQL 에 넣고 → 수집·화면 자료는 모두 여기서 읽고 쓴다.
#   Supabase 에서 읽는 양(egress, 무료 한도 월 5GB)이 거의 0 이 된다. 화면 자료 한 번에 수십 MB 를 읽기 때문.
#   Supabase 에는 하루 한 번(daily) 통째로 써 넣는다 — 쓰기는 한도에 들어가지 않는 백업이다.
#   캐시가 없을 때(처음·7일 넘게 안 돌았을 때)와 DB_RELOAD=1 일 때만 Supabase 에서 한 번 읽어 온다.
# DB は「この実行内のコピー」で動く（PYXISUMO_LOCAL_DB があるとき — auto.yml が渡す）。
#   GitHub キャッシュの DB ダンプ → この実行内の PostgreSQL に入れ → 収集・画面データはすべてここで読み書きする。
#   Supabase から読む量（egress、無料枠 月 5GB）がほぼ 0 になる。画面データ一回で数十 MB 読むため。
#   Supabase には一日一回（daily）丸ごと書き込む — 書き込みは枠に入らないバックアップ。
#   キャッシュがないとき（初回・7日以上動かなかったとき）と DB_RELOAD=1 のときだけ Supabase から一度読む。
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

# ── DB 복사본 / DB のコピー ─────────────────────────────────────────────
REMOTE_URL="$DATABASE_URL"                      # Supabase
LOCAL_URL="${PYXISUMO_LOCAL_DB:-}"              # 이 실행 안의 PostgreSQL (없으면 예전처럼 Supabase 를 바로 쓴다)
CACHE="$ROOT/build/dbcache"                     # actions/cache 가 이 폴더를 저장·복원한다
TABLES="basho banzuke_entry torikumi rikishi prediction_entry"
GUARD="basho banzuke_entry torikumi rikishi"    # 늘기만 하는 표 — 줄었으면 뭔가 잘못된 것 / 増える一方の表

# PostgreSQL 도구 — PG_IMAGE 가 있으면 그 이미지의 것(서버와 같은 판), 없으면 이 컴퓨터의 것
# PostgreSQL のツール — PG_IMAGE があればそのイメージのもの（サーバーと同じ版）、なければこのマシンのもの
pgt() {
  if [ -n "${PG_IMAGE:-}" ]; then docker run --rm --network host -v "$CACHE:$CACHE" "$PG_IMAGE" "$@"
  else "$@"; fi
}
counts() { pgt psql "$1" -At -F= -c "$(for t in $TABLES; do printf "select '%s', count(*) from %s union all " "$t" "$t"; done | sed 's/ union all $//')"; }

db_load() {
  mkdir -p "$CACHE"
  rm -f "$CACHE/save-me"        # 캐시와 함께 따라온 표시는 지운다 / キャッシュと一緒に来た印は消す
  if [ -s "$CACHE/db.dump" ] && [ "${DB_RELOAD:-}" != 1 ]; then
    log "DB: 캐시에서 복원 / キャッシュから復元 ($(du -h "$CACHE/db.dump" | cut -f1), 저장 $(cat "$CACHE/saved-at" 2>/dev/null || echo ?))"
  else
    log "DB: Supabase 에서 한 번 읽어 오기 / Supabase から一度読み込む"
    pgt pg_dump "$REMOTE_URL" --schema=public --no-owner --no-privileges --format=custom --file="$CACHE/db.dump"
    pgt psql "$REMOTE_URL" -Atc "select n.nspname from pg_extension e join pg_namespace n on n.oid = e.extnamespace where e.extname = 'pg_trgm'" > "$CACHE/ext-schema" || true
    date '+%F %T %Z' > "$CACHE/synced-at"
    : > "$CACHE/save-me"
  fi
  # 이름 검색용 확장(pg_trgm)을 Supabase 와 같은 스키마에 / 名前検索用の拡張を Supabase と同じスキーマに
  EXT="$(tr -d '[:space:]' < "$CACHE/ext-schema" 2>/dev/null || true)"
  if [ -n "$EXT" ]; then
    pgt psql "$LOCAL_URL" -q -c "CREATE SCHEMA IF NOT EXISTS \"$EXT\"" -c "CREATE EXTENSION IF NOT EXISTS pg_trgm SCHEMA \"$EXT\""
  fi
  # 'schema public already exists' 같은 알림은 늘 나온다 — 성공 여부는 아래 숫자로 본다
  pgt pg_restore --no-owner --no-privileges --dbname="$LOCAL_URL" "$CACHE/db.dump" 2> "$CACHE/restore.log" || true
  local n; n="$(pgt psql "$LOCAL_URL" -Atc "select count(*) from basho" 2>/dev/null || echo 0)"
  if [ "${n:-0}" -lt 1 ]; then
    grep -i error "$CACHE/restore.log" | head -5 || true
    log "[!!] DB 복원 실패 — 멈춥니다 / DB の復元に失敗 — 止めます"; exit 1
  fi
  log "DB 준비 끝 / DB 準備完了: $(counts "$LOCAL_URL" | tr '\n' ' ')"
}

# 바뀐 DB 를 캐시로 (다음 실행이 이어받는다) / 変わった DB をキャッシュへ（次の実行が引き継ぐ）
db_save() {
  pgt pg_dump "$LOCAL_URL" --schema=public --no-owner --no-privileges --format=custom --file="$CACHE/db.dump.new"
  mv "$CACHE/db.dump.new" "$CACHE/db.dump"
  date '+%F %T %Z' > "$CACHE/saved-at"
  : > "$CACHE/save-me"          # auto.yml 이 이 표시를 보고 캐시를 저장한다 / auto.yml がこの印を見てキャッシュを保存
}

# Supabase 에 통째로 써 넣기 (백업). 숫자가 줄어드는 쪽으로는 절대 덮어쓰지 않는다.
# Supabase へ丸ごと書き込む（バックアップ）。数が減る方向には決して上書きしない。
db_sync() {
  local a b t la lb
  a="$(counts "$LOCAL_URL")"; b="$(counts "$REMOTE_URL")" || { log "[!!] Supabase 접속 실패 — 백업은 다음에 / 接続失敗"; return 0; }
  for t in $GUARD; do
    la="$(grep "^$t=" <<< "$a" | cut -d= -f2)"; lb="$(grep "^$t=" <<< "$b" | cut -d= -f2)"
    if [ "${la:-0}" -lt "${lb:-0}" ]; then
      log "[!!] $t: 이 실행 ${la:-0} < Supabase ${lb:-0} — 덮어쓰지 않습니다 / 上書きしません"
      return 0
    fi
  done
  log "Supabase 에 백업 / バックアップ (Supabase 지금 / 今: $(tr '\n' ' ' <<< "$b"))"
  pgt pg_restore -l "$CACHE/db.dump" | grep -v -E " SCHEMA - public | COMMENT - SCHEMA public " > "$CACHE/list"
  if pgt pg_restore --clean --if-exists --no-owner --no-privileges --single-transaction \
       --use-list="$CACHE/list" --dbname="$REMOTE_URL" "$CACHE/db.dump" 2> "$CACHE/sync.log"; then
    date '+%F %T %Z' > "$CACHE/synced-at"
    log "[OK] Supabase 백업 끝 / バックアップ完了: $(counts "$REMOTE_URL" | tr '\n' ' ')"
  else
    grep -i error "$CACHE/sync.log" | head -5 || true
    log "[!!] Supabase 백업 실패 (한 덩어리라 Supabase 는 그대로) — 다음 daily 에 다시 / バックアップ失敗"
  fi
}

if [ -n "$LOCAL_URL" ]; then
  db_load
  export DATABASE_URL="$LOCAL_URL"              # Java 는 이 실행 안의 DB 만 본다 / Java はこの実行内の DB だけを見る
else
  log "PYXISUMO_LOCAL_DB 가 없어 Supabase 를 바로 씁니다 / Supabase を直接使います"
fi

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

if [ -n "$LOCAL_URL" ]; then
  # 수집이 DB 를 바꿨을 수 있으면 캐시에 남기고, daily 는 Supabase 에도 백업한다
  # 収集が DB を変えた可能性があればキャッシュに残し、daily は Supabase にもバックアップする
  if [ "$MODE" != publish ] && { [ "$changed" = 1 ] || [ -e "$CACHE/save-me" ]; }; then db_save; fi
  if [ "$MODE" = daily ]; then db_sync; fi
fi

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
