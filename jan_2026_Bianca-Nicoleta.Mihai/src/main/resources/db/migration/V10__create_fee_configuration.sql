CREATE TABLE IF NOT EXISTS fee_configuration (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,                      -- BROKER_COMMISSION / RISK_ADJUSTMENT / ADMIN_FEE
    percentage NUMERIC(8,4) NOT NULL,               -- ex: 2.5000 => 2.5%
    effective_from DATE NOT NULL,
    effective_to DATE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_fee_effective CHECK (effective_to IS NULL OR effective_to >= effective_from)
);
