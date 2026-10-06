CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT,
    table_name VARCHAR(255) NOT NULL,
    record_id BIGINT NOT NULL,
    operation VARCHAR(255) NOT NULL,
    user_id BIGINT,
    old_data TEXT,
    new_data TEXT,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_logs_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
);
