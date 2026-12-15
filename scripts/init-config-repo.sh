#!/usr/bin/env bash
TARGET=${1:-"$HOME/msa-shop-config"}
SOURCE="$(cd "$(dirname "$0")/../docs/msa-shop-config" && pwd)"

if ! ls "$SOURCE"/*.yml >/dev/null 2>&1; then
  echo "이 폴더의 docs/msa-shop-config 에는 견본 yml 이 없습니다. 설정 저장소를 만들지 않았습니다"
  echo "Day 7 의 설정 저장소 견본은 다음 날 폴더(day08-start)에 있습니다. 그 폴더에서 실행합니다"
  exit 1
fi
if [ -d "$TARGET/.git" ]; then
  echo "이미 설정 저장소가 있습니다: $TARGET"
  echo "덮어쓰지 않았습니다. 견본으로 다시 만들려면 그 폴더를 지우고 다시 실행합니다:"
  echo "  rm -rf \"$TARGET\""
  echo "다른 곳에 만들려면 경로를 인자로 줍니다"
  exit 1
fi

mkdir -p "$TARGET"
cp "$SOURCE"/*.yml "$TARGET"/
git -C "$TARGET" init -b main
git -C "$TARGET" add .
git -C "$TARGET" -c user.name="msa-shop" -c user.email="msa-shop@example.com" commit -m "설정 저장소의 견본"
echo "설정 저장소를 만들었습니다: $TARGET"
git -C "$TARGET" log --oneline
