#!/usr/bin/env bash
COUNT=${1:-20}
URL=${2:-http://localhost:8080/products}

for i in $(seq "$COUNT"); do
  curl -s -o /dev/null -w "%{time_total}\n" "$URL"
done | awk '{ s += $1; if ($1 > m) m = $1 } END { printf "상품 목록 조회 %d회: 평균 %.1f ms, 최대 %.1f ms\n", NR, s / NR * 1000, m * 1000 }'
