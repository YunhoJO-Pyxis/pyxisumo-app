-- 파이썬판 db/006_kimarite_rest.sql 와 같은 내용 (Flyway 가 트랜잭션을 맡으므로 BEGIN/COMMIT 줄만 뺐다)
-- Python 版 db/006_kimarite_rest.sql と同じ内容（Flyway がトランザクションを管理するので BEGIN/COMMIT の行だけ除いた）
-- =====================================================================
--  결정수 표기 — 빠진 것 채우기
--
--  005 를 만들 때는 '자주 나오는 것' 만 넣었다. 그런데 공개된 사이트에
--  'kirikaeshi' 처럼 로마자가 그대로 찍혔다. 실제로 쓰이는 코드 목록을
--  Sumo-API 의 /api/kimarite 에서 받아 맞춰 보니 22개가 빠져 있었다.
--
--  이제는 **API 가 실제로 쓰는 90개를 전부** 덮는다. 추측이 아니라 목록을
--  받아서 맞춘 것이다 (2026년 9월 확인).
--
--  005 를 고치지 않고 새 파일로 나눈 이유 — 이미 적용된 마이그레이션을
--  수정하면 체크섬이 어긋나 "적용 후 파일이 변경됨" 경고가 뜬다.
--
--  이미 값이 있으면 덮어쓰지 않는다 (005 와 같은 원칙).
-- =====================================================================
INSERT INTO kimarite (code, name_ja, name_ko) VALUES
  ('kirikaeshi',       '切り返し',       '키리카에시'),
  ('kainahineri',      '腕捻り',         '카이나히네리'),
  ('kotehineri',       '小手捻り',       '코테히네리'),
  ('gasshohineri',     '合掌捻り',       '갓쇼히네리'),
  ('tokkurinage',      '徳利投げ',       '톳쿠리나게'),
  ('koshinage',        '腰投げ',         '코시나게'),
  ('dashinage',        '出し投げ',       '다시나게'),
  ('komatasukui',      '小股掬い',       '코마타스쿠이'),
  ('sotokomata',       '外小股',         '소토코마타'),
  ('omata',            '大股',           '오마타'),
  ('tsumatori',        '褄取り',         '츠마토리'),
  ('kozumatori',       '小褄取り',       '코즈마토리'),
  ('okurigake',        '送り掛け',       '오쿠리가케'),
  ('okuritsuridashi',  '送り吊り出し',   '오쿠리츠리다시'),
  ('okuritsuriotoshi', '送り吊り落とし', '오쿠리츠리오토시'),
  ('tsutaezori',       '伝え反り',       '츠타에조리'),
  ('osakate',          '大逆手',         '오사카테'),
  ('yobimodoshi',      '呼び戻し',       '요비모도시'),
  ('yobikaeshi',       '呼び返し',       '요비카에시'),
  -- 기술이 아닌 결정 (勝負結果)
  ('fusen',            '不戦',           '부전'),
  ('hikiwake',         '引き分け',       '무승부'),
  ('itamiwake',        '痛み分け',       '부상 무승부')
ON CONFLICT (code) DO UPDATE SET
  name_ja = COALESCE(NULLIF(kimarite.name_ja, ''), EXCLUDED.name_ja),
  name_ko = COALESCE(NULLIF(kimarite.name_ko, ''), EXCLUDED.name_ko);
