CREATE TABLE IF NOT EXISTS policy (
    id BIGSERIAL PRIMARY KEY,
    policy_number VARCHAR(64) NOT NULL UNIQUE,

    client_id BIGINT NOT NULL,
    building_id BIGINT NOT NULL,
    broker_id BIGINT NOT NULL,
    currency_id BIGINT NOT NULL,

    status VARCHAR(16) NOT NULL,                    -- DRAFT / ACTIVE / EXPIRED / CANCELLED
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    base_premium NUMERIC(15,2) NOT NULL,
    final_premium NUMERIC(15,2) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_policy_client   FOREIGN KEY (client_id)   REFERENCES client(id),
    CONSTRAINT fk_policy_building FOREIGN KEY (building_id) REFERENCES building(id),
    CONSTRAINT fk_policy_broker   FOREIGN KEY (broker_id)   REFERENCES broker(id),
    CONSTRAINT fk_policy_currency FOREIGN KEY (currency_id) REFERENCES currency(id),

    CONSTRAINT chk_policy_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_policy_premiums CHECK (base_premium >= 0 AND final_premium >= 0)
);
