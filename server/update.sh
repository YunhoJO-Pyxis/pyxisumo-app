#!/usr/bin/env bash
# 새 코드로 바꾼다 — GitHub 에서 받고, 빌드하고, 바로 공개.
# 新しいコードに更新 — GitHub から取得し、ビルドし、すぐ公開。
#
#   sudo -u pyxisumo bash /opt/pyxisumo/app/server/update.sh
set -euo pipefail
APP_DIR=/opt/pyxisumo/app
cd "$APP_DIR"
echo "== git pull =="
git pull --ff-only
echo "== Java 빌드·테스트 / ビルド・テスト =="
bash ./gradlew build --no-daemon
echo "== 화면 공개 / 画面公開 =="
set -a; . /etc/pyxisumo/pyxisumo.env; set +a
bash "$APP_DIR/server/cycle.sh" publish --force
echo "[OK] 업데이트 끝 / 更新完了"
