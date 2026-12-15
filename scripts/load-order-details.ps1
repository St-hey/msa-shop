param(
    [Parameter(Mandatory = $true)][string]$Token,
    [Parameter(Mandatory = $true)][string]$OrderId,
    [int]$Workers = 40,
    [int]$PerWorker = 3,
    [string]$Url = "http://localhost:8000/orders"
)

$target = "$Url/$OrderId"
Write-Host "주문 상세 조회를 보냅니다: $target ($Workers 갈래, 한 갈래에 $PerWorker 건)"

$all = [System.Diagnostics.Stopwatch]::StartNew()
$jobs = 1..$Workers | ForEach-Object {
    Start-Job -ScriptBlock {
        param($n, $url, $token)
        $headers = @{ Authorization = "Bearer $token" }
        for ($i = 0; $i -lt $n; $i++) {
            $sw = [System.Diagnostics.Stopwatch]::StartNew()
            $status = 0
            try {
                $r = Invoke-WebRequest -UseBasicParsing -Method Get -Uri $url -Headers $headers -TimeoutSec 60
                $status = [int]$r.StatusCode
            } catch {
                if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
            }
            $sw.Stop()
            New-Object PSObject -Property @{ Status = $status; Ms = $sw.ElapsedMilliseconds; At = (Get-Date -Format "HH:mm:ss") }
        }
    } -ArgumentList $PerWorker, $target, $Token
}

$results = @()
while ($jobs | Where-Object { $_.State -eq "Running" }) {
    foreach ($r in ($jobs | Receive-Job)) {
        $results += $r
        Write-Host ("{0}  상태 {1,3}  {2,6:N0} ms" -f $r.At, $r.Status, $r.Ms)
    }
    Start-Sleep -Milliseconds 500
}
foreach ($r in ($jobs | Receive-Job)) {
    $results += $r
    Write-Host ("{0}  상태 {1,3}  {2,6:N0} ms" -f $r.At, $r.Status, $r.Ms)
}
$jobs | Remove-Job
$all.Stop()

$stat = $results | Measure-Object -Property Ms -Average -Maximum
$codes = ($results | Group-Object Status | Sort-Object Name | ForEach-Object { "$($_.Name): $($_.Count)" }) -join ", "
Write-Host ("요청 {0}건, 평균 {1:N0} ms, 최대 {2:N0} ms, 걸린 시간 {3:N1} s, 상태 코드별 건수 {4}" -f $results.Count, $stat.Average, $stat.Maximum, $all.Elapsed.TotalSeconds, $codes)
Write-Host "끝. 상태 코드 0 은 응답을 받지 못한 요청입니다"
