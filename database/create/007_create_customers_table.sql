CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT,
    code VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    birth_date DATE NOT NULL,
    cpf VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    ranking INT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_customers_code (code),
    UNIQUE KEY uk_customers_cpf (cpf),
    UNIQUE KEY uk_customers_email (email)
);
