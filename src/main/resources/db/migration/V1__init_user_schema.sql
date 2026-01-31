CREATE SCHEMA IF NOT EXISTS user_schema;

CREATE TABLE user_schema.users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    keycloak_id VARCHAR(255) NOT NULL UNIQUE,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    country VARCHAR(2) NOT NULL,
    ssn VARCHAR(255), -- encrypted
    kyc_status VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT true,
    kyc_completed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),
    created_by VARCHAR(255),
    updated_by VARCHAR(255)
);

CREATE INDEX idx_users_email ON user_schema.users(email);
CREATE INDEX idx_users_keycloak_id ON user_schema.users(keycloak_id);
CREATE INDEX idx_users_country ON user_schema.users(country);