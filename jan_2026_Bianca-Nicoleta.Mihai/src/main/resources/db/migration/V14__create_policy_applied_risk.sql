CREATE TABLE IF NOT EXISTS policy_applied_risk (
    id BIGSERIAL PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    risk_factor_configuration_id BIGINT NOT NULL,

    applied_level VARCHAR(32) NOT NULL,
    applied_reference_id BIGINT,
    applied_reference_code VARCHAR(64),
    applied_adjustment_percentage NUMERIC(8,4) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_par_policy FOREIGN KEY (policy_id) REFERENCES policy(id) ON DELETE CASCADE,
    CONSTRAINT fk_par_risk FOREIGN KEY (risk_factor_configuration_id) REFERENCES risk_factor_configuration(id)
);