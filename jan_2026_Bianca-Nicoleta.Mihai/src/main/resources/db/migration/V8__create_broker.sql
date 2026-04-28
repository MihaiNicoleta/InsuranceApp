CREATE TABLE IF NOT EXISTS broker (
    id BIGSERIAL PRIMARY KEY,
    broker_code VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    email VARCHAR(128),
    phone VARCHAR(32),
    status VARCHAR(16) NOT NULL,                    -- ACTIVE / INACTIVE
    commission_percentage NUMERIC(5,2),              -- ex: 12.50 (optional)
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);