param(
  [switch]$LocalDb,
  [string]$DeepSeekApiKey = "",
  [switch]$MailEnabled,
  [string]$QqMailUsername = "",
  [string]$QqMailAuthCode = "",
  [switch]$OssEnabled,
  [string]$OssEndpoint = "",
  [string]$OssBucketName = "",
  [string]$OssAccessKeyId = "",
  [string]$OssAccessKeySecret = "",
  [string]$OssPublicBaseUrl = "",
  [string]$OssDir = "counselor/uploads"
)

$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root "backend"
$frontend = Join-Path $root "frontend"
$logs = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logs | Out-Null

Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
Get-NetTCPConnection -LocalPort 8081 -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }

Push-Location $backend
mvn -q -DskipTests package
$jar = Join-Path $backend "target\counselor-backend-1.0.0.jar"
$profileArg = if ($LocalDb) { "--spring.profiles.active=local" } else { "" }
$env:AI_PROVIDER = "deepseek"
if ($DeepSeekApiKey) {
  $env:DEEPSEEK_API_KEY = $DeepSeekApiKey
}
if ($MailEnabled) {
  $env:MAIL_ENABLED = "true"
}
if ($QqMailUsername) {
  $env:QQ_MAIL_USERNAME = $QqMailUsername
}
if ($QqMailAuthCode) {
  $env:QQ_MAIL_AUTH_CODE = $QqMailAuthCode
}
if ($OssEnabled) {
  $env:OSS_ENABLED = "true"
}
if ($OssEndpoint) {
  $env:OSS_ENDPOINT = $OssEndpoint
}
if ($OssBucketName) {
  $env:OSS_BUCKET_NAME = $OssBucketName
}
if ($OssAccessKeyId) {
  $env:OSS_ACCESS_KEY_ID = $OssAccessKeyId
}
if ($OssAccessKeySecret) {
  $env:OSS_ACCESS_KEY_SECRET = $OssAccessKeySecret
}
if ($OssPublicBaseUrl) {
  $env:OSS_PUBLIC_BASE_URL = $OssPublicBaseUrl
}
if ($OssDir) {
  $env:OSS_DIR = $OssDir
}
Start-Process -FilePath "java" -ArgumentList @("-jar", $jar, $profileArg) -WorkingDirectory $backend -RedirectStandardOutput (Join-Path $logs "backend.log") -RedirectStandardError (Join-Path $logs "backend.err.log") -WindowStyle Hidden
Pop-Location

Start-Process -FilePath "cmd.exe" -ArgumentList @("/c", "npm.cmd run serve") -WorkingDirectory $frontend -RedirectStandardOutput (Join-Path $logs "frontend.log") -RedirectStandardError (Join-Path $logs "frontend.err.log") -WindowStyle Hidden

Write-Host "Backend: http://127.0.0.1:8080/api"
Write-Host "Frontend: http://127.0.0.1:8081"
Write-Host "LAN URL:  http://$((Get-NetIPAddress -AddressFamily IPv4 | Where-Object { $_.IPAddress -notlike '127.*' -and $_.InterfaceAlias -notlike '*VMware*' } | Select-Object -First 1 -ExpandProperty IPAddress)):8081"
