CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT AUTO_INCREMENT,
    session_id BIGINT,
    sender VARCHAR(255),
    message TEXT,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_session_id FOREIGN KEY (session_id) REFERENCES chat_sessions(id) ON DELETE RESTRICT
);
