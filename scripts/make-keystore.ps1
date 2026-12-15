param(
    [Parameter(Mandatory = $true)][string]$Password,
    [string]$Dir = (Join-Path $HOME "msa-shop-keys")
)

$file = Join-Path $Dir "config-service.p12"
if (Test-Path $file) {
    Write-Host "이미 키 저장소 파일이 있습니다: $file"
    exit 1
}
New-Item -ItemType Directory -Force $Dir | Out-Null
keytool -genkeypair -alias shop-config -keyalg RSA -keysize 2048 -validity 3650 -storetype PKCS12 -keystore $file -storepass $Password -dname "CN=config-service,O=msa-shop,C=KR"
if ($LASTEXITCODE -ne 0) { exit 1 }
Write-Host "키 저장소를 만들었습니다: $file"
Write-Host "config-service 를 띄우는 터미널에서 먼저 이렇게 정합니다:"
Write-Host ('  $env:KEYSTORE_PASSWORD="' + $Password + '"')
