param(
    [Parameter(Mandatory = $true)][string]$Token,
    [int[]]$Workers = @(5, 15, 30),
    [int]$PerWorker = 20,
    [string]$Url = "http://localhost:8000/orders",
    [int]$ProductId = 1
)

$body = '{"productId":' + $ProductId + ',"quantity":1}'
Write-Host "주문 요청을 보냅니다: $Url (상품 $ProductId, 한 갈래에 $PerWorker 건)"
Write-Host ("{0,8} {1,8} {2,10} {3,10} {4,10}  {5}" -f "갈래", "요청", "평균(ms)", "최대(ms)", "걸린(s)", "상태 코드별 건수")

foreach ($w in $Workers) {
    $all = [System.Diagnostics.Stopwatch]::StartNew()
    $jobs = 1..$w | ForEach-Object {
        Start-Job -ScriptBlock {
            param($n, $url, $body, $token)
            $headers = @{ Authorization = "Bearer $token" }
            for ($i = 0; $i -lt $n; $i++) {
                $sw = [System.Diagnostics.Stopwatch]::StartNew()
                $status = 0
                try {
                    $r = Invoke-WebRequest -UseBasicParsing -Method Post -Uri $url -Headers $headers -ContentType "application/json" -Body $body -TimeoutSec 60
                    $status = [int]$r.StatusCode
                } catch {
                    if ($_.Exception.Response) { $status = [int]$_.Exception.Response.StatusCode }
                }
                $sw.Stop()
                New-Object PSObject -Property @{ Status = $status; Ms = $sw.ElapsedMilliseconds }
            }
        } -ArgumentList $PerWorker, $Url, $body, $Token
    }
    $results = $jobs | Wait-Job | Receive-Job
    $jobs | Remove-Job
    $all.Stop()

    $stat = $results | Measure-Object -Property Ms -Average -Maximum
    $codes = ($results | Group-Object Status | Sort-Object Name | ForEach-Object { "$($_.Name): $($_.Count)" }) -join ", "
    Write-Host ("{0,8} {1,8} {2,10:N0} {3,10:N0} {4,10:N1}  {5}" -f $w, $results.Count, $stat.Average, $stat.Maximum, $all.Elapsed.TotalSeconds, $codes)
}
Write-Host "끝. 상태 코드 0 은 응답을 받지 못한 요청입니다"
