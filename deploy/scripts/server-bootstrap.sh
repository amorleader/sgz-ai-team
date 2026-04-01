#!/usr/bin/env bash
set -euo pipefail

APP_DIR="/opt/sgz-auto-match"
DOMAIN="${DOMAIN:-}"
EMAIL="${SSL_EMAIL:-}"

export DEBIAN_FRONTEND=noninteractive
export NEEDRESTART_MODE=a
sudo apt-get update -y
sudo apt-get install -y ca-certificates curl gnupg lsb-release unzip jq ufw nginx git openjdk-17-jdk

if ! command -v docker >/dev/null 2>&1; then
  if curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /usr/share/keyrings/docker.gpg; then
    echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu $(. /etc/os-release && echo $VERSION_CODENAME) stable" | sudo tee /etc/apt/sources.list.d/docker.list >/dev/null
    sudo apt-get update -y
    sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin || true
  fi

  if ! command -v docker >/dev/null 2>&1; then
    sudo apt-get install -y docker.io docker-compose-v2 || sudo apt-get install -y docker.io docker-compose
  fi
fi

if ! command -v node >/dev/null 2>&1; then
  curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
  sudo apt-get install -y nodejs
fi

sudo usermod -aG docker ubuntu || true
sudo systemctl enable docker || true
sudo systemctl restart docker || true

sudo mkdir -p "$APP_DIR"
sudo chown -R ubuntu:ubuntu "$APP_DIR"

mkdir -p "$APP_DIR/deploy"
cat > "$APP_DIR/deploy/.env" <<'EOF'
POSTGRES_DB=sgz_match
POSTGRES_USER=sgz
POSTGRES_PASSWORD=sgz_password
POSTGRES_PORT=5432
REDIS_PORT=6379
JWT_SECRET=replace_with_strong_secret_change_me_1234567890
OPENAI_BASE_URL=https://yinli.one/v1/chat/completions
OPENAI_API_KEY=sk-z0MT46tHbtm4JI7JrtNdCX6z5lgpezOfUQcYPiSpsetmpQiz
OPENAI_MODEL=gpt-4.1-mini
OPENAI_TIMEOUT_MS=30000
OCR_LLM_BASE_URL=https://yinli.one/v1/chat/completions
OCR_LLM_API_KEY=sk-z0MT46tHbtm4JI7JrtNdCX6z5lgpezOfUQcYPiSpsetmpQiz
OCR_LLM_MODEL=gpt-4.1-mini
OCR_LLM_TIMEOUT_MS=30000
RATE_LIMIT_PER_MINUTE=60
EOF

sudo tee /etc/systemd/system/sgz-auto-match.service >/dev/null <<'EOF'
[Unit]
Description=SGZ Auto Match Docker Compose Stack
After=docker.service network-online.target
Requires=docker.service

[Service]
Type=oneshot
RemainAfterExit=yes
WorkingDirectory=/opt/sgz-auto-match/deploy
ExecStart=/usr/bin/docker compose --env-file .env -f docker-compose.yml up -d --build
ExecStop=/usr/bin/docker compose --env-file .env -f docker-compose.yml down
TimeoutStartSec=0

[Install]
WantedBy=multi-user.target
EOF

sudo systemctl daemon-reload
sudo systemctl enable sgz-auto-match.service

sudo ufw --force enable || true
sudo ufw allow OpenSSH
sudo ufw allow 80/tcp
sudo ufw allow 443/tcp
sudo ufw allow 8080/tcp

if [[ -n "$DOMAIN" && -n "$EMAIL" ]]; then
  sudo apt-get install -y certbot python3-certbot-nginx
  sudo certbot --nginx -d "$DOMAIN" --agree-tos -m "$EMAIL" --redirect -n || true
fi

echo "bootstrap done"
