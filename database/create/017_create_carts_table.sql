CREATE TABLE IF NOT EXISTS carts (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    session_id VARCHAR(255),
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_carts_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
