@echo off
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\iniciar-devtask.ps1" %*
if errorlevel 1 (
  echo Falha na inicializacao. Confira as mensagens acima.
  pause
  exit /b 1
)
