$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
docker compose up -d --build
docker compose ps
Pop-Location
