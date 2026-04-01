-- Align runtime schema with current JPA entities and service write paths.

-- screenshot_asset is mapped by entity fields createdAt/updatedAt (BaseEntity).
ALTER TABLE IF EXISTS screenshot_asset
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMPTZ,
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

UPDATE screenshot_asset
SET created_at = COALESCE(created_at, uploaded_at, NOW()),
    updated_at = COALESCE(updated_at, uploaded_at, NOW())
WHERE created_at IS NULL OR updated_at IS NULL;

ALTER TABLE IF EXISTS screenshot_asset
    ALTER COLUMN created_at SET DEFAULT NOW(),
    ALTER COLUMN updated_at SET DEFAULT NOW(),
    ALTER COLUMN created_at SET NOT NULL,
    ALTER COLUMN updated_at SET NOT NULL;

-- user_action_log and team_recommendation_result also extend BaseEntity.
ALTER TABLE IF EXISTS user_action_log
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

UPDATE user_action_log
SET updated_at = COALESCE(updated_at, created_at, NOW())
WHERE updated_at IS NULL;

ALTER TABLE IF EXISTS user_action_log
    ALTER COLUMN updated_at SET DEFAULT NOW(),
    ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE IF EXISTS team_recommendation_result
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

UPDATE team_recommendation_result
SET updated_at = COALESCE(updated_at, created_at, NOW())
WHERE updated_at IS NULL;

ALTER TABLE IF EXISTS team_recommendation_result
    ALTER COLUMN updated_at SET DEFAULT NOW(),
    ALTER COLUMN updated_at SET NOT NULL;

-- recommendation create path does not persist request_payload yet; keep DB writable.
ALTER TABLE IF EXISTS team_recommendation
    ALTER COLUMN request_payload SET DEFAULT '{}'::jsonb;

-- Service currently stores JSON as plain string in lineup_payload.
ALTER TABLE IF EXISTS team_recommendation_result
    ALTER COLUMN lineup_payload TYPE TEXT USING lineup_payload::TEXT;
