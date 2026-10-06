CREATE TABLE IF NOT EXISTS status_categories (
    id BIGINT AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255),
    PRIMARY KEY (id)
);
