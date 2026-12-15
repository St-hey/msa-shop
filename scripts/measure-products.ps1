param(
    [int]$Count = 20,
    [string]$Url = "http://localhost:8080/products"
)

$times = 1..$Count | ForEach-Object {
    (Measure-Command { Invoke-RestMethod -Uri $Url | Out-Null }).TotalMilliseconds
}
$avg = ($times | Measure-Object -Average).Average
$max = ($times | Measure-Object -Maximum).Maximum
Write-Host ("상품 목록 조회 {0}회: 평균 {1:N1} ms, 최대 {2:N1} ms" -f $Count, $avg, $max)
