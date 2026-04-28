-- V4__client_change_history.sql

CREATE TABLE client_change_history (
        id BIGSERIAL PRIMARY KEY,

        client_id BIGINT NOT NULL,

        field VARCHAR(40) NOT NULL,
        old_value VARCHAR(255) NOT NULL,
        new_value VARCHAR(255) NOT NULL,

        reason VARCHAR(500) NOT NULL,
        changed_by VARCHAR(255) NOT NULL DEFAULT 'system',
        changed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

        CONSTRAINT fk_client_change_history_client FOREIGN KEY (client_id) REFERENCES client(id) ON DELETE CASCADE
);