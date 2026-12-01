#!/usr/bin/env bash
# DB 를 매일 파일로 남긴다 (14일치 보관) — server/systemd/pyxisumo-backup.timer 가 부른다.
# DB を毎日ファイルに残す（14日分保管）— pyxisumo-backup.timer が呼ぶ。
#
# 되돌리기 / 戻すとき:
#   docker exec -i pyxisumo-db pg_restore -U pyxisumo -d pyxisumo --clean --if-exists < 파일.dump
set -euo pipefail
DIR="${PYXISUMO_BACKUP_DIR:-/opt/pyxisumo/backup}"
KEEP_DAYS="${PYXISUMO_BACKUP_KEEP_DAYS:-14}"
mkdir -p "$DIR"
chmod 700 "$DIR"
f="$DIR/pyxisumo-$(date +%Y%m%d-%H%M).dump"
docker exec pyxisumo-db pg_dump -U pyxisumo -d pyxisumo --format=custom > "$f.part"
mv "$f.part" "$f"
find "$DIR" -name 'pyxisumo-*.dump' -mtime +"$KEEP_DAYS" -delete
echo "[OK] $(ls -lh "$f" | awk '{print $5}') → $f"
