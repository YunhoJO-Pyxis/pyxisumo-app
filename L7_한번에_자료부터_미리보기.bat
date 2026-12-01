@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - all in one
rem L3 (Java export) -> L5 (web build) -> L6 (preview)
for %%f in ("%~dp0L3_*.bat") do call "%%~ff" nopause
if errorlevel 1 exit /b 1
for %%f in ("%~dp0L5_*.bat") do call "%%~ff" nopause
if errorlevel 1 exit /b 1
for %%f in ("%~dp0L6_*.bat") do call "%%~ff"
