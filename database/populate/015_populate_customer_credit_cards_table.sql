-- card_number: só dígitos. security_code: BCrypt do CVV (os valores originais, na ordem: 123, 456, 789, 321, 654, 987, 234, 567, 890).
INSERT INTO customer_credit_cards (customer_id, brand_id, card_number, printed_name, security_code, is_preferred) VALUES
(1, 1, '4589831904278685', 'CARLOS SILVA', '$2a$10$ZtbS38JW0AX0zo6wOw2Myezzb5PwCNBoZg5/LbyJYabrNMkRPTDvG', true),
(1, 2, '4052520321414431', 'CARLOS SILVA', '$2a$10$8C6.9pNlwaQHwPw24c/yUefbBxTklmg1k0tMmX7EnDAzihyhvnUou', false),
(2, 1, '4771855532493083', 'ANA P SOUZA', '$2a$10$2i7P3Khk50IWELa7I6VAKO828mQeNuU.OpjDqq2Oc.IxhiJ8Dsym.', true),
(3, 3, '4210146252046197', 'MARCOS OLIVEIRA', '$2a$10$0Y7EmJBoiE0pBXdIVz4gguqQ0DROmztDG9/MIRes8pYeyoQWqmpWm', true),
(4, 2, '4300807681380298', 'BEATRIZ SANTOS', '$2a$10$9z3zI/mbguqcqG6Uf4yn8.WHZte12tm5F.sSQePGqnp/y/QmVelwW', true),
(5, 4, '4242335201585452', 'ALEX FERREIRA', '$2a$10$B2A/pmocv10ReSPCTWhjWOId1QX8YC0kRy5Y4gD4IXtWDxZ2mtBWu', true),
(6, 1, '4532119876543210', 'FERNANDA COSTA', '$2a$10$LxICnJmSAANiCPGg8o4Z3eHxWWeUCnGrB8nuqAazaq7CoKxMS9kKe', true),
(7, 2, '5412751234567890', 'RAFAEL ALMEIDA', '$2a$10$C/XwYdkixcQZ5f/vN6bC7.KIPjyddzlgHPNuK/2QBWYKUGC1AIiSy', true),
(8, 1, '4916338527419630', 'JULIANA MARTINS', '$2a$10$m4Xx2ss7Krs1wxdY9hJYi..twNJrzhFl6oWESH1wNfTt53WnFryYe', true);
