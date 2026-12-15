#!/usr/bin/env bash
# docs/msa-shop-config 의 yml 로 k8s/base/config-repo.yaml (ConfigMap msa-shop-config) 을 다시 쓰고 클러스터에 적용한다.
# 쿠버네티스의 설정 서버는 이 ConfigMap 을 /config-repo 에 붙여서 읽는다.
# 사용: ./scripts/k8s-config-repo.sh              파일을 다시 쓰고 적용한다
#       ./scripts/k8s-config-repo.sh --no-apply   파일만 다시 쓴다
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/k8s/base/config-repo.yaml"
ARGS=()
for f in "$ROOT"/docs/msa-shop-config/*.yml; do ARGS+=("--from-file=$f"); done

kubectl create configmap msa-shop-config "${ARGS[@]}" --dry-run=client -o yaml > "$OUT.tmp" || { rm -f "$OUT.tmp"; exit 1; }
mv "$OUT.tmp" "$OUT"
echo "다시 썼습니다: $OUT"
[ "$1" = "--no-apply" ] && exit 0

kubectl apply -n shop -f "$OUT" || exit 1
echo "ConfigMap 을 바꿨습니다. 파드 안의 파일이 바뀌는 데 1분쯤 걸립니다."
echo "서비스는 뜰 때 설정을 읽습니다. 다시 띄웁니다: kubectl rollout restart deployment/order-service -n shop"
