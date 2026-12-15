param(
    [string]$Target = (Join-Path $HOME "msa-shop-config")
)

$source = Join-Path $PSScriptRoot "..\docs\msa-shop-config"
if (-not (Test-Path (Join-Path $source "*.yml"))) {
    Write-Host "이 폴더의 docs/msa-shop-config 에는 견본 yml 이 없습니다. 설정 저장소를 만들지 않았습니다"
    Write-Host "Day 7 의 설정 저장소 견본은 다음 날 폴더(day08-start)에 있습니다. 그 폴더에서 실행합니다"
    exit 1
}
if (Test-Path (Join-Path $Target ".git")) {
    Write-Host "이미 설정 저장소가 있습니다: $Target"
    Write-Host "덮어쓰지 않았습니다. 견본으로 다시 만들려면 그 폴더를 지우고 다시 실행합니다:"
    Write-Host "  Remove-Item -Recurse -Force `"$Target`""
    Write-Host "다른 곳에 만들려면 -Target 으로 경로를 줍니다"
    exit 1
}

New-Item -ItemType Directory -Force $Target | Out-Null
Copy-Item (Join-Path $source "*.yml") $Target
git -C $Target init -b main
git -C $Target add .
git -C $Target -c user.name="msa-shop" -c user.email="msa-shop@example.com" commit -m "설정 저장소의 견본"
Write-Host "설정 저장소를 만들었습니다: $Target"
git -C $Target log --oneline
