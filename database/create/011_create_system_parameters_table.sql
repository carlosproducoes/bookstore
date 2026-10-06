CREATE TABLE IF NOT EXISTS system_parameters (
    id BIGINT AUTO_INCREMENT,
    `key` VARCHAR(255) NOT NULL,
    value VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_system_parameters_key (`key`)
);
