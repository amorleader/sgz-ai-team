#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
docker compose -f docker-compose.yml up -d --build
echo "Services started: frontend(http://localhost), backend(http://localhost:8080)"
