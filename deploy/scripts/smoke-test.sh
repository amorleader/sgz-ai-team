#!/usr/bin/env bash
set -euo pipefail
BASE="http://localhost:8080/api/v1"

curl -s -X POST "$BASE/auth/register" -H 'Content-Type: application/json' -d '{"username":"demo_user","password":"demoPass123"}' >/dev/null || true
TOKEN=$(curl -s -X POST "$BASE/auth/login" -H 'Content-Type: application/json' -d '{"username":"demo_user","password":"demoPass123"}' | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')

if [ -z "$TOKEN" ]; then
  echo "login failed"
  exit 1
fi

echo "login ok"
curl -s "$BASE/scripts" -H "Authorization: Bearer $TOKEN" >/dev/null
echo "scripts ok"
