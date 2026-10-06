CREATE TABLE IF NOT EXISTS exchange_coupons (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    code VARCHAR(255) NOT NULL,
    value DECIMAL(10,2) NOT NULL,
    is_used BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_exchange_coupons_code (code),
    CONSTRAINT fk_exchange_coupons_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
