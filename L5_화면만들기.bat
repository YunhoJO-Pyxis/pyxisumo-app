@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - build web
where npm >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] npm not found. Please install Node.js LTS first. See docs\03 guide.
  echo.
  pause
  exit /b 1
)
if not exist "web\node_modules" (
  echo.
  echo   [!!] Run L4_ first ^(npm install^).
  echo.
  pause
  exit /b 1
)
if not exist "web\data\manifest.json" (
  echo.
  echo   [!!] No data. Run L3_ first ^(export-site^).
  echo.
  pause
  exit /b 1
)
set "PYXISUMO_ADS="
if "%1"=="nopause" goto build
echo.
set "ADS="
set /p ADS="  Show ad placeholders (dashed boxes)? (y/N) : "
if /i "%ADS%"=="y" set "PYXISUMO_ADS=placeholder"
:build
echo.
echo   Building every page into web\out (a few minutes for thousands of pages)
echo.
cd web
call npm run build
if errorlevel 1 (
  echo.
  echo   [!!] Build FAILED. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
echo   [OK] web\out is ready. Next: L6_ to look at it in the browser.
echo.
if not "%1"=="nopause" pause
