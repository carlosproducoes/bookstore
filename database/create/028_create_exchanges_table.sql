CREATE TABLE IF NOT EXISTS exchanges (
    id INT AUTO_INCREMENT,
    order_id INT,
    status VARCHAR(255),
    return_to_inventory BOOLEAN,
    requested_at TIMESTAMP,
    resolved_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_exchanges_order_id FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT
);
