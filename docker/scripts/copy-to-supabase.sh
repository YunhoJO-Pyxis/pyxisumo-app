#!/bin/bash
# 내 PC 의 DB 를 Supabase 로 통째로 올린다 — 서버 없이 GitHub Actions 가 자동 갱신하도록 (L14_ 가 부른다).
# 自分の PC の DB を Supabase へ丸ごと上げる — サーバーなしで GitHub Actions が自動更新するため（L14_ が呼ぶ）。
#
#   DATABASE_URL   Supabase 주소 — C:\pyxisumo\.env 에서 넘어온다 (화면에는 비밀번호를 찍지 않는다)
#   LOCAL_DB_URL   내 PC 의 DB (기본값 그대로)
#
# 올리기 전에 Supabase 의 지금 내용을 /backup (= build 폴더) 에 받아 둔다. 문제가 생기면 그것으로 되돌린다.
# 上げる前に Supabase の今の内容を /backup（= build フォルダ）に保存する。問題があればそれで戻す。
# 넣기는 한 덩어리(트랜잭션)로 한다 — 중간에 실패하면 Supabase 는 하나도 바뀌지 않는다.
# 復元は一つのトランザクションで行う — 途中で失敗すれば Supabase は何も変わらない。
set -u
DST="${DATABASE_URL:-}"
SRC="${LOCAL_DB_URL:-postgresql://pyxisumo:pyxisumo-local@db:5432/pyxisumo}"
STAMP="$(date +%Y%m%d-%H%M)"
if [ -z "$DST" ]; then
  echo "[!!] DATABASE_URL 이 없습니다 — C:\\pyxisumo\\.env 를 확인하세요 / DATABASE_URL がありません"
  exit 2
fi

counts() {
  psql "$1" -At -F ' : ' -c "
    select '대회 / 場所      ', count(*) from basho union all
    select '반즈케 / 番付    ', count(*) from banzuke_entry union all
    select '대전 / 取組      ', count(*) from torikumi union all
    select '선수 / 力士      ', count(*) from rikishi union all
    select '예측 / 予想      ', count(*) from prediction_entry"
}

echo "[1/6] 접속 확인 / 接続確認"
psql "$SRC" -Atc "select '      내 PC / 自分の PC: ' || current_database() || ' · PostgreSQL ' || current_setting('server_version')" || { echo "[!!] 내 PC 의 DB 에 접속하지 못했습니다 (L1_) / 接続できません"; exit 3; }
psql "$DST" -Atc "select '      Supabase: ' || current_database() || ' · PostgreSQL ' || current_setting('server_version')" || { echo "[!!] Supabase 에 접속하지 못했습니다 / 接続できません"; exit 3; }

echo "[2/6] Supabase 의 지금 내용을 백업 / Supabase の今の内容をバックアップ → build\\supabase-before-$STAMP.dump"
pg_dump "$DST" --schema=public --no-owner --no-privileges --format=custom --file="/backup/supabase-before-$STAMP.dump" \
  || { echo "[!!] 백업하지 못했습니다 — 아무것도 바꾸지 않고 멈춥니다 / バックアップ失敗 — 何も変えずに止めます"; exit 4; }
ls -lh "/backup/supabase-before-$STAMP.dump" | awk '{print "      " $5}'

echo "[3/6] 내 PC 의 DB 내려받기 / 自分の PC の DB をダンプ"
pg_dump "$SRC" --schema=public --no-owner --no-privileges --format=custom --file=/tmp/local.dump || exit 5
ls -lh /tmp/local.dump | awk '{print "      " $5}'

echo "[4/6] 올리기 전 숫자 / 上げる前の数"
echo "      내 PC / 自分の PC"; counts "$SRC" | sed 's/^/        /'
echo "      Supabase (지금 / 今)"; counts "$DST" | sed 's/^/        /'

echo "[5/6] Supabase 에 넣기 (몇 분 걸릴 수 있음) / Supabase へ復元（数分かかることも）"
# public 스키마 자체는 지우지 않는다 (Supabase 가 권한을 걸어 둔 스키마) — 그 안의 표만 바꾼다
# public スキーマ自体は消さない（Supabase が権限を設定しているスキーマ）— 中の表だけ入れ替える
pg_restore -l /tmp/local.dump | grep -v -E " SCHEMA - public | COMMENT - SCHEMA public " > /tmp/list
if ! pg_restore --clean --if-exists --no-owner --no-privileges --single-transaction \
     --use-list=/tmp/list --dbname="$DST" /tmp/local.dump 2>/tmp/restore.log; then
  echo "[!!] 넣기 실패 — Supabase 는 바뀌지 않았습니다 / 復元失敗 — Supabase は変わっていません"
  grep -i "error" /tmp/restore.log | head -8 | sed 's/^/      /'
  exit 6
fi

echo "[6/6] 확인 / 確認 — 위 '내 PC' 숫자와 같으면 성공 / 上の「自分の PC」と同じなら成功"
counts "$DST" | sed 's/^/        /'
A="$(counts "$SRC")"; B="$(counts "$DST")"
if [ "$A" = "$B" ]; then
  echo "[OK] 올리기 끝 — 숫자가 모두 같습니다 / 完了 — 数がすべて一致"
else
  echo "[!!] 숫자가 다릅니다 — 이 화면을 보내 주세요 / 数が違います — この画面を送ってください"
  exit 7
fi
