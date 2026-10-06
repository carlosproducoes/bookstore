CREATE TABLE IF NOT EXISTS customer_credit_cards (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    brand_id BIGINT,
    card_number VARCHAR(255) NOT NULL,
    printed_name VARCHAR(255) NOT NULL,
    security_code VARCHAR(255) NOT NULL,
    is_preferred BOOLEAN DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT fk_customer_credit_cards_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_customer_credit_cards_brand_id FOREIGN KEY (brand_id) REFERENCES card_brands(id) ON DELETE RESTRICT
);
