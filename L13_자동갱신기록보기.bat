@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO - auto update status and log
echo.
powershell -NoProfile -ExecutionPolicy Bypass -File "server\windows\install-tasks.ps1" status
echo.
echo   Opening the status and today's log in Notepad ...
if exist "build\auto\status.txt" start "" notepad "build\auto\status.txt"
for /f "delims=" %%f in ('dir /b /o-d "build\auto\log\*.log" 2^>nul') do (
  start "" notepad "build\auto\log\%%f"
  goto opened
)
echo   (no log yet)
:opened
echo.
pause
