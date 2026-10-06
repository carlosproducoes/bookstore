CREATE TABLE IF NOT EXISTS exchanges (
    id BIGINT AUTO_INCREMENT,
    order_id BIGINT,
    status VARCHAR(255),
    return_to_inventory BOOLEAN,
    requested_at TIMESTAMP,
    resolved_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_exchanges_order_id FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT
);
