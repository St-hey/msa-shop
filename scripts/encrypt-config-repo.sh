#!/usr/bin/env bash
TARGET=${1:-"$HOME/msa-shop-config"}
CONFIG_SERVER=${2:-http://localhost:8888}
COUNT=0

for FILE in "$TARGET"/*.yml; do
  TMP="$FILE.tmp"
  : > "$TMP"
  while IFS= read -r LINE || [ -n "$LINE" ]; do
    if [[ "$LINE" =~ ^([[:space:]]*(password|secret):[[:space:]]*)([^[:space:]].*)$ ]] && [[ "${BASH_REMATCH[3]}" != *"{cipher}"* ]]; then
      PREFIX="${BASH_REMATCH[1]}"
      VALUE="${BASH_REMATCH[3]}"
      CIPHER=$(curl -s -X POST "$CONFIG_SERVER/encrypt" -H "Content-Type: text/plain" --data-binary "$VALUE") || exit 1
      echo "${PREFIX}'{cipher}${CIPHER}'" >> "$TMP"
      COUNT=$((COUNT + 1))
      echo "암호문으로 바꿨습니다: $(basename "$FILE")"
    else
      echo "$LINE" >> "$TMP"
    fi
  done < "$FILE"
  mv "$TMP" "$FILE"
done

if [ "$COUNT" -eq 0 ]; then
  echo "바꿀 평문 값이 없습니다"
  exit 0
fi
git -C "$TARGET" add .
git -C "$TARGET" -c user.name="msa-shop" -c user.email="msa-shop@example.com" commit -m "비밀 값을 암호문으로 바꾼다"
echo "$COUNT 개를 바꾸고 커밋했습니다. 서비스에 반영하려면 busrefresh 를 보내거나 다시 띄웁니다"
