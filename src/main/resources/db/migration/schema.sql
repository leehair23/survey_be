-- Drop table if it exists to allow clean re-runs (Optional, remove for production)
DROP TABLE IF EXISTS "Users";

-- Create table if it doesn't exist
CREATE TABLE IF NOT EXISTS users (
    id                    VARCHAR(36)  NOT NULL,
    username              VARCHAR(255) NOT NULL,
    password              VARCHAR(255) NOT NULL,
    email                 VARCHAR(255) NOT NULL,
    enabled               BOOLEAN      NOT NULL DEFAULT TRUE,
    role                  VARCHAR(50)  NOT NULL,
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    lock_time             TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email    UNIQUE (email)
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_users_email    ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);