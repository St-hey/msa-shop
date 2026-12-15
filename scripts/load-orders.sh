#!/usr/bin/env bash
# 사용: ./scripts/load-orders.sh <토큰> ["5 15 30"] [한 갈래의 건수] [주소] [상품 번호]
TOKEN=${1:?"토큰을 적어 주세요"}
WORKERS=${2:-"5 15 30"}
PER_WORKER=${3:-20}
URL=${4:-http://localhost:8000/orders}
PRODUCT_ID=${5:-1}
BODY="{\"productId\":$PRODUCT_ID,\"quantity\":1}"

echo "주문 요청을 보냅니다: $URL (상품 $PRODUCT_ID, 한 갈래에 $PER_WORKER 건)"
printf "%8s %8s %10s %10s %10s  %s\n" "갈래" "요청" "평균(ms)" "최대(ms)" "걸린(s)" "상태 코드별 건수"
for w in $WORKERS; do
  OUT=$(mktemp)
  START=$(date +%s)
  for n in $(seq "$w"); do
    (
      for i in $(seq "$PER_WORKER"); do
        curl -s -o /dev/null -m 60 -w "%{http_code} %{time_total}\n" -X POST "$URL" \
          -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d "$BODY"
      done
    ) >> "$OUT" &
  done
  wait
  END=$(date +%s)
  awk -v w="$w" -v took="$((END - START))" '
    { n++; ms = $2 * 1000; sum += ms; if (ms > max) max = ms; codes[$1]++ }
    END {
      list = ""
      for (c in codes) list = list (list == "" ? "" : ", ") c ": " codes[c]
      printf "%8d %8d %10.0f %10.0f %10d  %s\n", w, n, (n ? sum / n : 0), max, took, list
    }' "$OUT"
  rm -f "$OUT"
done
echo "끝. 상태 코드 000 은 응답을 받지 못한 요청입니다"
