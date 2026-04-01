CREATE TABLE IF NOT EXISTS user_account (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(64) UNIQUE NOT NULL,
    email VARCHAR(128) UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'USER',
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    last_login_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS game_script (
    id BIGSERIAL PRIMARY KEY,
    script_code VARCHAR(64) UNIQUE NOT NULL,
    script_name VARCHAR(128) NOT NULL,
    official_release_date DATE,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    strength_notes TEXT,
    created_by BIGINT REFERENCES user_account(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS user_action_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES user_account(id),
    action_type VARCHAR(64) NOT NULL,
    resource_type VARCHAR(64),
    resource_id VARCHAR(64),
    request_id VARCHAR(64),
    ip_address VARCHAR(64),
    user_agent VARCHAR(255),
    extra JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
