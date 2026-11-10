INSERT INTO order_items (order_id, book_id, quantity, unit_price, status) VALUES
(1, 1, 2, 50.00, 'NORMAL'),
(2, 2, 1, 50.00, 'NORMAL'),
(3, 5, 2, 70.00, 'NORMAL'),
-- Itens dos pedidos históricos para Análise de Vendas por Categoria (RF0055 / RNF0043)
(4, 2, 2, 50.00, 'ENTREGUE'),
(5, 1, 3, 50.00, 'ENTREGUE'),
(6, 5, 3, 60.00, 'ENTREGUE'),
(7, 10, 2, 45.00, 'ENTREGUE'),
(8, 13, 4, 55.00, 'ENTREGUE'),
(9, 11, 4, 50.00, 'ENTREGUE'),
(10, 3, 3, 40.00, 'ENTREGUE'),
(11, 1, 5, 50.00, 'ENTREGUE'),
(12, 6, 2, 65.00, 'ENTREGUE'),
(13, 2, 5, 50.00, 'ENTREGUE'),
(14, 8, 4, 55.00, 'ENTREGUE'),
(15, 5, 6, 50.00, 'ENTREGUE'),
-- Itens dos pedidos com status diferente de ENTREGUE (Cenários 5 e 6)
(16, 2, 4, 50.00, 'APROVADA'),
(17, 1, 3, 50.00, 'REPROVADA'),
(18, 1, 4, 50.00, 'EM TRANSPORTE');
