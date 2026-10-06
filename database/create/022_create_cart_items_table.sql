CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT,
    cart_id BIGINT,
    book_id BIGINT,
    quantity INT NOT NULL,
    added_at TIMESTAMP NOT NULL,
    is_blocked BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT fk_cart_items_cart_id FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE RESTRICT,
    CONSTRAINT fk_cart_items_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT
);
