@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO Java - SERVER MODE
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
echo   SERVER MODE (for the mini PC): keeps running and ingests on schedule.
echo   Status:  http://localhost:8080/api/status
echo   Stop:    close this window or press Ctrl+C
echo.
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar --spring.profiles.active=server
pause
