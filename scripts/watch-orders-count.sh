#!/usr/bin/env bash
# 사용: ./scripts/watch-orders-count.sh [간격(초)]
INTERVAL=${1:-1}
COMPOSE="$(dirname "$0")/../infra/compose.yaml"

echo "orders 테이블의 줄 수를 $INTERVAL 초마다 셉니다. 멈추려면 Ctrl+C"
while true; do
  COUNT=$(docker compose -f "$COMPOSE" exec -T mariadb mariadb -uroot -proot1234 -N -e "SELECT COUNT(*) FROM orderdb.orders")
  echo "$(date +%H:%M:%S)  $COUNT"
  sleep "$INTERVAL"
done
