param(
    [Parameter(Mandatory = $true)][string]$Token
)

$parts = $Token.Split('.')
if ($parts.Count -ne 3) {
    Write-Host "토큰은 점(.) 두 개로 나뉜 세 부분이어야 합니다"
    exit 1
}
$payload = $parts[1].Replace('-', '+').Replace('_', '/')
switch ($payload.Length % 4) {
    2 { $payload += '==' }
    3 { $payload += '=' }
}
[Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($payload))
