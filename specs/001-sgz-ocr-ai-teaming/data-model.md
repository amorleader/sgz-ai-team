# Data Model: 三国志战略版截图识别与AI配队Web系统

## 1. user_account
- Purpose: 用户账号与身份状态。
- Fields:
  - id (bigserial, PK)
  - username (varchar(64), unique, not null)
  - email (varchar(128), unique, nullable)
  - password_hash (varchar(255), not null)
  - role (varchar(32), not null, default `USER`) # USER/ADMIN
  - status (varchar(32), not null, default `ACTIVE`) # ACTIVE/LOCKED
  - last_login_at (timestamptz, nullable)
  - created_at (timestamptz, not null)
  - updated_at (timestamptz, not null)
- Validation:
  - username length 3-64, normalized lowercase for uniqueness check.
  - password policy enforced at API layer.
- Relationships:
  - 1:N to screenshot_asset, hero_record, tactic_record, team_recommendation, user_action_log.

## 2. game_script
- Purpose: 官方赛季剧本字典，支持用户选择和管理员维护。
- Fields:
  - id (bigserial, PK)
  - script_code (varchar(64), unique, not null)
  - script_name (varchar(128), not null)
  - official_release_date (date, nullable)
  - status (varchar(32), not null, default `ACTIVE`) # ACTIVE/INACTIVE
  - strength_notes (text, nullable)
  - created_by (bigint, FK -> user_account.id)
  - created_at (timestamptz, not null)
  - updated_at (timestamptz, not null)
- Validation:
  - script_code immutable once published.
- Relationships:
  - 1:N to team_recommendation.

## 3. screenshot_asset
- Purpose: 用户上传截图及预处理状态。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, not null)
  - category (varchar(16), not null) # HERO/TACTIC
  - storage_url (varchar(512), not null)
  - checksum_sha256 (varchar(64), not null)
  - preprocess_status (varchar(32), not null) # PENDING/SUCCESS/FAILED
  - preprocess_detail (jsonb, nullable)
  - uploaded_at (timestamptz, not null)
- Validation:
  - Allowed mime types jpg/jpeg/png/webp.
  - Max image size configurable.
- Relationships:
  - 1:N to recognition_task_item.

## 4. recognition_task
- Purpose: 批量识别任务主记录。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, not null)
  - category (varchar(16), not null) # HERO/TACTIC
  - status (varchar(32), not null) # CREATED/RUNNING/PARTIAL_SUCCESS/SUCCESS/FAILED
  - ocr_vendor (varchar(32), not null, default `BAIDU_OCR`)
  - total_count (int, not null)
  - success_count (int, not null, default 0)
  - failed_count (int, not null, default 0)
  - error_message (text, nullable)
  - created_at (timestamptz, not null)
  - completed_at (timestamptz, nullable)
- Relationships:
  - 1:N to recognition_task_item.

## 5. recognition_task_item
- Purpose: 单张图片识别明细。
- Fields:
  - id (bigserial, PK)
  - task_id (bigint, FK -> recognition_task.id, not null)
  - screenshot_id (bigint, FK -> screenshot_asset.id, not null)
  - status (varchar(32), not null) # SUCCESS/FAILED/NEEDS_REVIEW
  - raw_ocr_payload (jsonb, nullable)
  - normalized_payload (jsonb, nullable)
  - confidence_score (numeric(5,4), nullable)
  - failure_reason (varchar(255), nullable)
  - created_at (timestamptz, not null)

## 6. hero_record
- Purpose: 用户武将库。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, not null)
  - hero_name (varchar(64), not null)
  - rarity_level (varchar(32), nullable)
  - red_star_level (smallint, nullable) # 红度
  - faction (varchar(32), nullable)
  - source_task_item_id (bigint, FK -> recognition_task_item.id, nullable)
  - confidence_score (numeric(5,4), nullable)
  - is_manually_edited (boolean, not null, default false)
  - created_at (timestamptz, not null)
  - updated_at (timestamptz, not null)
- Validation:
  - red_star_level between 0 and 5.
- Unique suggestion:
  - unique(user_id, hero_name) with merge strategy.

## 7. tactic_record
- Purpose: 用户战法库。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, not null)
  - tactic_name (varchar(128), not null)
  - tactic_type (varchar(32), nullable)
  - source_task_item_id (bigint, FK -> recognition_task_item.id, nullable)
  - confidence_score (numeric(5,4), nullable)
  - is_manually_edited (boolean, not null, default false)
  - created_at (timestamptz, not null)
  - updated_at (timestamptz, not null)
- Unique suggestion:
  - unique(user_id, tactic_name).

## 8. team_recommendation
- Purpose: 一次配队请求与总体输出。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, not null)
  - script_id (bigint, FK -> game_script.id, not null)
  - scenario_type (varchar(16), not null) # OPENING/PVP
  - request_payload (jsonb, not null)
  - recommendation_status (varchar(32), not null) # CREATED/STREAMING/SUCCESS/FAILED
  - model_name (varchar(64), not null, default `gpt-4o-mini`)
  - summary_text (text, nullable)
  - created_at (timestamptz, not null)
  - completed_at (timestamptz, nullable)

## 9. team_recommendation_result
- Purpose: 配队结构化结果，多方案存储。
- Fields:
  - id (bigserial, PK)
  - recommendation_id (bigint, FK -> team_recommendation.id, not null)
  - rank_no (int, not null)
  - lineup_payload (jsonb, not null) # 武将、战法、替代位
  - power_score (numeric(8,2), nullable)
  - counter_analysis (text, nullable)
  - tactic_explanation (text, nullable)
  - created_at (timestamptz, not null)
- Unique:
  - unique(recommendation_id, rank_no)

## 10. user_action_log
- Purpose: 用户操作与审计日志。
- Fields:
  - id (bigserial, PK)
  - user_id (bigint, FK -> user_account.id, nullable)
  - action_type (varchar(64), not null)
  - resource_type (varchar(64), nullable)
  - resource_id (varchar(64), nullable)
  - request_id (varchar(64), nullable)
  - ip_address (varchar(64), nullable)
  - user_agent (varchar(255), nullable)
  - extra (jsonb, nullable)
  - created_at (timestamptz, not null)

## State Transitions
- recognition_task.status:
  - CREATED -> RUNNING -> SUCCESS
  - CREATED -> RUNNING -> PARTIAL_SUCCESS
  - CREATED -> RUNNING -> FAILED
- team_recommendation.recommendation_status:
  - CREATED -> STREAMING -> SUCCESS
  - CREATED -> STREAMING -> FAILED

## Indexing Guidelines
- user scoped query indexes:
  - hero_record(user_id, updated_at desc)
  - tactic_record(user_id, updated_at desc)
  - team_recommendation(user_id, created_at desc)
- search/filter indexes:
  - team_recommendation(script_id, scenario_type)
  - user_action_log(user_id, action_type, created_at desc)
