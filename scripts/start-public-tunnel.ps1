$root = Split-Path -Parent $PSScriptRoot
$logs = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logs | Out-Null

$cloudflared = (Get-Command cloudflared.exe -ErrorAction SilentlyContinue).Source
if (-not $cloudflared) {
  $cloudflared = "C:\Program Files (x86)\cloudflared\cloudflared.exe"
}

if (-not (Test-Path $cloudflared)) {
  Write-Host "cloudflared is not installed. Installing with winget..."
  winget install --id Cloudflare.cloudflared --silent --accept-package-agreements --accept-source-agreements
  $cloudflared = (Get-Command cloudflared.exe -ErrorAction SilentlyContinue).Source
  if (-not $cloudflared) {
    $cloudflared = "C:\Program Files (x86)\cloudflared\cloudflared.exe"
  }
}

Get-Process cloudflared -ErrorAction SilentlyContinue | Stop-Process -Force
Remove-Item -LiteralPath (Join-Path $logs "cloudflared.log"), (Join-Path $logs "cloudflared.err.log") -ErrorAction SilentlyContinue

Start-Process -FilePath $cloudflared -ArgumentList @("tunnel", "--url", "http://127.0.0.1:8081") -WorkingDirectory $root -RedirectStandardOutput (Join-Path $logs "cloudflared.log") -RedirectStandardError (Join-Path $logs "cloudflared.err.log") -WindowStyle Hidden
Start-Sleep -Seconds 12

$url = Select-String -Path (Join-Path $logs "cloudflared.err.log") -Pattern "https://.*trycloudflare.com" | Select-Object -Last 1
if ($url) {
  Write-Host $url.Matches.Value
} else {
  Write-Host "Tunnel is starting. Check logs/cloudflared.err.log for the public URL."
}
