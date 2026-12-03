@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO - auto update OFF
echo.
echo   AUTO UPDATE OFF: removes the "PyxiSUMO auto" and "PyxiSUMO daily" tasks.
echo   The DB and the published site stay as they are. Turn it on again with L11_.
echo.
set "OK="
set /p OK="  Continue? (y/N) : "
if /i not "%OK%"=="y" exit /b 0
powershell -NoProfile -ExecutionPolicy Bypass -File "server\windows\install-tasks.ps1" off
echo.
pause
