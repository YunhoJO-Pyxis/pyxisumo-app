@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - stop DB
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
docker compose -f docker\compose.yml down
echo.
echo   [OK] Local DB stopped. The data is kept (L1_ starts it again).
echo.
pause
