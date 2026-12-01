-- 파이썬판 db/007_kimarite_trim.sql 와 같은 내용 (Flyway 가 트랜잭션을 맡으므로 BEGIN/COMMIT 줄만 뺐다)
-- Python 版 db/007_kimarite_trim.sql と同じ内容（Flyway がトランザクションを管理するので BEGIN/COMMIT の行だけ除いた）
-- =====================================================================
--  기술이 아닌 결정(非技) 의 이름에서 설명을 뗀다
--
--  005 에서 '츠키테 (손이 먼저 닿음)' 처럼 이름 칸에 설명을 같이 넣었다.
--  그때는 설명할 자리가 없었기 때문인데, 이제 '스모 기초 지식' 에 결정수
--  설명이 생겼으므로 이름은 이름만 남기는 것이 맞다.
--  (대전 줄에 '· 코시쿠다케 (스스로 무너짐)' 이 붙으면 줄이 너무 길다)
--
--  **정확히 그 값일 때만 바꾼다.** 사람이 스프레드시트로 고쳐 둔 표기가
--  있다면 건드리지 않는다 — fill_names 와 같은 원칙이다.
-- =====================================================================
UPDATE kimarite SET name_ko = '이사미아시'
 WHERE code = 'isamiashi'   AND name_ko = '이사미아시 (스스로 나감)';
UPDATE kimarite SET name_ko = '후미다시'
 WHERE code = 'fumidashi'   AND name_ko = '후미다시 (스스로 나감)';
UPDATE kimarite SET name_ko = '츠키테'
 WHERE code = 'tsukite'     AND name_ko = '츠키테 (손이 먼저 닿음)';
UPDATE kimarite SET name_ko = '츠키히자'
 WHERE code = 'tsukihiza'   AND name_ko = '츠키히자 (무릎이 먼저 닿음)';
UPDATE kimarite SET name_ko = '코시쿠다케'
 WHERE code = 'koshikudake' AND name_ko = '코시쿠다케 (스스로 무너짐)';
