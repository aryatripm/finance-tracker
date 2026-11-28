-- Creates immutable audit logs table
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGSERIAL NOT NULL,
    entity_name VARCHAR(255) NOT NULL,
    entity_id VARCHAR(255),
    action VARCHAR(100) NOT NULL,
    status VARCHAR(100) NOT NULL,
    performed_by VARCHAR(255),
    performed_at TIMESTAMP WITH TIME ZONE DEFAULT now() NOT NULL,
    old_value TEXT,
    new_value TEXT,
    error_message TEXT,
    request_method VARCHAR(20),
    request_path VARCHAR(2048),
    CONSTRAINT audit_logs_pkey PRIMARY KEY (id)
);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity_name ON audit_logs(entity_name);
CREATE INDEX IF NOT EXISTS idx_audit_logs_performed_by ON audit_logs(performed_by);
CREATE INDEX IF NOT EXISTS idx_audit_logs_performed_at ON audit_logs(performed_at);
CREATE INDEX IF NOT EXISTS idx_audit_logs_entity_id ON audit_logs(entity_id);
