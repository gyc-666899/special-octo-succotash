param(
  [string]$MysqlBin = "E:\mysql-8.0\mysql-8.0.44-winx64\bin\mysql.exe",
  [string]$Username = "root",
  [string]$Password = "mysql123"
)

$root = Split-Path -Parent $PSScriptRoot
$schema = Join-Path $root "backend\src\main\resources\schema.sql"
$tempSchema = Join-Path $env:TEMP "counselor_schema_import.sql"

Copy-Item -LiteralPath $schema -Destination $tempSchema -Force

# Use cmd input redirection so MySQL reads the UTF-8 file bytes directly.
# PowerShell pipelines can transcode Chinese text and corrupt it into question marks.
$command = "`"$MysqlBin`" -u$Username -p$Password --default-character-set=utf8mb4 < `"$tempSchema`""
cmd.exe /c $command
