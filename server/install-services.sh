#!/usr/bin/env bash
# 정해진 시각에 스스로 돌게 한다 (systemd 타이머) — setup-ubuntu.sh 다음, 설정 파일을 채운 뒤에.
# 決まった時刻に自動で動かす（systemd タイマー）— setup-ubuntu.sh の後、設定ファイルを埋めてから。
#
#   pyxisumo-live.timer    10분마다 — 대회 중이면 결과 받기·공개 / 10分ごと — 場所中なら結果取得・公開
#   pyxisumo-daily.timer   매일 05:40 — 복사·목록 갱신·공개 / 毎日 05:40 — コピー・一覧更新・公開
#   pyxisumo-backup.timer  매일 03:20 — DB 백업 / 毎日 03:20 — DB バックアップ
set -euo pipefail
APP_DIR=/opt/pyxisumo/app
if [ "$(id -u)" -ne 0 ]; then echo "sudo 로 실행하세요 / sudo で実行してください"; exit 1; fi
chmod +x "$APP_DIR/server/cycle.sh" "$APP_DIR/server/backup.sh"
install -m 644 "$APP_DIR"/server/systemd/pyxisumo-*.service "$APP_DIR"/server/systemd/pyxisumo-*.timer /etc/systemd/system/
systemctl daemon-reload
systemctl enable --now pyxisumo-live.timer pyxisumo-daily.timer pyxisumo-backup.timer
systemctl list-timers 'pyxisumo-*' --no-pager
echo
echo "[OK] 타이머를 켰습니다 / タイマーを有効にしました"
echo "  지금 한 번 돌려 보기 / 今一度動かす:  sudo systemctl start pyxisumo-daily.service"
echo "  기록 보기 / ログを見る:              journalctl -u pyxisumo-daily.service -n 100 --no-pager"
