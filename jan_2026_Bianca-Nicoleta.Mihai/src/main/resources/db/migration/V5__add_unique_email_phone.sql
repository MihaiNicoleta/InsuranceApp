ALTER TABLE client
    ALTER COLUMN email SET NOT NULL;

ALTER TABLE client
    ALTER COLUMN phone SET NOT NULL;

ALTER TABLE client
    ADD CONSTRAINT uq_client_email UNIQUE (email);

ALTER TABLE client
    ADD CONSTRAINT uq_client_phone UNIQUE (phone);