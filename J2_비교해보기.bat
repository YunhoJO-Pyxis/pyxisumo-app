@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO Java - check (read only)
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
echo   READ ONLY: compares what Java would write with what is in the DB now.
echo   Nothing is written to the DB.
echo.
set "BASHO="
set /p BASHO="  Basho id (e.g. 202611). Empty = current basho : "
set "DAYS="
set /p DAYS="  Days (e.g. 13-14). Empty = today and tomorrow / all : "
set "ARGS=check-live"
if not "%BASHO%"=="" set "ARGS=%ARGS% --basho %BASHO%"
if not "%DAYS%"=="" set "ARGS=%ARGS% --days %DAYS%"
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar %ARGS%
echo.
pause
