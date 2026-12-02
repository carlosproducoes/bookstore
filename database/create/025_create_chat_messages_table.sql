CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT,
    session_id BIGINT,
    sender VARCHAR(255),
    message TEXT,
    recommended_book_ids VARCHAR(255) DEFAULT NULL,
    ai_engine VARCHAR(100) DEFAULT NULL,
    feedback VARCHAR(20) DEFAULT NULL,
    feedback_at TIMESTAMP DEFAULT NULL,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_session_id FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE RESTRICT
);
