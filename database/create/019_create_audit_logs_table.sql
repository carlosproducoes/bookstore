CREATE TABLE IF NOT EXISTS audit_logs (
    id INT AUTO_INCREMENT,
    table_name VARCHAR(255) NOT NULL,
    record_id INT NOT NULL,
    operation VARCHAR(255) NOT NULL,
    user_id INT,
    old_data TEXT,
    new_data TEXT,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_logs_user_id FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
);
