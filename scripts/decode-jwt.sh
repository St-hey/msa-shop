#!/usr/bin/env bash
TOKEN=${1:?"사용법: decode-jwt.sh <토큰>"}
PAYLOAD=$(echo "$TOKEN" | cut -d. -f2 | tr '_-' '/+')
case $(( ${#PAYLOAD} % 4 )) in
  2) PAYLOAD="$PAYLOAD==" ;;
  3) PAYLOAD="$PAYLOAD=" ;;
esac
echo "$PAYLOAD" | base64 -d
echo
