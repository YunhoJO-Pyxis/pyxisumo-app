#!/usr/bin/env bash
# 미니 PC (Ubuntu Server 24.04 LTS) 처음 설정 — 한 번만 실행한다.
# ミニ PC（Ubuntu Server 24.04 LTS）の初期設定 — 一度だけ実行する。
#
#   sudo bash /opt/pyxisumo/app/server/setup-ubuntu.sh            기본 설정 / 基本設定
#   sudo bash /opt/pyxisumo/app/server/setup-ubuntu.sh --harden-ssh  + 비밀번호 로그인 끄기 (열쇠로 접속되는 것을 확인한 뒤)
#                                                                     + パスワードログインを無効化（鍵で接続できることを確認した後）
#
# 하는 일 / 行うこと
#   1) 시간대 Asia/Tokyo, 프로그램 설치 (Docker · Java 21 · Node.js · git · 방화벽)
#   2) 보안: 방화벽(밖에서 들어오는 것은 집 안 SSH 만), 보안 업데이트 자동 설치
#   3) 실행 전용 사용자 pyxisumo, 설정 파일 /etc/pyxisumo/pyxisumo.env (DB 비밀번호 무작위 생성)
#   4) DB(Docker) 켜기, Java·화면 빌드
set -euo pipefail

APP_DIR=/opt/pyxisumo/app
ENV_FILE=/etc/pyxisumo/pyxisumo.env
NODE_MAJOR="${NODE_MAJOR:-24}"

if [ "$(id -u)" -ne 0 ]; then echo "sudo 로 실행하세요 / sudo で実行してください"; exit 1; fi
. /etc/os-release
if [ "${ID:-}" != "ubuntu" ]; then echo "[!!] Ubuntu 가 아닙니다 / Ubuntu ではありません ($PRETTY_NAME)"; exit 1; fi
if [ ! -f "$APP_DIR/settings.gradle.kts" ]; then
  echo "[!!] $APP_DIR 에 소스가 없습니다 — docs/05 의 '소스 놓기' 를 먼저 / ソースがありません — 先に docs/05 の「ソースを置く」"
  exit 1
fi

step() { echo; echo "== $* =="; }

step "1/7 시간대·프로그램 / タイムゾーン・プログラム"
timedatectl set-timezone Asia/Tokyo
apt-get update
DEBIAN_FRONTEND=noninteractive apt-get -y upgrade
DEBIAN_FRONTEND=noninteractive apt-get install -y \
  ca-certificates curl git ufw unattended-upgrades openssl \
  openjdk-21-jdk-headless docker.io docker-compose-v2
if ! command -v node >/dev/null || [ "$(node -p 'process.versions.node.split(".")[0]')" -lt 20 ]; then
  # Node.js — Ubuntu 기본 판은 오래되어 NodeSource 의 LTS 판을 쓴다 / Ubuntu 標準版は古いので NodeSource の LTS 版
  curl -fsSL "https://deb.nodesource.com/setup_${NODE_MAJOR}.x" -o /tmp/nodesource_setup.sh
  bash /tmp/nodesource_setup.sh
  DEBIAN_FRONTEND=noninteractive apt-get install -y nodejs
fi
java -version 2>&1 | head -1; node -v; docker --version

step "2/7 방화벽 — 밖에서 들어오는 연결은 집 안의 SSH 만 / ファイアウォール — 受信は家の中の SSH のみ"
ufw default deny incoming
ufw default allow outgoing
for net in 192.168.0.0/16 10.0.0.0/8 172.16.0.0/12; do ufw allow from "$net" to any port 22 proto tcp; done
ufw --force enable
ufw status verbose | head -12

