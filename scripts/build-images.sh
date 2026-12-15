#!/usr/bin/env bash
# 사용: ./scripts/build-images.sh                  서비스 여덟 개를 모두 만든다
#       ./scripts/build-images.sh order product    고른 서비스만 만든다
#       TAG=1.0.1 ./scripts/build-images.sh order  꼬리표를 바꿔 만든다
#       ./scripts/build-images.sh delivery order   종합 과제 2: 배송 서비스와 주문 서비스만 다시 만든다
# delivery 는 종합 과제 2 의 배송 서비스다. 이름을 주지 않았을 때는 delivery-service 폴더가 있을 때만 만든다
TAG=${TAG:-1.0.0}
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
ALL="config discovery gateway order product member payment notification delivery"
DEFAULT="config discovery gateway order product member payment notification"
[ -d "$ROOT/delivery-service" ] && DEFAULT="$ALL"
SERVICES=${*:-$DEFAULT}

for s in $SERVICES; do
  case " $ALL " in
    *" $s "*) ;;
    *) echo "모르는 서비스입니다: $s (쓸 수 있는 이름: $ALL)"; exit 1 ;;
  esac
  dir="$ROOT/$s-service"
  if [ ! -f "$dir/Dockerfile" ]; then
    echo "$s-service 에 Dockerfile 이 없습니다"
    exit 1
  fi
  echo "== $s-service: jar 를 만듭니다"
  (cd "$dir" && ./gradlew bootJar) || { echo "$s-service 의 bootJar 가 실패했습니다"; exit 1; }
  echo "== $s-service: 이미지를 만듭니다 (msa-shop/$s-service:$TAG)"
  docker build -t "msa-shop/$s-service:$TAG" "$dir" || { echo "$s-service 의 docker build 가 실패했습니다"; exit 1; }
done
docker images "msa-shop/*"
