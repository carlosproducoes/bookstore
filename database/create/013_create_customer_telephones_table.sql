CREATE TABLE IF NOT EXISTS customer_telephones (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    type VARCHAR(255) NOT NULL,
    ddd VARCHAR(255) NOT NULL,
    number VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_customer_telephones_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
