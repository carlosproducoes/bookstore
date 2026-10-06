CREATE TABLE IF NOT EXISTS promotional_coupons (
    id BIGINT AUTO_INCREMENT,
    code VARCHAR(255) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    valid_until DATE,
    PRIMARY KEY (id),
    UNIQUE KEY uk_promotional_coupons_code (code)
);
