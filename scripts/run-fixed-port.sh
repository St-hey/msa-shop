#!/usr/bin/env bash
# 사용: ./scripts/run-fixed-port.sh <서비스> [더 줄 인자...]
#   예: ./scripts/run-fixed-port.sh order
#       ./scripts/run-fixed-port.sh product --shop.chaos.delay-ms=2000
# 서비스 이름과 고정 포트. 8083 은 Kafka Connect 가 쓴다. delivery(8088)는 종합 과제 2 의 배송 서비스다
SERVICE=${1:?"서비스 이름을 적어 주세요: config discovery gateway order product member payment notification delivery"}
shift
case "$SERVICE" in
  config) PORT=8888 ;;
  discovery) PORT=8761 ;;
  gateway) PORT=8000 ;;
  order) PORT=8081 ;;
  product) PORT=8084 ;;
  member) PORT=8085 ;;
  payment) PORT=8086 ;;
  notification) PORT=8087 ;;
  delivery) PORT=8088 ;;
  *) echo "모르는 서비스입니다: $SERVICE"; exit 1 ;;
esac

if [ "$SERVICE" = "config" ] && [ -z "$KEYSTORE_PASSWORD" ]; then
  echo "KEYSTORE_PASSWORD 환경 변수가 없습니다. 먼저 export KEYSTORE_PASSWORD=... 를 실행합니다"
  exit 1
fi

APP_ARGS="--server.port=$PORT"
if [ $# -gt 0 ]; then APP_ARGS="$APP_ARGS $*"; fi

echo "$SERVICE-service 를 $PORT 포트로 띄웁니다. 인자: $APP_ARGS"
cd "$(dirname "$0")/../$SERVICE-service" && ./gradlew bootRun --args="$APP_ARGS"
