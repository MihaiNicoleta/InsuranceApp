CREATE TABLE IF NOT EXISTS policy_applied_fee (
    id BIGSERIAL PRIMARY KEY,
    policy_id BIGINT NOT NULL,
    fee_configuration_id BIGINT,

    applied_name VARCHAR(128) NOT NULL,
    applied_type VARCHAR(32) NOT NULL,
    applied_percentage NUMERIC(8,4) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_paf_policy FOREIGN KEY (policy_id) REFERENCES policy(id) ON DELETE CASCADE,
    CONSTRAINT fk_paf_fee FOREIGN KEY (fee_configuration_id) REFERENCES fee_configuration(id)
);
