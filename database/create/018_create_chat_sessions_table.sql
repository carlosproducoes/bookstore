CREATE TABLE IF NOT EXISTS chat_sessions (
    id INT AUTO_INCREMENT,
    customer_id INT,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_sessions_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
