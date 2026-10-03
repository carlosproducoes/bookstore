CREATE TABLE IF NOT EXISTS order_items (
    id INT AUTO_INCREMENT,
    order_id INT,
    book_id INT,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    status VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_order_items_order_id FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE RESTRICT,
    CONSTRAINT fk_order_items_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT
);
