-- Supabase 에 '읽기 전용' 계정을 하나 만든다 — 미니 PC 는 이 계정으로 복사만 한다.
-- Supabase に「読み取り専用」アカウントを一つ作る — ミニ PC はこのアカウントでコピーだけ行う。
--
-- 왜: 미니 PC 에는 Supabase 의 관리자 비밀번호를 두지 않는다. 미니 PC 가 털려도 지금 사이트의 DB 는 고칠 수 없다.
-- なぜ: ミニ PC に Supabase の管理者パスワードを置かない。ミニ PC が侵害されても今のサイトの DB は変更できない。
--
-- 쓰는 법 / 使い方
--   1) Supabase 대시보드 → 프로젝트 → SQL Editor → New query
--   2) 아래 '여기에-긴-무작위-비밀번호' 를 바꾸고(영문·숫자 32자 이상 권장) Run
--   3) 접속 주소: C:\pyxisumo\.env 의 DATABASE_URL 에서 사용자와 비밀번호만 바꾼다
--        postgres.<프로젝트ID>:관리자비번@…  →  pyxisumo_reader.<프로젝트ID>:새비번@…   (pooler 주소일 때)
--        postgres:관리자비번@db.<프로젝트ID>…  →  pyxisumo_reader:새비번@db.<프로젝트ID>…  (직접 접속일 때)
--      이것을 미니 PC 의 /etc/pyxisumo/pyxisumo.env 의 SUPABASE_READONLY_URL 에 넣는다.

CREATE ROLE pyxisumo_reader WITH LOGIN PASSWORD '여기에-긴-무작위-비밀번호'
  NOSUPERUSER NOCREATEDB NOCREATEROLE NOINHERIT;

-- 이 계정의 모든 작업은 읽기 전용 / このアカウントのすべての操作は読み取り専用
ALTER ROLE pyxisumo_reader SET default_transaction_read_only = on;

GRANT CONNECT ON DATABASE postgres TO pyxisumo_reader;
GRANT USAGE ON SCHEMA public TO pyxisumo_reader;
GRANT SELECT ON ALL TABLES IN SCHEMA public TO pyxisumo_reader;
GRANT SELECT ON ALL SEQUENCES IN SCHEMA public TO pyxisumo_reader;
-- 나중에 생기는 표도 읽을 수 있게 / 後からできるテーブルも読めるように
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON TABLES TO pyxisumo_reader;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT ON SEQUENCES TO pyxisumo_reader;

-- 확인: 아래가 false 면 쓰기 권한이 없다는 뜻 / 確認: false なら書き込み権限がない
SELECT has_table_privilege('pyxisumo_reader', 'public.basho', 'INSERT') AS can_insert,
       has_table_privilege('pyxisumo_reader', 'public.basho', 'SELECT') AS can_select;
