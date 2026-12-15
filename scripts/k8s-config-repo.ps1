# docs/msa-shop-config 의 yml 로 k8s/base/config-repo.yaml (ConfigMap msa-shop-config) 을 다시 쓰고 클러스터에 적용한다.
# 쿠버네티스의 설정 서버는 이 ConfigMap 을 /config-repo 에 붙여서 읽는다.
# 사용: .\scripts\k8s-config-repo.ps1            파일을 다시 쓰고 적용한다
#       .\scripts\k8s-config-repo.ps1 -NoApply   파일만 다시 쓴다
param([switch]$NoApply)

# yml 안의 한글이 깨지지 않게 kubectl 의 출력을 UTF-8 로 읽는다
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding $false

$root = Split-Path $PSScriptRoot -Parent
$dir = Join-Path $root "docs\msa-shop-config"
$out = Join-Path $root "k8s\base\config-repo.yaml"
$fromFiles = Get-ChildItem -Path $dir -Filter *.yml | ForEach-Object { "--from-file=$($_.FullName)" }

$yaml = kubectl create configmap msa-shop-config $fromFiles --dry-run=client -o yaml
if ($LASTEXITCODE -ne 0) { exit 1 }
[System.IO.File]::WriteAllLines($out, [string[]]$yaml)
Write-Host "다시 썼습니다: $out"
if ($NoApply) { exit 0 }

kubectl apply -n shop -f $out
if ($LASTEXITCODE -ne 0) { exit 1 }
Write-Host "ConfigMap 을 바꿨습니다. 파드 안의 파일이 바뀌는 데 1분쯤 걸립니다."
Write-Host "서비스는 뜰 때 설정을 읽습니다. 다시 띄웁니다: kubectl rollout restart deployment/order-service -n shop"
