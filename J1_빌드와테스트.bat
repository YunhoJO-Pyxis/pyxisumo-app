@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO Java - build
where java >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] java not found. Please install JDK 21 first. See docs\01 guide.
  echo.
  pause
  exit /b 1
)
echo.
echo   Building and testing... (first time takes several minutes: downloads libraries)
echo.
call gradlew.bat build
if errorlevel 1 (
  echo.
  echo   [!!] Build or test FAILED. Please copy the messages above and send them.
  echo.
  pause
  exit /b 1
)
echo.
echo   [OK] Build and all tests passed.  app\build\libs\pyxisumo.jar
echo.
pause
