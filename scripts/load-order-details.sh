#!/usr/bin/env bash
# 사용: ./scripts/load-order-details.sh <토큰> <주문 번호> [갈래 수] [한 갈래의 건수] [주소]
TOKEN=${1:?"토큰을 적어 주세요"}
ORDER_ID=${2:?"주문 번호를 적어 주세요"}
WORKERS=${3:-40}
PER_WORKER=${4:-3}
URL=${5:-http://localhost:8000/orders}
TARGET="$URL/$ORDER_ID"

echo "주문 상세 조회를 보냅니다: $TARGET ($WORKERS 갈래, 한 갈래에 $PER_WORKER 건)"
OUT=$(mktemp)
START=$(date +%s)
for n in $(seq "$WORKERS"); do
  (
    for i in $(seq "$PER_WORKER"); do
      LINE=$(curl -s -o /dev/null -m 60 -w "%{http_code} %{time_total}" "$TARGET" -H "Authorization: Bearer $TOKEN")
      echo "$LINE" >> "$OUT"
      echo "$LINE" | awk -v at="$(date +%H:%M:%S)" '{ printf "%s  상태 %3s  %6.0f ms\n", at, $1, $2 * 1000 }'
    done
  ) &
done
wait
END=$(date +%s)
awk -v took="$((END - START))" '
  { n++; ms = $2 * 1000; sum += ms; if (ms > max) max = ms; codes[$1]++ }
  END {
    list = ""
    for (c in codes) list = list (list == "" ? "" : ", ") c ": " codes[c]
    printf "요청 %d건, 평균 %.0f ms, 최대 %.0f ms, 걸린 시간 %d s, 상태 코드별 건수 %s\n", n, (n ? sum / n : 0), max, took, list
  }' "$OUT"
rm -f "$OUT"
echo "끝. 상태 코드 000 은 응답을 받지 못한 요청입니다"
