-- Remaining BaseEntity tables missing updated_at.
ALTER TABLE IF EXISTS recognition_task
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

UPDATE recognition_task
SET updated_at = COALESCE(updated_at, created_at, NOW())
WHERE updated_at IS NULL;

ALTER TABLE IF EXISTS recognition_task
    ALTER COLUMN updated_at SET DEFAULT NOW(),
    ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE IF EXISTS team_recommendation
    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMPTZ;

UPDATE team_recommendation
SET updated_at = COALESCE(updated_at, created_at, NOW())
WHERE updated_at IS NULL;

ALTER TABLE IF EXISTS team_recommendation
    ALTER COLUMN updated_at SET DEFAULT NOW(),
    ALTER COLUMN updated_at SET NOT NULL;
