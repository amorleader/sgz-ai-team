#!/usr/bin/env bash
set -euo pipefail

DEPLOY_DIR="${1:-/opt/sgz-auto-match/deploy}"
LOG_FILE="/tmp/recent_backend.log"

cd "$DEPLOY_DIR"
docker compose logs --since=15m backend > "$LOG_FILE" 2>&1
chmod 644 "$LOG_FILE"
cat "$LOG_FILE"
