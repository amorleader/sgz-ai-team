-- V8: 创建武将基础库和战法基础库

CREATE TABLE IF NOT EXISTS hero_base (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(64)  NOT NULL UNIQUE,
    camp        VARCHAR(16)  NOT NULL,
    star        SMALLINT     NOT NULL DEFAULT 5,
    arms_type   VARCHAR(128),                         -- 可带兵种，逗号分隔：骑兵,盾兵
    arms_adapt  JSONB,                                -- 兵种适应性：{"骑兵":"S","弓兵":"A"}
    unique_tactic      VARCHAR(64),                   -- 自带战法名称
    unique_tactic_type VARCHAR(16),                   -- 主动/指挥/被动/兵种/阵法
    unique_tactic_desc TEXT,                          -- 自带战法描述
    fate_group   VARCHAR(128),                        -- 缘分/羁绊名称
    fate_members TEXT,                                -- 缘分所需武将，逗号分隔
    fate_bonus   TEXT,                                -- 缘分加成描述
    position     VARCHAR(64),                         -- 定位：输出/控制/辅助/肉盾
    base_attr    JSONB,                               -- 基础属性：{"武力":97,"智力":94,"统率":100,...}
    remark       VARCHAR(255),                        -- 备注：SP、限定等
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_hero_base_camp ON hero_base(camp);
CREATE INDEX IF NOT EXISTS idx_hero_base_name ON hero_base(name);

CREATE TABLE IF NOT EXISTS tactic_base (
    id          BIGSERIAL PRIMARY KEY,
    tactic_name VARCHAR(64)  NOT NULL UNIQUE,
    tactic_type VARCHAR(16)  NOT NULL,               -- 主动/指挥/被动/兵种/阵法/突击
    effect_type VARCHAR(64),                          -- 伤害/治疗/控制/减伤/增伤/辅助
    description TEXT,
    arms_limit  VARCHAR(64),                          -- 兵种限制（兵种战法专属）
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_tactic_base_name ON tactic_base(tactic_name);
CREATE INDEX IF NOT EXISTS idx_tactic_base_type ON tactic_base(tactic_type);
