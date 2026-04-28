DROP TABLE IF EXISTS policy_applied_fee;
DROP TABLE IF EXISTS policy_applied_risk;

CREATE TABLE policy_applied_adjustment (
        policy_id BIGINT PRIMARY KEY,
        adjustments_json TEXT NOT NULL,
        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

        CONSTRAINT fk_policy_applied_adjustment_policy FOREIGN KEY (policy_id) REFERENCES policy(id) ON DELETE CASCADE
);
