param(
    [int]$IntervalSec = 1
)

$compose = Join-Path $PSScriptRoot "..\infra\compose.yaml"
Write-Host "orders 테이블의 줄 수를 $IntervalSec 초마다 셉니다. 멈추려면 Ctrl+C"
while ($true) {
    $count = docker compose -f $compose exec -T mariadb mariadb -uroot -proot1234 -N -e "SELECT COUNT(*) FROM orderdb.orders"
    Write-Host ("{0}  {1}" -f (Get-Date -Format "HH:mm:ss"), $count)
    Start-Sleep -Seconds $IntervalSec
}
