CREATE TABLE IF NOT EXISTS risk_factor_configuration (
     id BIGSERIAL PRIMARY KEY,

    level VARCHAR(32) NOT NULL,                     -- COUNTRY / COUNTY / CITY / BUILDING_TYPE

    reference_id BIGINT,                            --  COUNTRY / COUNTY / CITY
    building_type VARCHAR(32),                      --  BUILDING_TYPE (enum value)

    adjustment_percentage NUMERIC(8,4) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_risk_target CHECK (
(level = 'BUILDING_TYPE' AND building_type IS NOT NULL AND reference_id IS NULL)
    OR (level <> 'BUILDING_TYPE' AND reference_id IS NOT NULL AND building_type IS NULL)
    )
    );
