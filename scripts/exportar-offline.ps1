$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$compose = @('compose','--env-file','.env.docker','-f','docker-compose.yml','-f','docker-compose.distribuicao.yml')
$images = @(& docker @compose config --images | Sort-Object -Unique)
if ($LASTEXITCODE -ne 0 -or $images.Count -lt 3) { throw 'Nao foi possivel identificar as imagens.' }
foreach ($img in $images) {
    & docker image inspect $img --format '{{.Id}}'
    if ($LASTEXITCODE -ne 0) { throw "Imagem ausente: $img. Execute a inicializacao online primeiro." }
}
& docker image save -o devtask-images.tar @images
if ($LASTEXITCODE -ne 0) { throw 'Falha ao exportar imagens.' }
Get-Item devtask-images.tar | Select-Object Name,Length
Write-Host 'Copie o TAR separadamente para o pendrive. Nao envie .env.docker nem volumes.'
