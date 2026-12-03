@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO - auto update ON (Windows Task Scheduler)
rem Registers 2 tasks for this user: "PyxiSUMO auto" (every 10 min) and "PyxiSUMO daily" (05:40).
rem They run server\windows\cycle.ps1 without a window while you are logged in. See docs\05.
where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] java not found. Please install JDK 21 first. See docs\01 guide.
  echo.
  pause
  exit /b 1
)
where npm >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] npm not found. Please install Node.js first. See docs\01 guide.
  echo.
  pause
  exit /b 1
)
if not exist "app\build\libs\pyxisumo.jar" (
  echo.
  echo   [!!] pyxisumo.jar not found. Please run the build file first ^(J1_^).
  echo.
  pause
  exit /b 1
)
if not exist "web\node_modules" (
  echo.
  echo   [!!] web\node_modules not found. Please run L4_ first.
  echo.
  pause
  exit /b 1
)
echo.
echo   AUTO UPDATE ON
echo     - every 10 minutes : banzuke release watch / live basho / 3 days after the basho
echo     - every day 05:40  : kimarite, rikishi, Korean names (sheet), latest banzuke
echo     - when the data changed : build and upload to Cloudflare Pages automatically
echo   Runs only while this PC is on and you are logged in. Logs: build\auto\log  (L13_)
echo   Before this, run L10_ once by hand so that Cloudflare login is saved.
echo.
set "OK="
set /p OK="  Continue? (y/N) : "
if /i not "%OK%"=="y" exit /b 0
powershell -NoProfile -ExecutionPolicy Bypass -File "server\windows\install-tasks.ps1" on
if errorlevel 1 (
  echo.
  echo   [!!] Failed. Please send the lines above to Claude.
)
echo.
pause
