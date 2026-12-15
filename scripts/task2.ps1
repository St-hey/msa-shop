# 종합 과제 2 의 Compose 명령을 줄여 쓴다. 파일 셋(인프라, 서비스 여덟 개, 배송 서비스)을 함께 준다.
# 사용: .\scripts\task2.ps1 up -d --build
#       .\scripts\task2.ps1 ps
#       .\scripts\task2.ps1 logs -f delivery-service
#       .\scripts\task2.ps1 stop delivery-service
#       .\scripts\task2.ps1 down
$infra = Join-Path (Split-Path $PSScriptRoot -Parent) "infra"
docker compose -f (Join-Path $infra "compose.yaml") -f (Join-Path $infra "compose.apps.yaml") -f (Join-Path $infra "compose.task2.yaml") @args
exit $LASTEXITCODE
