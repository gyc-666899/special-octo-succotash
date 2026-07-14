$root = Split-Path -Parent $PSScriptRoot
$logs = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logs | Out-Null

Push-Location (Join-Path $root "frontend")
npm.cmd run build
Pop-Location

Get-NetTCPConnection -LocalPort 8090 -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
Get-Process cloudflared -ErrorAction SilentlyContinue | Stop-Process -Force
Remove-Item -LiteralPath (Join-Path $logs "prod-server.log"), (Join-Path $logs "prod-server.err.log"), (Join-Path $logs "cloudflared.log"), (Join-Path $logs "cloudflared.err.log") -ErrorAction SilentlyContinue

Start-Process -FilePath "node" -ArgumentList @("scripts\prod-server.js") -WorkingDirectory $root -RedirectStandardOutput (Join-Path $logs "prod-server.log") -RedirectStandardError (Join-Path $logs "prod-server.err.log") -WindowStyle Hidden

$cloudflared = (Get-Command cloudflared.exe -ErrorAction SilentlyContinue).Source
if (-not $cloudflared) {
  $cloudflared = "C:\Program Files (x86)\cloudflared\cloudflared.exe"
}
if (-not (Test-Path $cloudflared)) {
  winget install --id Cloudflare.cloudflared --silent --accept-package-agreements --accept-source-agreements
  $cloudflared = (Get-Command cloudflared.exe -ErrorAction SilentlyContinue).Source
}

Start-Sleep -Seconds 2
Start-Process -FilePath $cloudflared -ArgumentList @("tunnel", "--protocol", "quic", "--url", "http://127.0.0.1:8090") -WorkingDirectory $root -RedirectStandardOutput (Join-Path $logs "cloudflared.log") -RedirectStandardError (Join-Path $logs "cloudflared.err.log") -WindowStyle Hidden
Start-Sleep -Seconds 15

$url = Select-String -Path (Join-Path $logs "cloudflared.err.log") -Pattern "https://.*trycloudflare.com" | Select-Object -Last 1
if ($url) {
  Write-Host $url.Matches.Value
} else {
  Write-Host "Tunnel is starting. Check logs/cloudflared.err.log for the public URL."
}
