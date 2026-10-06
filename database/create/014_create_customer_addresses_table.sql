CREATE TABLE IF NOT EXISTS customer_addresses (
    id BIGINT AUTO_INCREMENT,
    customer_id BIGINT,
    alias VARCHAR(255),
    type VARCHAR(255),
    residence_type VARCHAR(255) NOT NULL,
    street_type VARCHAR(255) NOT NULL,
    street VARCHAR(255) NOT NULL,
    number VARCHAR(255) NOT NULL,
    neighborhood VARCHAR(255) NOT NULL,
    zip_code VARCHAR(255) NOT NULL,
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    country VARCHAR(255) NOT NULL,
    observations TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_customer_addresses_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
);
