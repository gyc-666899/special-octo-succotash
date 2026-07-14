param(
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
$logs = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logs | Out-Null

Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | ForEach-Object {
  Stop-Process -Id $_.OwningProcess -Force
}

Push-Location $backend
mvn.cmd -q -DskipTests package
Pop-Location

$env:MYSQL_HOST = "127.0.0.1"
$env:MYSQL_PORT = "3306"
$env:MYSQL_DATABASE = "counselor_manage"
$env:MYSQL_USERNAME = "root"
$env:MYSQL_PASSWORD = "mysql123"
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

$jar = Join-Path $backend "target\counselor-backend-1.0.0.jar"
Start-Process -FilePath "java.exe" `
  -ArgumentList @("-jar", $jar) `
  -WorkingDirectory $root `
  -RedirectStandardOutput (Join-Path $logs "counselor-backend.log") `
  -RedirectStandardError (Join-Path $logs "counselor-backend.err.log") `
  -WindowStyle Hidden

Start-Sleep -Seconds 3
Write-Host "Backend: http://127.0.0.1:8080/api"
Write-Host "Mail enabled: $($env:MAIL_ENABLED)"
Write-Host "OSS enabled: $($env:OSS_ENABLED)"
