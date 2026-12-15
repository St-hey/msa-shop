param(
    [Parameter(Mandatory = $true, Position = 0)]
    [ValidateSet("config", "discovery", "gateway", "order", "product", "member", "payment", "notification", "delivery")]
    [string]$Service,
    [Parameter(Position = 1, ValueFromRemainingArguments = $true)]
    [string[]]$Extra
)

# 서비스 이름과 고정 포트. 8083 은 Kafka Connect 가 쓴다. delivery(8088)는 종합 과제 2 의 배송 서비스다
$ports = @{
    config = 8888; discovery = 8761; gateway = 8000
    order = 8081; product = 8084; member = 8085; payment = 8086; notification = 8087; delivery = 8088
}

$port = $ports[$Service]
$dir = Join-Path $PSScriptRoot "..\$Service-service"
$appArgs = "--server.port=$port"
if ($Extra) { $appArgs = $appArgs + " " + ($Extra -join " ") }

if ($Service -eq "config" -and -not $env:KEYSTORE_PASSWORD) {
    Write-Host "KEYSTORE_PASSWORD 환경 변수가 없습니다. 먼저 `$env:KEYSTORE_PASSWORD 를 정합니다"
    exit 1
}

$Host.UI.RawUI.WindowTitle = "$Service-service :$port"
Write-Host "$Service-service 를 $port 포트로 띄웁니다. 인자: $appArgs"
Push-Location $dir
try {
    & .\gradlew.bat bootRun "--args=$appArgs"
} finally {
    Pop-Location
}
