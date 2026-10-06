CREATE TABLE IF NOT EXISTS book_reviews (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    book_id BIGINT,
    rating INT,
    comment TEXT,
    created_at TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_book_reviews_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_book_reviews_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT
);
