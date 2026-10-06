CREATE TABLE IF NOT EXISTS order_payments (
    id BIGINT AUTO_INCREMENT,
    order_id BIGINT,
    payment_method VARCHAR(255),
    amount DECIMAL(10,2) NOT NULL,
    credit_card_id BIGINT,
    promotional_coupon_id BIGINT,
    exchange_coupon_id BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_payments_order_id FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT,
    CONSTRAINT fk_order_payments_credit_card_id FOREIGN KEY (credit_card_id) REFERENCES customer_credit_cards(id) ON DELETE RESTRICT,
    CONSTRAINT fk_order_payments_promotional_coupon_id FOREIGN KEY (promotional_coupon_id) REFERENCES promotional_coupons(id) ON DELETE RESTRICT,
    CONSTRAINT fk_order_payments_exchange_coupon_id FOREIGN KEY (exchange_coupon_id) REFERENCES exchange_coupons(id) ON DELETE RESTRICT
);
