#!/usr/bin/env bash
COUNT=${1:-60}
INTERVAL=${2:-1}
URL=${3:-http://localhost:8080/members/1/orders}

ok=0
fail=0
echo "$URL 을 $COUNT 번 호출합니다 (간격 ${INTERVAL}초)"
for i in $(seq "$COUNT"); do
  code=$(curl -s -o /dev/null -m 5 -w "%{http_code}" "$URL")
  if [ "$code" = "200" ]; then ok=$((ok + 1)); result="성공"; else fail=$((fail + 1)); result="실패($code)"; fi
  printf "%s  %3d  %s\n" "$(date +%H:%M:%S)" "$i" "$result"
  sleep "$INTERVAL"
done
echo "성공 $ok, 실패 $fail"
