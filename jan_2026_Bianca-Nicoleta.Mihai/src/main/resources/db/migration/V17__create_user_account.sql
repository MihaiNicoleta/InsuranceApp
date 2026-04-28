CREATE TABLE IF NOT EXISTS user_account (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(128) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(16) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    broker_id BIGINT NULL,
    admin_id BIGINT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_user_account_owner
    CHECK (
(broker_id IS NOT NULL AND admin_id IS NULL)
    OR (broker_id IS NULL AND admin_id IS NOT NULL)
    OR (broker_id IS NULL AND admin_id IS NULL)
    ),

    CONSTRAINT chk_user_account_role
    CHECK (role IN ('ADMIN', 'BROKER'))
    );


ALTER TABLE user_account
    ADD CONSTRAINT fk_user_account_broker
        FOREIGN KEY (broker_id) REFERENCES broker(id);

ALTER TABLE user_account
    ADD CONSTRAINT fk_user_account_admin
        FOREIGN KEY (admin_id) REFERENCES administrator(id);