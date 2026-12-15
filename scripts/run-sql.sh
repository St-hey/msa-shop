#!/usr/bin/env bash
FILE=${1:?"SQL 파일 경로를 적어 주세요"}
COMPOSE="$(dirname "$0")/../infra/compose.yaml"

docker compose -f "$COMPOSE" exec -T mariadb mariadb -uroot -proot1234 < "$FILE" && echo "실행했습니다: $FILE"