step "3/7 보안 업데이트 자동 설치 (필요하면 04:30 에 다시 켜기) / セキュリティ更新の自動適用（必要なら 04:30 に再起動）"
cat > /etc/apt/apt.conf.d/52pyxisumo-unattended <<'CONF'
// PyxiSUMO: 보안 업데이트를 자동으로 / セキュリティ更新を自動で
Unattended-Upgrade::Automatic-Reboot "true";
Unattended-Upgrade::Automatic-Reboot-Time "04:30";
CONF
cat > /etc/apt/apt.conf.d/20auto-upgrades <<'CONF'
APT::Periodic::Update-Package-Lists "1";
APT::Periodic::Unattended-Upgrade "1";
CONF
systemctl enable --now unattended-upgrades

step "4/7 실행 전용 사용자 pyxisumo / 実行専用ユーザー pyxisumo"
if ! id pyxisumo >/dev/null 2>&1; then
  useradd --system --home-dir /opt/pyxisumo --shell /bin/bash pyxisumo
fi
usermod -aG docker pyxisumo
mkdir -p /opt/pyxisumo/state /opt/pyxisumo/backup
chown -R pyxisumo:pyxisumo /opt/pyxisumo
chmod 750 /opt/pyxisumo

step "5/7 설정 파일 / 設定ファイル $ENV_FILE"
mkdir -p /etc/pyxisumo
if [ ! -f "$ENV_FILE" ]; then
  cp "$APP_DIR/server/pyxisumo.env.example" "$ENV_FILE"
  pw="$(openssl rand -hex 24)"
  sed -i "s|^PYXISUMO_DB_PASSWORD=.*|PYXISUMO_DB_PASSWORD=$pw|" "$ENV_FILE"
  sed -i "s|^DATABASE_URL=.*|DATABASE_URL=postgresql://pyxisumo:$pw@localhost:5433/pyxisumo|" "$ENV_FILE"
  echo "  만들었습니다 (DB 비밀번호는 무작위) / 作成しました（DB パスワードは無作為）"
else
  echo "  이미 있습니다 — 그대로 둡니다 / 既にあります — そのままにします"
fi
chown root:pyxisumo "$ENV_FILE"
chmod 640 "$ENV_FILE"
chmod 750 /etc/pyxisumo
chown root:pyxisumo /etc/pyxisumo

step "6/7 DB 켜기 (Docker, 이 PC 안에서만 열림) / DB 起動（Docker、この PC の中だけで開く）"
systemctl enable --now docker
sudo -u pyxisumo docker compose --env-file "$ENV_FILE" -f "$APP_DIR/docker/compose.yml" up -d --wait

step "7/7 빌드 (Java · 화면) / ビルド（Java・画面）"
sudo -u pyxisumo bash -c "cd '$APP_DIR' && bash ./gradlew build --no-daemon"
sudo -u pyxisumo bash -c "cd '$APP_DIR/web' && npm ci --no-audit --no-fund"

if [ "${1:-}" = "--harden-ssh" ]; then
  echo
  echo "== SSH: 비밀번호 로그인 끄기 / パスワードログインを無効化 =="
  admin="${SUDO_USER:-}"
  if [ -z "$admin" ] || [ ! -s "/home/$admin/.ssh/authorized_keys" ]; then
    echo "[!!] /home/$admin/.ssh/authorized_keys 가 비어 있어 끄지 않습니다 (잠겨서 못 들어갈 수 있음)"
    echo "     authorized_keys が空のため無効化しません（締め出される恐れ）"
  else
    cat > /etc/ssh/sshd_config.d/10-pyxisumo.conf <<'CONF'
# PyxiSUMO: 열쇠로만 로그인, root 로그인 금지 / 鍵でのみログイン、root ログイン禁止
PasswordAuthentication no
KbdInteractiveAuthentication no
PermitRootLogin no
CONF
    sshd -t && systemctl reload ssh
    echo "  [OK] 이제 열쇠로만 접속됩니다 / 鍵でのみ接続できます"
  fi
fi

echo
echo "[OK] 기본 설정 끝 / 基本設定完了"
echo "  다음: sudo nano $ENV_FILE 로 Cloudflare·Supabase 값을 채운 뒤 → sudo bash $APP_DIR/server/install-services.sh"
echo "  次: $ENV_FILE に Cloudflare・Supabase の値を入れた後 → install-services.sh"
