CREATE TABLE IF NOT EXISTS screenshot_asset (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    category VARCHAR(16) NOT NULL,
    storage_url VARCHAR(512) NOT NULL,
    checksum_sha256 VARCHAR(64) NOT NULL,
    preprocess_status VARCHAR(32) NOT NULL,
    preprocess_detail JSONB,
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS recognition_task (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    category VARCHAR(16) NOT NULL,
    status VARCHAR(32) NOT NULL,
    ocr_vendor VARCHAR(32) NOT NULL DEFAULT 'BAIDU_OCR',
    total_count INT NOT NULL,
    success_count INT NOT NULL DEFAULT 0,
    failed_count INT NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS recognition_task_item (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES recognition_task(id),
    screenshot_id BIGINT NOT NULL REFERENCES screenshot_asset(id),
    status VARCHAR(32) NOT NULL,
    raw_ocr_payload JSONB,
    normalized_payload JSONB,
    confidence_score NUMERIC(5,4),
    failure_reason VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS hero_record (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    hero_name VARCHAR(64) NOT NULL,
    rarity_level VARCHAR(32),
    red_star_level SMALLINT,
    faction VARCHAR(32),
    source_task_item_id BIGINT REFERENCES recognition_task_item(id),
    confidence_score NUMERIC(5,4),
    is_manually_edited BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, hero_name)
);

CREATE TABLE IF NOT EXISTS tactic_record (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    tactic_name VARCHAR(128) NOT NULL,
    tactic_type VARCHAR(32),
    source_task_item_id BIGINT REFERENCES recognition_task_item(id),
    confidence_score NUMERIC(5,4),
    is_manually_edited BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, tactic_name)
);

CREATE TABLE IF NOT EXISTS team_recommendation (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES user_account(id),
    script_id BIGINT NOT NULL REFERENCES game_script(id),
    scenario_type VARCHAR(16) NOT NULL,
    request_payload JSONB NOT NULL,
    recommendation_status VARCHAR(32) NOT NULL,
    model_name VARCHAR(64) NOT NULL,
    summary_text TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    completed_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS team_recommendation_result (
    id BIGSERIAL PRIMARY KEY,
    recommendation_id BIGINT NOT NULL REFERENCES team_recommendation(id),
    rank_no INT NOT NULL,
    lineup_payload JSONB NOT NULL,
    power_score NUMERIC(8,2),
    counter_analysis TEXT,
    tactic_explanation TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (recommendation_id, rank_no)
);

INSERT INTO game_script(script_code, script_name, status)
SELECT 'S1', 'S1赛季', 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM game_script WHERE script_code = 'S1');
