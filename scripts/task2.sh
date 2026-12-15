#!/usr/bin/env bash
# 종합 과제 2 의 Compose 명령을 줄여 쓴다. 파일 셋(인프라, 서비스 여덟 개, 배송 서비스)을 함께 준다.
# 사용: ./scripts/task2.sh up -d --build
#       ./scripts/task2.sh ps
#       ./scripts/task2.sh logs -f delivery-service
#       ./scripts/task2.sh stop delivery-service
#       ./scripts/task2.sh down
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
docker compose -f "$ROOT/infra/compose.yaml" -f "$ROOT/infra/compose.apps.yaml" -f "$ROOT/infra/compose.task2.yaml" "$@"
