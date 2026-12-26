CREATE TYPE ProviderType AS ENUM ('GOOGLE');

ALTER TABLE users
    ADD COLUMN email_verified BOOLEAN NOT NULL DEFAULT false,
    ADD COLUMN provider ProviderType,
    ALTER COLUMN password DROP NOT NULL,
    ALTER COLUMN avatar DROP NOT NULL;