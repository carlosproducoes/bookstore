INSERT INTO orders (customer_id, delivery_address_id, status, freight_value, total_amount, created_at, updated_at) VALUES
(1, 1, 'ENTREGUE', 15.00, 115.00, NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 20 DAY),
(2, 3, 'EM TRANSPORTE', 20.00, 70.00, NOW() - INTERVAL 5 DAY, NOW() - INTERVAL 2 DAY),
(3, 4, 'EM PROCESSAMENTO', 10.00, 150.00, NOW(), NOW());
