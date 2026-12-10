-- Drop in reverse dependency order to avoid foreign key errors
-- DROP TABLE IF EXISTS votes;
-- DROP TABLE IF EXISTS options;
-- DROP TABLE IF EXISTS questions;
-- DROP TABLE IF EXISTS surveys;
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
    id                    UUID         NOT NULL,
    username              VARCHAR(255) NOT NULL,
    password              VARCHAR(255) NOT NULL,
    email                 VARCHAR(255) NOT NULL,
    enabled               BOOLEAN      NOT NULL DEFAULT TRUE,
    role_id               INT          NOT NULL,
    failed_login_attempts INT          NOT NULL DEFAULT 0,
    lock_time             TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email    UNIQUE (email),
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- 3. Create Surveys table with Foreign Key to Users
CREATE TABLE IF NOT EXISTS surveys (
    id           UUID         NOT NULL,
    title        VARCHAR(255) NOT NULL,
    description  TEXT,
    status       VARCHAR(50)  NOT NULL DEFAULT 'DRAFT',
    owner_id     UUID         NOT NULL,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP,
    deleted_at   TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_surveys_owner FOREIGN KEY (owner_id) REFERENCES users(id)
);

-- 4. Create Questions table with Foreign Key to Surveys
CREATE TABLE IF NOT EXISTS questions (
    id          UUID         NOT NULL,
    survey_id   UUID         NOT NULL,
    text        TEXT         NOT NULL,
    type        VARCHAR(50)  NOT NULL,
    order_index INT          NOT NULL DEFAULT 0,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_questions_survey FOREIGN KEY (survey_id) REFERENCES surveys(id) ON DELETE CASCADE
);

-- 5. Create Options table with Foreign Key to Questions
CREATE TABLE IF NOT EXISTS options (
    id          UUID         NOT NULL,
    question_id UUID         NOT NULL,
    text        TEXT         NOT NULL,
    order_index INT          NOT NULL DEFAULT 0,
    vote_count  INT          NOT NULL DEFAULT 0, 
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE
);

-- 6. Create Vote table (bridge table: voter × question → option)
--    id is BIGSERIAL because votes are high-volume and not client-addressable.
--    Unique constraint: one vote per (voter, question).
CREATE TABLE IF NOT EXISTS votes (
    id          BIGSERIAL    PRIMARY KEY,
    question_id UUID         NOT NULL,
    survey_id   UUID         NOT NULL,
    voter_id    UUID         NOT NULL,
    text_answer VARCHAR(255), 
    rating_value INT,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_vote_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    CONSTRAINT fk_vote_survey   FOREIGN KEY (survey_id)   REFERENCES surveys(id)   ON DELETE CASCADE,
    CONSTRAINT fk_vote_voter    FOREIGN KEY (voter_id)    REFERENCES users(id)     ON DELETE RESTRICT,
    CONSTRAINT uk_vote_voter_question UNIQUE (voter_id, question_id)
);

-- Many-to-Many middle table
CREATE TABLE IF NOT EXISTS vote_options (
    vote_id   BIGINT NOT NULL,
    option_id UUID   NOT NULL,
    PRIMARY KEY (vote_id, option_id),
    CONSTRAINT fk_vote_options_vote FOREIGN KEY (vote_id) REFERENCES votes(id) ON DELETE CASCADE,
    CONSTRAINT fk_vote_options_option FOREIGN KEY (option_id) REFERENCES options(id) ON DELETE CASCADE
);

-- Create indexes
-- Indexes for Vote: FKs + the unique-constraint index + typical query patterns
CREATE INDEX IF NOT EXISTS idx_vote_question_id ON votes(question_id);
CREATE INDEX IF NOT EXISTS idx_vote_survey_id   ON votes(survey_id);
CREATE INDEX IF NOT EXISTS idx_vote_voter_id    ON votes(voter_id);
CREATE INDEX IF NOT EXISTS idx_vote_options_vote_id   ON vote_options(vote_id);
CREATE INDEX IF NOT EXISTS idx_vote_options_option_id ON vote_options(option_id);

-- uk_vote_voter_question already provides (voter_id, question_id) index for the uniqueness check.
-- If you frequently query "votes per option" for a survey, add:
-- CREATE INDEX IF NOT EXISTS idx_vote_survey_option ON votes(survey_id, option_id);

CREATE INDEX IF NOT EXISTS idx_users_email          ON users(email);
CREATE INDEX IF NOT EXISTS idx_users_username       ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_role_id        ON users(role_id);

CREATE INDEX IF NOT EXISTS idx_surveys_owner_id     ON surveys(owner_id);
CREATE INDEX IF NOT EXISTS idx_surveys_status       ON surveys(status);
CREATE INDEX IF NOT EXISTS idx_surveys_deleted_at   ON surveys(deleted_at);

CREATE INDEX IF NOT EXISTS idx_questions_survey_id  ON questions(survey_id);
CREATE INDEX IF NOT EXISTS idx_questions_order      ON questions(survey_id, order_index);

CREATE INDEX IF NOT EXISTS idx_options_question_id  ON options(question_id);
CREATE INDEX IF NOT EXISTS idx_options_order        ON options(question_id, order_index);