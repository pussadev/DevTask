param([switch]$Offline)
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
function Invoke-Docker {
    & docker @args
    if ($LASTEXITCODE -ne 0) { throw "Falha do Docker (codigo $LASTEXITCODE)." }
}
function New-Secret {
    $bytes = New-Object byte[] 32
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    [Convert]::ToBase64String($bytes)
}
Invoke-Docker info --format '{{.ServerVersion}}'
if (-not (Test-Path docker-compose.yml)) { throw 'docker-compose.yml ausente.' }
if (-not (Test-Path .env.docker)) {
    # Never rotate credentials for an existing database volume.
    $projectName = if ($env:COMPOSE_PROJECT_NAME) { $env:COMPOSE_PROJECT_NAME } else { 'devtask' }
    $existing = & docker volume ls -q --filter "label=com.docker.compose.project=$projectName"
    if ($LASTEXITCODE -ne 0) { throw 'Falha ao verificar volumes.' }
    if ($existing) { throw 'Volume devtask existente sem .env.docker. Recupere o arquivo original; nao gere novas credenciais.' }
    $sa = 'Aa1!' + (New-Secret).Replace('+','A').Replace('/','B').TrimEnd('=')
    $db = 'Bb2!' + (New-Secret).Replace('+','C').Replace('/','D').TrimEnd('=')
    $jwt = New-Secret
    @("DEVTASK_DOCKER_SA_PASSWORD=$sa", "DEVTASK_DOCKER_DB_PASSWORD=$db", "DEVTASK_DOCKER_JWT_SECRET=$jwt") | Set-Content -Encoding ASCII .env.docker
}
$compose = @('compose','--env-file','.env.docker','-f','docker-compose.yml','-f','docker-compose.distribuicao.yml')
Invoke-Docker @compose config --quiet
if ($Offline) {
    if (Test-Path 'devtask-images.tar') { Invoke-Docker image load -i devtask-images.tar }
    Invoke-Docker @compose up -d --no-build --pull never
} else {
    Invoke-Docker @compose up -d --build
}
$ready = $false
for ($i=0; $i -lt 90; $i++) {
    try {
        $page = Invoke-WebRequest -Uri 'http://localhost:3000/login' -UseBasicParsing -TimeoutSec 3
        $api = & curl.exe --silent --output NUL --write-out '%{http_code}' --max-time 3 'http://localhost:3000/api/usuarios/me'
        if ($page.StatusCode -eq 200 -and $LASTEXITCODE -eq 0 -and $api -eq '401') { $ready = $true; break }
    } catch {}
    Start-Sleep -Seconds 2
}
Invoke-Docker @compose ps -a
if (-not $ready) { throw 'Frontend/API nao ficaram prontos. Consulte docker compose logs backend frontend.' }
Write-Host 'DevTask disponivel em http://localhost:3000 (API protegida respondeu 401).'
Start-Process 'http://localhost:3000'
