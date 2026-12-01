@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - start DB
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
echo.
echo   Starting the local PostgreSQL (Docker). First time downloads the image (a few minutes).
echo.
docker compose -f docker\compose.yml up -d --wait
if errorlevel 1 (
  echo.
  echo   [!!] Could not start the DB. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
if not exist ".env" (
  > ".env" echo # PyxiSUMO Java+TS local settings. This DB is only on this PC.
  >> ".env" echo DATABASE_URL=postgresql://pyxisumo:pyxisumo-local@localhost:5433/pyxisumo
  echo   Created .env  ^(Java now uses the LOCAL DB, not Supabase^)
)
echo.
echo   [OK] Local DB is running:  localhost:5433  db=pyxisumo  user=pyxisumo
echo.
pause
