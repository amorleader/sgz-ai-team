#!/usr/bin/env bash
set -euo pipefail
BASE="http://127.0.0.1:8080/api/v1"
U="qa_$(date +%s)"
P="qaPass123"

curl -s -X POST "$BASE/auth/register" -H 'Content-Type: application/json' -d "{\"username\":\"$U\",\"password\":\"$P\"}" >/dev/null || true
LOGIN=$(curl -s -X POST "$BASE/auth/login" -H 'Content-Type: application/json' -d "{\"username\":\"$U\",\"password\":\"$P\"}")
TOKEN=$(echo "$LOGIN" | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["accessToken"])')

echo "USER=$U"
echo "TOKEN_LEN=${#TOKEN}"

SCRIPTS=$(curl -s "$BASE/scripts" -H "Authorization: Bearer $TOKEN")
echo "SCRIPTS_COUNT=$(echo "$SCRIPTS" | python3 -c 'import sys,json; print(len(json.load(sys.stdin)["data"]["items"]))')"
echo "SCRIPTS_NAMES=$(echo "$SCRIPTS" | python3 -c 'import sys,json; print("|".join([x["scriptName"] for x in json.load(sys.stdin)["data"]["items"]]))')"

curl -s -X PUT "$BASE/roster/heroes" -H 'Content-Type: application/json' -H "Authorization: Bearer $TOKEN" -d '{"items":[{"heroName":"关羽","faction":"蜀国","redStarLevel":5},{"heroName":"张飞","faction":"蜀国","redStarLevel":3},{"heroName":"赵云","faction":"蜀国","redStarLevel":2}]}' >/dev/null
curl -s -X PUT "$BASE/roster/tactics" -H 'Content-Type: application/json' -H "Authorization: Bearer $TOKEN" -d '{"items":[{"tacticName":"盛气凌敌","tacticType":"指挥"},{"tacticName":"横扫千军","tacticType":"主动"}]}' >/dev/null

CREATE=$(curl -s -X POST "$BASE/recommendations" -H 'Content-Type: application/json' -H "Authorization: Bearer $TOKEN" -d '{"scriptCode":"S1","scenarioType":"OPENING","preferHighRedStars":true}')
STREAM=$(echo "$CREATE" | python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["streamPath"])')
STREAM_RAW=$(curl -s "http://127.0.0.1:8080$STREAM" -H "Authorization: Bearer $TOKEN" --max-time 30)

echo "STREAM_HAS_LINEUP=$(echo "$STREAM_RAW" | grep -c '阵容队伍' || true)"
echo "STREAM_HAS_TACTIC=$(echo "$STREAM_RAW" | grep -c '战法搭配' || true)"
echo "STREAM_HAS_BOOK=$(echo "$STREAM_RAW" | grep -c '兵书配置' || true)"
echo "STREAM_HAS_ATTR=$(echo "$STREAM_RAW" | grep -c '属性加点' || true)"
echo "STREAM_HAS_IDEA=$(echo "$STREAM_RAW" | grep -c '阵容思路' || true)"

HID=$(curl -s "$BASE/roster/heroes" -H "Authorization: Bearer $TOKEN" | python3 -c 'import sys,json; d=json.load(sys.stdin)["data"]["items"]; print(d[0]["id"] if d else "")')
TID=$(curl -s "$BASE/roster/tactics" -H "Authorization: Bearer $TOKEN" | python3 -c 'import sys,json; d=json.load(sys.stdin)["data"]["items"]; print(d[0]["id"] if d else "")')

echo "DELETE_ONE_HERO=$(curl -s -X DELETE "$BASE/roster/heroes/$HID" -H "Authorization: Bearer $TOKEN")"
echo "DELETE_ONE_TACTIC=$(curl -s -X DELETE "$BASE/roster/tactics/$TID" -H "Authorization: Bearer $TOKEN")"
echo "CLEAR_HEROES=$(curl -s -X DELETE "$BASE/roster/heroes" -H "Authorization: Bearer $TOKEN")"
echo "CLEAR_TACTICS=$(curl -s -X DELETE "$BASE/roster/tactics" -H "Authorization: Bearer $TOKEN")"
