CREATE TABLE IF NOT EXISTS chat_sessions (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_sessions_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
