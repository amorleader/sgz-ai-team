$ErrorActionPreference = 'Stop'

$ServerIp = '159.75.114.169'
$ServerUser = 'ubuntu'
$ServerPass = 'Wen19941227'
$ProjectRoot = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$RemoteAppDir = '/opt/sgz-auto-match'

function Invoke-Plink {
    param([string]$Cmd)
    & 'C:\Program Files (x86)\PuTTY\plink.exe' -ssh "$ServerUser@$ServerIp" -pw $ServerPass -batch $Cmd
}

function Invoke-PSCP {
    param([string]$LocalPath, [string]$RemotePath)
    & 'C:\Program Files (x86)\PuTTY\pscp.exe' -pw $ServerPass -r $LocalPath "$ServerUser@${ServerIp}:$RemotePath"
}

Write-Host 'Step 1: prepare server dependencies...'
Invoke-Plink "mkdir -p $RemoteAppDir"

Write-Host 'Step 2: upload project...'
Invoke-PSCP "$ProjectRoot\backend" $RemoteAppDir
Invoke-PSCP "$ProjectRoot\frontend" $RemoteAppDir
Invoke-PSCP "$ProjectRoot\deploy" $RemoteAppDir
Invoke-PSCP "$ProjectRoot\docs" $RemoteAppDir
Invoke-PSCP "$ProjectRoot\README.md" $RemoteAppDir

Write-Host 'Step 3: run bootstrap...'
Invoke-Plink "cd $RemoteAppDir && chmod +x deploy/scripts/server-bootstrap.sh && bash deploy/scripts/server-bootstrap.sh"

Write-Host 'Step 4: start services...'
Invoke-Plink "cd $RemoteAppDir/deploy && docker compose --env-file .env -f docker-compose.yml up -d --build"

Write-Host 'Step 5: create admin account...'
Invoke-Plink 'sleep 5; curl -s -X POST http://127.0.0.1:8080/api/v1/auth/register -H "Content-Type: application/json" -d ''{"username":"admin","password":"Admin@123456","email":"admin@example.com"}'' || true'
Invoke-Plink "cd $RemoteAppDir/deploy && docker compose exec -T postgres psql -U sgz -d sgz_match -c \"UPDATE user_account SET role='ADMIN' WHERE username='admin';\" || true"

Write-Host 'Step 6: check status...'
Invoke-Plink "cd $RemoteAppDir/deploy && docker compose ps"
Invoke-Plink "curl -s http://127.0.0.1:8080/actuator/health"

Write-Host 'Step 7: capture backend logs...'
Invoke-Plink "cd $RemoteAppDir/deploy && docker compose logs --since=10m backend > /tmp/recent_backend.log 2>&1 && cat /tmp/recent_backend.log"

Write-Host 'Remote deployment completed.'
