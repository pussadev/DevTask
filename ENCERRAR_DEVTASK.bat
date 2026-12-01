@echo off
cd /d "%~dp0"
docker compose --env-file .env.docker -f docker-compose.yml -f docker-compose.distribuicao.yml stop
if errorlevel 1 exit /b 1
echo Containers encerrados. Dados preservados.
