#!/usr/bin/env pwsh
$ErrorActionPreference = 'Stop'
Set-Location "$PSScriptRoot/.."
docker compose -f docker-compose.yml up -d --build
Write-Host 'Services started: frontend(http://localhost), backend(http://localhost:8080)'
