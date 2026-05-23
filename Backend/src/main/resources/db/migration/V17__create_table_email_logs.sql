CREATE TABLE email_logs (
                              id UUID PRIMARY KEY,
                              recipient VARCHAR(255) NOT NULL,
                              subject VARCHAR(255) NOT NULL,
                              event_type VARCHAR(50) NOT NULL,
                              template_name VARCHAR(100) NOT NULL,
                              template_variables JSONB,
                              status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
                              attempts INTEGER NOT NULL DEFAULT 0,
                              error_message TEXT,
                              "created_at" TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              "updated_at" TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_email_logs_status ON email_logs(status);