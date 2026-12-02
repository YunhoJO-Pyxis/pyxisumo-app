@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO Java - prediction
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
echo   WRITES TO THE DB: predicted banzuke (next basho) from the results of a finished basho.
echo   Example: source 202611 = predict the 202701 banzuke from the 202611 results.
echo.
set /p SRC="  Source basho (YYYYMM, e.g. 202611) : "
if "%SRC%"=="" exit /b 0
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar predict --source %SRC%
echo.
echo   To score a prediction after the real banzuke is out:
echo     java -jar app\build\libs\pyxisumo.jar evaluate --target YYYYMM
echo.
pause
