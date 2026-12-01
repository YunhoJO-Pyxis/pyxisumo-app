#!/bin/bash
# Supabase(지금 GitHub 판이 쓰는 DB)를 **읽기만** 해서 내 PC 의 DB 로 통째로 복사한다.
# Supabase（今の GitHub 版の DB）を**読むだけ**で、自分の PC の DB に丸ごとコピーする。
#
# L2_Supabase에서복사.bat 이 부른다. DATABASE_URL 은 C:\pyxisumo\.env 에서 넘어온다.
# L2_Supabase에서복사.bat が呼ぶ。DATABASE_URL は C:\pyxisumo\.env から渡される。
# Supabase 쪽에는 아무것도 쓰지 않는다 (pg_dump 는 읽기만 한다).
# Supabase 側には何も書かない（pg_dump は読むだけ）。
set -u
SRC="${DATABASE_URL:-}"
if [ -z "$SRC" ]; then
  echo "[!!] DATABASE_URL 이 없습니다 — C:\\pyxisumo\\.env 를 확인하세요 / DATABASE_URL がありません"
  exit 2
fi
ADMIN="${LOCAL_ADMIN_URL:-postgresql://pyxisumo:pyxisumo-local@db:5432/postgres}"
DST="${LOCAL_DB_URL:-postgresql://pyxisumo:pyxisumo-local@db:5432/pyxisumo}"

echo "[1/5] Supabase 접속 확인 / Supabase 接続確認"
if ! psql "$SRC" -Atc "select 'ok: ' || current_database() || ' · PostgreSQL ' || current_setting('server_version')"; then
  echo "[!!] Supabase 에 접속하지 못했습니다 (주소·비밀번호·인터넷 확인) / Supabase に接続できません"
  exit 3
fi

echo "[2/5] Supabase 에서 내려받기 (몇 분 걸릴 수 있음) / Supabase からダウンロード（数分かかることも）"
if ! pg_dump "$SRC" --schema=public --no-owner --no-privileges --format=custom --file=/tmp/supabase.dump; then
  echo "[!!] 내려받지 못했습니다 / ダウンロードできませんでした"
  exit 4
fi
ls -lh /tmp/supabase.dump | awk '{print "      " $5}'

echo "[3/5] 내 PC 의 DB 를 비우고 다시 만들기 / 自分の PC の DB を空にして作り直す"
NOQ="${DST%%\?*}"; DBN="${NOQ##*/}"
psql "$ADMIN" -q -c "DROP DATABASE IF EXISTS \"$DBN\" WITH (FORCE)" -c "CREATE DATABASE \"$DBN\"" || exit 5

# pg_trgm(이름 검색용 확장)이 Supabase 에서 어느 스키마에 있는지 보고 같은 곳에 만든다
# pg_trgm（名前検索用の拡張）が Supabase でどのスキーマにあるか見て同じ場所に作る
EXT=$(psql "$SRC" -Atc "select n.nspname from pg_extension e join pg_namespace n on n.oid = e.extnamespace where e.extname = 'pg_trgm'" 2>/dev/null)
if [ -n "$EXT" ]; then
  psql "$DST" -q -c "CREATE SCHEMA IF NOT EXISTS \"$EXT\"" -c "CREATE EXTENSION IF NOT EXISTS pg_trgm SCHEMA \"$EXT\""
fi

echo "[4/5] 넣기 / 復元"
pg_restore --no-owner --no-privileges --dbname="$DST" /tmp/supabase.dump 2>/tmp/restore.log
# 'schema "public" already exists' 는 늘 나오는 말이라 뺀다 / いつも出るメッセージなので除く
grep -v 'schema "public" already exists' /tmp/restore.log | grep -B1 -A1 "error:" > /tmp/restore.err || true
WARN=$(grep -c "error:" /tmp/restore.err || true)
if [ "$WARN" != "0" ]; then
  echo "      경고 ${WARN}건 (Supabase 전용 설정 등 — 아래 5번 숫자가 나오면 문제없음)"
  echo "      警告 ${WARN} 件（Supabase 専用設定など — 下の 5 の数字が出れば問題なし）"
  grep "error:" /tmp/restore.err | head -5 | sed 's/^/      /'
fi
rm -f /tmp/supabase.dump

echo "[5/5] 확인 / 確認"
psql "$DST" -At -F ' : ' -c "
  select '대회 / 場所', count(*) from basho union all
  select '반즈케 / 番付', count(*) from banzuke_entry union all
  select '대전 / 取組', count(*) from torikumi union all
  select '선수 / 力士', count(*) from rikishi union all
  select '예측 / 予想', count(*) from prediction_entry" || exit 6
echo "[OK] 복사 끝 / コピー完了"
