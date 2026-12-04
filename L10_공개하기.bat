@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO - publish to Cloudflare Pages
rem Publish: DB -> web\data -> build -> Cloudflare Pages (see docs\05 "before the mini PC")
rem Reads from .env: PYXISUMO_DOMAIN, PYXISUMO_CONTACT, PYXISUMO_ADS, PYXISUMO_ADSENSE_PUB,
rem   PYXISUMO_ADSENSE_SLOT_TOP, PYXISUMO_ADSENSE_SLOT_BOTTOM, PYXISUMO_ANALYTICS, CF_PAGES_PROJECT,
rem   PYXISUMO_NAVER_VERIFY, PYXISUMO_DAUM_ROBOTS (search-engine ownership checks)
where npm >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] npm not found. Please install Node.js first. See docs\01 guide.
  echo.
  pause
  exit /b 1
)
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
if not exist "web\node_modules" (
  echo.
  echo   [!!] web\node_modules not found. Please run L4_ first.
  echo.
  pause
  exit /b 1
)

set "PYXISUMO_DOMAIN=pyxisumo.win"
set "PYXISUMO_CONTACT="
set "PYXISUMO_ADS="
set "PYXISUMO_ADSENSE_PUB="
set "PYXISUMO_ADSENSE_SLOT_TOP="
set "PYXISUMO_ADSENSE_SLOT_BOTTOM="
set "PYXISUMO_ANALYTICS="
set "CF_PAGES_PROJECT=pyxisumo"
set "PYXISUMO_NAVER_VERIFY="
set "PYXISUMO_DAUM_ROBOTS="
if exist ".env" (
  for /f "usebackq eol=# tokens=1,* delims==" %%a in (".env") do (
    if /i "%%a"=="PYXISUMO_DOMAIN" set "PYXISUMO_DOMAIN=%%b"
    if /i "%%a"=="PYXISUMO_CONTACT" set "PYXISUMO_CONTACT=%%b"
    if /i "%%a"=="PYXISUMO_ADS" set "PYXISUMO_ADS=%%b"
    if /i "%%a"=="PYXISUMO_ADSENSE_PUB" set "PYXISUMO_ADSENSE_PUB=%%b"
    if /i "%%a"=="PYXISUMO_ADSENSE_SLOT_TOP" set "PYXISUMO_ADSENSE_SLOT_TOP=%%b"
    if /i "%%a"=="PYXISUMO_ADSENSE_SLOT_BOTTOM" set "PYXISUMO_ADSENSE_SLOT_BOTTOM=%%b"
    if /i "%%a"=="PYXISUMO_ANALYTICS" set "PYXISUMO_ANALYTICS=%%b"
    if /i "%%a"=="CF_PAGES_PROJECT" set "CF_PAGES_PROJECT=%%b"
    if /i "%%a"=="PYXISUMO_NAVER_VERIFY" set "PYXISUMO_NAVER_VERIFY=%%b"
    if /i "%%a"=="PYXISUMO_DAUM_ROBOTS" set "PYXISUMO_DAUM_ROBOTS=%%b"
  )
)

echo.
echo   PUBLISH THE SITE (Cloudflare Pages project: %CF_PAGES_PROJECT%, domain: %PYXISUMO_DOMAIN%)
echo     1. DB -^> web\data        (the DB must be running: L1_)
echo     2. build web\out          (ads: "%PYXISUMO_ADS%", AdSense ID: "%PYXISUMO_ADSENSE_PUB%", analytics: "%PYXISUMO_ANALYTICS%")
echo     3. upload to Cloudflare   (first time only: a browser opens to log in to Cloudflare)
echo.
echo   Tip: run L2_ first if you want the newest data from the Python version (Supabase).
echo.
set /p OK="  Continue? (y/N) : "
if /i not "%OK%"=="y" exit /b 0

echo.
echo   [1/3] site data
java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -jar app\build\libs\pyxisumo.jar export-site --out web\data
if errorlevel 1 goto fail

echo.
echo   [2/3] build
cd web
call npm run build
if errorlevel 1 goto fail

echo.
echo   [3/3] upload
call npx --yes wrangler@4 whoami | findstr /i /c:"You are logged in" >nul
if errorlevel 1 (
  echo   Logging in to Cloudflare - please allow access in the browser window.
  call npx --yes wrangler@4 login
  if errorlevel 1 goto fail
)
rem Create the project if missing (an "already exists" error is fine)
call npx --yes wrangler@4 pages project create %CF_PAGES_PROJECT% --production-branch main >nul 2>nul
call npx --yes wrangler@4 pages deploy out --project-name %CF_PAGES_PROJECT% --branch main --commit-dirty=true
if errorlevel 1 goto fail
cd ..
echo.
echo   [OK] Published. Check https://%PYXISUMO_DOMAIN%/ko/ (and https://%CF_PAGES_PROJECT%.pages.dev/ko/)
echo.
pause
exit /b 0

:fail
echo.
echo   [!!] Failed. Please send the last lines above to Claude.
echo.
pause
exit /b 1
