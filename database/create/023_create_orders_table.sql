CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    delivery_address_id BIGINT,
    status VARCHAR(255),
    freight_value DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_orders_delivery_address_id FOREIGN KEY (delivery_address_id) REFERENCES customer_addresses(id) ON DELETE RESTRICT
);
