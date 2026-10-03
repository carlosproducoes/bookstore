CREATE TABLE IF NOT EXISTS cart_items (
    id INT AUTO_INCREMENT,
    cart_id INT,
    book_id INT,
    quantity INT NOT NULL,
    added_at TIMESTAMP NOT NULL,
    is_blocked BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT fk_cart_items_cart_id FOREIGN KEY (cart_id) REFERENCES carts(id) ON DELETE RESTRICT,
    CONSTRAINT fk_cart_items_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT
);
