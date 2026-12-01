@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - copy from Supabase
where docker >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] docker not found. Please install Docker Desktop first. See docs\03 guide.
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
  echo   [!!] %SRCENV% not found. It holds the Supabase address of the current GitHub version.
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
echo   This COPIES all data from Supabase into the LOCAL DB on this PC.
echo   - Supabase is only READ. Nothing is changed there. The GitHub site keeps running.
echo   - The LOCAL DB is emptied first and replaced with the copy.
echo.
set "OK="
set /p OK="  Continue? (y/N) : "
if /i not "%OK%"=="y" (
  echo   Cancelled.
  pause
  exit /b 0
)
docker run --rm --env-file "%SRCENV%" --network pyxisumo_default -v "%CD%\docker\scripts:/scripts:ro" postgres:18 bash /scripts/copy-from-supabase.sh
if errorlevel 1 (
  echo.
  echo   [!!] Copy FAILED. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
pause
