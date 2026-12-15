param(
    [int]$Count = 60,
    [int]$IntervalMs = 1000,
    [string]$Url = "http://localhost:8080/members/1/orders"
)

$ok = 0
$fail = 0
Write-Host "$Url 을 $Count 번 호출합니다 (간격 $IntervalMs ms)"
for ($i = 1; $i -le $Count; $i++) {
    $result = "성공"
    try {
        Invoke-RestMethod -Uri $Url -TimeoutSec 5 | Out-Null
        $ok++
    } catch {
        $fail++
        $result = "실패"
    }
    Write-Host ("{0}  {1,3}  {2}" -f (Get-Date -Format "HH:mm:ss"), $i, $result)
    Start-Sleep -Milliseconds $IntervalMs
}
Write-Host "성공 $ok, 실패 $fail"
