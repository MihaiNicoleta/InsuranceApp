CREATE TABLE IF NOT EXISTS currency (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(3) NOT NULL UNIQUE,                -- RON, EUR
    name VARCHAR(64) NOT NULL,
    exchange_rate_to_base NUMERIC(18,6) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
    );

INSERT INTO currency(code, name, exchange_rate_to_base, is_active)
VALUES
    ('RON','Romanian Leu',1.000000,TRUE),
    ('EUR','Euro',4.950000,TRUE),
    ('USD','US Dollar',4.550000,TRUE)
    ON CONFLICT (code) DO NOTHING;
