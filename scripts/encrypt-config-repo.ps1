param(
    [string]$Target = (Join-Path $HOME "msa-shop-config"),
    [string]$ConfigServer = "http://localhost:8888"
)

$utf8 = New-Object System.Text.UTF8Encoding($false)
$count = 0
foreach ($file in Get-ChildItem -Path $Target -Filter *.yml) {
    $lines = [System.IO.File]::ReadAllLines($file.FullName, $utf8)
    $touched = $false
    for ($i = 0; $i -lt $lines.Count; $i++) {
        if ($lines[$i] -match '^(\s*(password|secret):\s*)(\S.*?)\s*$') {
            $prefix = $Matches[1]
            $value = $Matches[3]
            if ($value.Contains("{cipher}")) { continue }
            $cipher = Invoke-RestMethod -Method Post -Uri "$ConfigServer/encrypt" -ContentType "text/plain" -Body $value
            $lines[$i] = $prefix + "'{cipher}" + $cipher + "'"
            $touched = $true
            $count++
            Write-Host ("암호문으로 바꿨습니다: {0} {1}번째 줄" -f $file.Name, ($i + 1))
        }
    }
    if ($touched) { [System.IO.File]::WriteAllLines($file.FullName, $lines, $utf8) }
}

if ($count -eq 0) {
    Write-Host "바꿀 평문 값이 없습니다"
    exit 0
}
git -C $Target add .
git -C $Target -c user.name="msa-shop" -c user.email="msa-shop@example.com" commit -m "비밀 값을 암호문으로 바꾼다"
Write-Host "$count 개를 바꾸고 커밋했습니다. 서비스에 반영하려면 busrefresh 를 보내거나 다시 띄웁니다"
