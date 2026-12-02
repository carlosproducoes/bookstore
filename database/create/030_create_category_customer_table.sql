CREATE TABLE IF NOT EXISTS category_customer (
    customer_id BIGINT,
    category_id BIGINT,
    PRIMARY KEY (customer_id, category_id),
    CONSTRAINT fk_category_customer_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_category_customer_category_id FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
);
