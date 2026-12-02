-- Preferências declaradas de categorias por cliente (RNF0044 - Critério 3.e)
-- Categorias: 1=Ficção Científica, 2=Fantasia, 3=Terror, 4=Biografia, 5=Tecnologia, 6=Desenvolvimento Pessoal, 7=História, 8=Romance
-- Nota: Cliente 8 (Juliana Martins) inicia sem preferências e sem compras para demonstrar o caso de Cold Start!
INSERT INTO category_customer (customer_id, category_id) VALUES
(1, 1),
(1, 5),
(2, 2),
(2, 8),
(3, 3),
(3, 2),
(4, 8),
(4, 4),
(5, 5),
(5, 6),
(6, 7),
(6, 4),
(7, 1),
(7, 7);
