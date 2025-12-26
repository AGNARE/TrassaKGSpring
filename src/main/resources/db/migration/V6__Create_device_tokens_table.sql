-- Create device_tokens table
CREATE SEQUENCE IF NOT EXISTS device_tokens_id_seq;

CREATE TABLE device_tokens (
    id BIGINT PRIMARY KEY DEFAULT nextval('device_tokens_id_seq'),
    user_id BIGINT NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_device_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
