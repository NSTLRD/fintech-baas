CREATE SCHEMA IF NOT EXISTS audit_schema;

CREATE TABLE audit_schema.audit_logs (
    id UUID PRIMARY KEY,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(50) NOT NULL,
    user_id VARCHAR(255),
    changes TEXT, -- JSON
    ip_address VARCHAR(45),
    user_agent TEXT,
    correlation_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_entity ON audit_schema.audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_user ON audit_schema.audit_logs(user_id);
CREATE INDEX idx_audit_created ON audit_schema.audit_logs(created_at DESC);