CREATE TABLE IF NOT EXISTS inventory_entries (
    id BIGINT AUTO_INCREMENT,
    book_id BIGINT,
    supplier_id BIGINT,
    quantity INT NOT NULL,
    cost_price DECIMAL(10,2) NOT NULL,
    entry_date DATE NOT NULL,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_inventory_entries_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT,
    CONSTRAINT fk_inventory_entries_supplier_id FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT
);
