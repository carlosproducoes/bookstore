CREATE TABLE IF NOT EXISTS book_category (
    book_id BIGINT,
    category_id BIGINT,
    PRIMARY KEY (book_id, category_id),
    CONSTRAINT fk_book_category_book_id FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE RESTRICT,
    CONSTRAINT fk_book_category_category_id FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);
