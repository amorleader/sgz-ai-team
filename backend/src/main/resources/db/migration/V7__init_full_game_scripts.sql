INSERT INTO game_script(script_code, script_name, status)
VALUES
  ('S1', '群雄割据', 'ACTIVE'),
  ('S2', '天下争锋', 'ACTIVE'),
  ('S3', '英雄露颖', 'ACTIVE'),
  ('S4', '赤壁之战', 'ACTIVE'),
  ('S5', '军争地利', 'ACTIVE'),
  ('S6', '兴师伐乱', 'ACTIVE'),
  ('S7', '北定中原', 'ACTIVE'),
  ('S8', '官渡之战', 'ACTIVE'),
  ('S9', '兵战四时', 'ACTIVE'),
  ('S10', '襄樊之战', 'ACTIVE'),
  ('S11', '云起龙襄', 'ACTIVE'),
  ('S12', '天师举义', 'ACTIVE'),
  ('S13', '汉焰长明', 'ACTIVE'),
  ('S14', '九州兵兴', 'ACTIVE')
ON CONFLICT (script_code)
DO UPDATE SET
  script_name = EXCLUDED.script_name,
  status = EXCLUDED.status,
  updated_at = NOW();
