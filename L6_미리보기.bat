@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - preview
where npm >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] npm not found. Please install Node.js LTS first. See docs\03 guide.
  echo.
  pause
  exit /b 1
)
if not exist "web\out\ko\index.html" (
  echo.
  echo   [!!] Nothing built yet. Run L5_ first.
  echo.
  pause
  exit /b 1
)
echo.
echo   Preview: http://localhost:3000/ko/   (only on this PC)
echo   To stop: close this window or press Ctrl+C
echo.
start "" "http://localhost:3000/ko/"
cd web
call npm run preview
