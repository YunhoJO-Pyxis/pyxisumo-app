@echo off
chcp 65001 >nul 2>nul
cd /d "%~dp0"
title PyxiSUMO local - DB tables (psql)
docker info >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] Docker Desktop is not running. Start Docker Desktop, then run L1 first.
  echo.
  pause
  exit /b 1
)
docker exec pyxisumo-db pg_isready -U pyxisumo >nul 2>nul
if errorlevel 1 (
  echo.
  echo   [!!] The local DB is not running. Run L1_DB*.bat first.
  echo.
  pause
  exit /b 1
)
echo.
echo   ===== Tables in the LOCAL DB (localhost:5433 / pyxisumo) =====
docker exec pyxisumo-db psql -U pyxisumo -d pyxisumo -P pager=off -c "\dt+ public.*"
echo.
echo   Useful commands (type and press Enter):
echo     \dt                 list tables
echo     \d banzuke_entry    columns of one table
echo     \dv                 list views (v_banzuke ...)
echo     SELECT * FROM basho ORDER BY id DESC LIMIT 5;
echo     \q                  quit
echo.
echo   This is the LOCAL copy. Changing it does not touch Supabase or the GitHub site.
echo.
docker exec -it pyxisumo-db psql -U pyxisumo -d pyxisumo
