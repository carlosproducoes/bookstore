CREATE TABLE IF NOT EXISTS exchange_items (
    id BIGINT AUTO_INCREMENT,
    exchange_id BIGINT,
    order_item_id BIGINT,
    quantity INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_exchange_items_exchange_id FOREIGN KEY (exchange_id) REFERENCES exchanges(id) ON DELETE RESTRICT,
    CONSTRAINT fk_exchange_items_order_item_id FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE RESTRICT
);
