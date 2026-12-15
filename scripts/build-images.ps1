param(
    [Parameter(Position = 0, ValueFromRemainingArguments = $true)]
    [string[]]$Services,
    [string]$Tag = "1.0.0"
)

# 사용: .\scripts\build-images.ps1                  서비스 여덟 개를 모두 만든다
#       .\scripts\build-images.ps1 order product    고른 서비스만 만든다
#       .\scripts\build-images.ps1 order -Tag 1.0.1 꼬리표를 바꿔 만든다
#       .\scripts\build-images.ps1 delivery order 종합 과제 2: 배송 서비스와 주문 서비스만 다시 만든다
# delivery 는 종합 과제 2 의 배송 서비스다. 이름을 주지 않았을 때는 delivery-service 폴더가 있을 때만 만든다
$all = @("config", "discovery", "gateway", "order", "product", "member", "payment", "notification", "delivery")
$root = Split-Path $PSScriptRoot -Parent
if (-not $Services) {
    $Services = $all | Where-Object { $_ -ne "delivery" -or (Test-Path (Join-Path $root "delivery-service")) }
}

foreach ($s in $Services) {
    if ($all -notcontains $s) {
        Write-Host "모르는 서비스입니다: $s (쓸 수 있는 이름: $($all -join ', '))"
        exit 1
    }
    $dir = Join-Path $root "$s-service"
    if (-not (Test-Path (Join-Path $dir "Dockerfile"))) {
        Write-Host "$s-service 에 Dockerfile 이 없습니다"
        exit 1
    }
    Write-Host "== $s-service: jar 를 만듭니다"
    Push-Location $dir
    try {
        & .\gradlew.bat bootJar
        $code = $LASTEXITCODE
    } finally {
        Pop-Location
    }
    if ($code -ne 0) {
        Write-Host "$s-service 의 bootJar 가 실패했습니다"
        exit 1
    }
    Write-Host "== $s-service: 이미지를 만듭니다 (msa-shop/$s-service:$Tag)"
    docker build -t "msa-shop/$s-service:$Tag" $dir
    if ($LASTEXITCODE -ne 0) {
        Write-Host "$s-service 의 docker build 가 실패했습니다"
        exit 1
    }
}
docker images "msa-shop/*"
