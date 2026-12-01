@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - export site data
where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] java not found. Please install JDK 21 first. See docs\03 guide.
  echo.
  pause
  exit /b 1
)
if not exist "app\build\libs\pyxisumo.jar" (
  echo.
  echo   [!!] pyxisumo.jar not found. Please run J1_ first.
  echo.
  pause
  exit /b 1
)
echo.
echo   Java reads the DB and writes the data for the screens:  web\data
echo   (Nothing is written to the DB.)
echo.
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar export-site --out web\data
if errorlevel 1 (
  echo.
  echo   [!!] Export FAILED. Copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
echo   [OK] web\data is ready.
echo.
if not "%1"=="nopause" pause
