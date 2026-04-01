-- user_action_log.extra is currently written as plain string by service layer.
ALTER TABLE IF EXISTS user_action_log
    ALTER COLUMN extra TYPE TEXT USING extra::TEXT;
