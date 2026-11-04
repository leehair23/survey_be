-- Drop in reverse dependency order to avoid foreign key errors
-- DROP TABLE IF EXISTS users;
-- DROP TABLE IF EXISTS roles;

-- 1. Create Roles table first (since Users depend on it)
CREATE TABLE IF NOT EXISTS roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description TEXT
);

-- 2. Create Users table with Foreign Key to Roles
CREATE TABLE IF NOT EXISTS users (
    id                    UUID         NOT NULL, -- Changed to UUID to match Spring Boot
    username              VARCHAR(255) NOT NULL,
    password              VARCHAR(255) NOT NULL,
    email                 VARCHAR(255) NOT NULL,
    enabled               BOOLEAN      NOT NULL DEFAULT TRUE,
    role_id               INT          NOT NULL, -- New relationship
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    lock_time             TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email    UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_users_email    ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_role_id  ON users(role_id);