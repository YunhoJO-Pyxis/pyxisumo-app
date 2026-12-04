@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO - move the DB to Supabase (for GitHub auto update)
where docker >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] docker not found. Please install Docker Desktop first.
  echo.
  pause
  exit /b 1
)
docker info >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] Docker Desktop is not running. Start Docker Desktop, wait until it says "running", then try again.
  echo.
  pause
  exit /b 1
)
set "SRCENV=C:\pyxisumo\.env"
if not "%PYXISUMO_SUPABASE_ENV%"=="" set "SRCENV=%PYXISUMO_SUPABASE_ENV%"
if not exist "%SRCENV%" (
  echo.
  echo   [!!] %SRCENV% not found. It holds the Supabase address ^(DATABASE_URL^).
  echo.
  pause
  exit /b 1
)
docker inspect pyxisumo-db >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] Local DB is not created yet. Run L1_ first.
  echo.
  pause
  exit /b 1
)
echo.
echo   MOVE THE DB TO SUPABASE - so GitHub can update the site without this PC.
echo     1. Turns OFF the auto update of this PC ^(same as L12_^) and stops a running update.
echo     2. Saves a BACKUP of the current Supabase data into build\supabase-before-....dump
echo     3. REPLACES the Supabase data with the data of this PC.
echo   If step 3 fails, Supabase is not changed at all.
echo.
set "OK="
set /p OK="  Type UPLOAD to continue : "
if not "%OK%"=="UPLOAD" (
  echo   Cancelled.
  pause
  exit /b 0
)
echo.
echo   [0] This PC: auto update OFF
powershell -NoProfile -ExecutionPolicy Bypass -File "server\windows\install-tasks.ps1" off
powershell -NoProfile -Command "Get-CimInstance Win32_Process -Filter \"Name='java.exe'\" | Where-Object { $_.CommandLine -like '*pyxisumo.jar*' } | ForEach-Object { Write-Host ('      stop java ' + $_.ProcessId); Stop-Process -Id $_.ProcessId -Force }"
echo.
docker run --rm --env-file "%SRCENV%" --network pyxisumo_default -v "%CD%\docker\scripts:/scripts:ro" -v "%CD%\build:/backup" postgres:18 bash /scripts/copy-to-supabase.sh
if errorlevel 1 (
  echo.
  echo   [!!] FAILED. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
pause
