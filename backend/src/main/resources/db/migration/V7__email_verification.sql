CREATE TYPE ProviderType AS ENUM ('GOOGLE');

ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN provider ProviderType,
    ALTER COLUMN password DROP NOT NULL,
    ALTER COLUMN avatar DROP NOT NULL;
    

CREATE TABLE users_verification (
    id         BIGSERIAL PRIMARY KEY,
    user_id    BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    hash_code  VARCHAR(60) NOT NULL,
    attempts   INT NOT NULL DEFAULT 3,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    code_generations INT NOT NULL DEFAULT 0
);