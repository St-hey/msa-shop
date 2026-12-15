param(
    [Parameter(Mandatory = $true)][string]$File
)

$compose = Join-Path $PSScriptRoot "..\infra\compose.yaml"
Get-Content -Raw $File | docker compose -f $compose exec -T mariadb mariadb -uroot -proot1234
if ($LASTEXITCODE -eq 0) { Write-Host "실행했습니다: $File" }
