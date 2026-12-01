@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - install web parts
where npm >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] npm not found. Please install Node.js LTS first. See docs\03 guide.
  echo.
  pause
  exit /b 1
)
echo.
echo   Installing Next.js / React / TypeScript into web\node_modules (first time: a few minutes)
echo.
cd web
call npm install
if errorlevel 1 (
  echo.
  echo   [!!] npm install FAILED. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
echo   [OK] Ready.
echo.
pause
