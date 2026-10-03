CREATE TABLE IF NOT EXISTS carts (
    id INT AUTO_INCREMENT,
    customer_id INT,
    session_id VARCHAR(255),
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_carts_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
