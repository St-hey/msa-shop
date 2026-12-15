#!/usr/bin/env bash
PASSWORD=${1:?"사용법: make-keystore.sh <키 저장소 비밀번호> [폴더]"}
DIR=${2:-"$HOME/msa-shop-keys"}
FILE="$DIR/config-service.p12"

if [ -f "$FILE" ]; then
  echo "이미 키 저장소 파일이 있습니다: $FILE"
  exit 1
fi
mkdir -p "$DIR"
keytool -genkeypair -alias shop-config -keyalg RSA -keysize 2048 -validity 3650 \
  -storetype PKCS12 -keystore "$FILE" -storepass "$PASSWORD" \
  -dname "CN=config-service,O=msa-shop,C=KR" || exit 1
echo "키 저장소를 만들었습니다: $FILE"
echo "config-service 를 띄우는 터미널에서 먼저 이렇게 정합니다:"
echo "  export KEYSTORE_PASSWORD=$PASSWORD"
