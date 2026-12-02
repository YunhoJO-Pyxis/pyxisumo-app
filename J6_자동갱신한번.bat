@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO Java - auto update once
where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] java not found. Please install JDK 21 first. See docs\01 guide.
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
echo.
echo   WRITES TO THE DB: one round of the automatic update (what the mini PC runs every 10 minutes).
echo   It decides by today's date: banzuke release watch / live basho / 3 days after the basho / nothing.
echo.
set /p OK="  Continue? (y/N) : "
if /i not "%OK%"=="y" exit /b 0
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar ingest-auto
echo.
pause
