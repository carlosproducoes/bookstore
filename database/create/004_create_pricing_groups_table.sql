CREATE TABLE IF NOT EXISTS pricing_groups (
    id BIGINT AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    profit_margin DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id)
);
