# Rastreabilidade dos requisitos

Fonte única da situação de cada requisito do [REQUISITOS.md](REQUISITOS.md). O checklist do PPT, o DVP e o Plano de Testes copiam desta tabela; quando o código mudar, atualize aqui primeiro e rode `make docs`.

- **Apurado em:** 03/12/2026, por leitura do código (commit `3928781`). Em 05/12/2026 foram executados os cenários das Entregas 6, 8, 10 e 11 (40 cenários, todos aprovados). Em 07/12/2026, depois da correção da seleção de livros enviada ao modelo, os 8 cenários da Entrega 12 foram aprovados em duas execuções seguidas. Requisito sem cenário na coluna "Cenário" continua apurado só por leitura do código e deve ser conferido com o sistema rodando antes da gravação do vídeo.
- **Critério:** *Implementado* = a regra é aplicada no servidor e pode ser demonstrada pela tela. *Parcial* = existe, mas falta parte do requisito, ou só existe no banco/na interface. *Não implementado* = não há código que atenda.
- **Escopo combinado na disciplina:** só o cadastro de clientes tem telas de CRUD; livros, estoque e demais domínios entram por script (`database/populate/`). Por isso os grupos "Cadastro de Livros" e "Controle de estoque" aparecem quase todos como Parcial ou Não implementado.

Abreviações: código Java relativo a `src/main/java/br/com/fatecmogidascruzes/bookstore/`; telas relativas a `src/main/resources/templates/`; **E6** = `tests/entrega-6-crud-clientes/`; **E8** = `tests/entrega-8-criacao-pedido/`; **E10** = `tests/entrega-10-vendas-e-trocas/`; **E11** = `tests/entrega-11-analise-vendas/`; **E12** = `tests/entrega-12-chatbot-recomendacao/`.

## Resumo

| Grupo | Implementado | Parcial | Não implementado | Total |
|---|---|---|---|---|
| Cadastro de Livros | 2 | 7 | 6 | 15 |
| Cadastro de Clientes | 19 | 1 | 0 | 20 |
| Gerenciar Vendas Eletrônicas | 26 | 7 | 0 | 33 |
| Controle de estoque | 3 | 5 | 1 | 9 |
| Análise | 9 | 2 | 1 | 12 |
| IA generativa | 0 | 1 | 0 | 1 |
| Geral | 0 | 2 | 0 | 2 |
| **Total** | **59** | **25** | **8** | **92** |

São 91 identificadores distintos no DRS e 92 linhas, porque o DRS usa `RNF0044` para dois requisitos diferentes (ver "Inconsistências do DRS").

## Cadastro de Livros

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RF0011 | Cadastrar livro | Parcial | `catalog/entities/Book.java`; `database/create/012_create_books_table.sql`; `database/populate/012_populate_books_table.sql` | — | — | Só tabela, entidade e carga de 30 livros por script; não há tela nem caso de uso de cadastro. |
| RF0012 | Inativar cadastro de livro | Não implementado | coluna `books.is_active` | — | — | Não há ação de inativar; o livro inativo (LIV015) vem da carga. |
| RF0013 | Inativar livro de forma automática | Não implementado | — | — | — | Não há rotina nem parâmetro de valor mínimo de venda. |
| RF0014 | Alterar cadastro de livro | Não implementado | — | — | — | Não há tela nem caso de uso de alteração. |
| RF0015 | Consulta de livros | Parcial | `catalog/usecases/FindActiveBooks.java`; `catalog/repositories/BookRepository.java#findByFilters`; `catalog/controllers/CatalogController.java` | `customer-home.html` | — | A vitrine filtra por título, ISBN, autor e categoria, só livros ativos; faltam código, editora, ano, edição e código de barras. |
| RF0016 | Ativar cadastro de livros | Não implementado | colunas `activation_reason`, `activation_category_id` | — | — | Não há ação de ativar. |
| RNF0021 | Código de livro | Parcial | `Book.code` (único); `uk_books_code` | `customer-book-details.html` | — | Unicidade garantida pelo banco; os códigos LIV001–LIV030 vêm da carga, não há geração. |
| RNF0013 | Cadastro de domínios | Implementado | `database/populate/001`–`030`; `Makefile` (`setup`, `db:reset`, `db:populate`) | — | — | `make setup` cria e popula todas as tabelas de domínio. |
| RN0011 | Dados obrigatórios para o cadastro de um livro | Parcial | `database/create/012_create_books_table.sql` | — | — | Maioria dos campos é NOT NULL, mas autor, editora e grupo de precificação aceitam NULL e categoria não é obrigatória. |
| RN0012 | Associação com categorias | Implementado | `Book.categories` (`book_category`) | `customer-home.html`, `customer-book-details.html` | — | Livros com mais de uma categoria na carga, exibidas e filtráveis; a associação é feita por script. |
| RN0013 | Definindo valor de venda | Parcial | `Book#getSellingPrice`; `catalog/entities/PricingGroup.java` | `customer-book-details.html` | — | Preço é sempre custo + margem do grupo, mas o grupo não é obrigatório no banco. |
| RN0014 | Validar margem de lucro | Não implementado | — | — | — | Não há alteração manual de valor nem autorização de gerente. |
| RN0015 | Associar motivo de inativação | Parcial | colunas `inactivation_reason`, `inactivation_category_id`; `database/populate/005_populate_status_categories_table.sql` | — | — | Só colunas e categorias na carga; o livro inativo está sem justificativa. |
| RN0016 | Associar motivo de inativação automática | Não implementado | — | — | — | Não há inativação automática; a categoria FORA DE MERCADO não está na carga. |
| RN0017 | Associar motivo de ativação | Parcial | colunas `activation_reason`, `activation_category_id` | — | — | Só colunas e categorias na carga; não há ação de ativar. |

## Cadastro de Clientes

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RF0021 | Cadastrar cliente | Implementado | `customer/usecases/CreateCustomer.java`; `customer/controllers/CustomerController.java#store` | `admin/customers/new.html` | E6 cenário 01 | Dados pessoais, telefone, senha e três endereços em uma transação, validados no servidor. |
| RF0022 | Alterar cliente | Implementado | `customer/usecases/UpdateCustomer.java`; `CustomerController#update` | `admin/customers/edit.html` | E6 cenário 06 | Altera os dados cadastrais com checagem de CPF e e-mail duplicados. |
| RF0023 | Inativar cadastro de cliente | Implementado | `customer/usecases/InactivateCustomer.java`; `CustomerController#inactivate` | `admin/customers/details.html` | E6 cenários 11, 12 | Grava `is_active = false`; não há reativação. |
| RF0024 | Consulta de clientes | Implementado | `customer/usecases/FindCustomers.java`; `CustomerRepository#search` | `admin/customers/index.html` | E6 cenário 05 | Filtros por código, nome, CPF, e-mail e status, combinados ou isolados. |
| RF0025 | Consulta de transações | Implementado | `order/usecases/FindOrdersByCustomer.java`; `CustomerController#detailsView` | `admin/customers/details.html` | E6 cenário 13 | O detalhe do cliente lista todos os pedidos; trocas e cupons não aparecem ali. |
| RF0026 | Cadastro de endereços de entrega | Implementado | `customer/usecases/CreateCustomerAddress.java`; `customer/controllers/AddressController.java` | `admin/customers/addresses/` | E6 cenário 08 | Vários endereços por cliente, cada um com apelido obrigatório. |
| RF0027 | Cadastro de cartões de crédito | Implementado | `customer/usecases/CreateCustomerCard.java`, `SetPreferredCustomerCard.java`; `customer/controllers/CardController.java` | `admin/customers/cards/` | E6 cenário 10 | Vários cartões; sempre há um preferencial. |
| RF0028 | Alteração apenas de senha | Implementado | `customer/usecases/ChangeCustomerPassword.java`; `CustomerController#changePassword` | `admin/customers/details.html` | E6 cenário 07 | Formulário próprio de senha, separado da edição de dados. |
| RNF0031 | Senha forte | Implementado | `CreateCustomer#execute`; `ChangeCustomerPassword#execute` | `fragments/customer-fields.html` | E6 cenários 03, 07 | Servidor exige 8+ caracteres, maiúscula, minúscula e caractere especial. |
| RNF0032 | Confirmação de senha | Implementado | `CreateCustomer#execute`; `ChangeCustomerPassword#execute` | `fragments/customer-fields.html` | E6 cenários 03, 07 | Igualdade entre senha e confirmação checada no servidor. |
| RNF0033 | Senha criptografada | Implementado | `BCryptPasswordEncoder` em `CreateCustomer` e `ChangeCustomerPassword` | — | — | Senha gravada como hash BCrypt, inclusive na carga. |
| RNF0034 | Alteração apenas de endereços | Implementado | `CreateCustomerAddress`, `UpdateCustomerAddress`, `DeleteCustomerAddress` | `admin/customers/addresses/` | E6 cenário 08 | Endereços têm CRUD próprio, sem tocar nos demais dados. |
| RNF0035 | Código de cliente | Implementado | `CreateCustomer#execute`; `uk_customers_code` | `admin/customers/index.html` | E6 cenário 01 | Código gerado no servidor e único no banco. |
| RN0021 | Cadastro de endereço de cobrança | Implementado | `CreateCustomer#execute`; `DeleteCustomerAddress#execute`; `UpdateCustomerAddress#execute` | `admin/customers/new.html` | E6 cenários 01, 09 | O cadastro sempre cria um endereço de cobrança e o servidor impede excluir o último. |
| RN0022 | Cadastro de endereço de entrega | Implementado | idem RN0021 | `admin/customers/new.html` | E6 cenário 01 | Mesma garantia, para o tipo entrega. |
| RN0023 | Composição do registro de endereços | Implementado | `CreateCustomerAddress.AddressData#validate`; `customer/entities/CustomerAddress.java` | `fragments/address-fields.html` | E8 cenário 03 | Campos obrigatórios validados no servidor; País é fixo em "Brasil". |
| RN0024 | Composição do registro de cartões de crédito | Implementado | `CreateCustomerCard#validate`; `UpdateCustomerCard.java` | `fragments/card-fields.html` | E8 cenário 03 | Número, nome impresso, bandeira e código de segurança exigidos no servidor. |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | Implementado | `CreateCustomerCard#validate`; `FindCardBrands.java` | `admin/customers/cards/form.html` | E8 cenário 03 | A bandeira precisa existir em `card_brands`. |
| RN0026 | Dados obrigatórios para o cadastro de um cliente | Implementado | `CustomerController.CustomerForm`; `CreateCustomer#execute` | `admin/customers/new.html` | E6 cenários 01, 02, 04 | Todos os dados obrigatórios validados no servidor; o dígito verificador do CPF não é conferido. |
| RN0027 | Ranking de cliente | Parcial | `Customer.ranking` | `admin/customers/details.html` | — | A coluna existe e é exibida, mas nenhum código calcula o ranking: fica 0 para todos. |

## Gerenciar Vendas Eletrônicas

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RF0031 | Gerenciar carrinho de compra | Implementado | `checkout/usecases/AddBookToCart.java`, `UpdateCartItemQuantity.java`, `RemoveCartItem.java`, `GetCart.java` | `customer-cart.html` | E8 cenário 01; E10 cenário 01 | Adicionar, alterar, excluir e visualizar persistem em `carts`/`cart_items`. |
| RF0032 | Definir quantidade de itens no para o carrinho | Implementado | `AddBookToCart#execute`; `UpdateCartItemQuantity#execute` | `customer-book-details.html`, `customer-cart.html` | E8 cenário 01 | Quantidade editável no detalhe do livro e no carrinho. |
| RF0033 | Realizar compra | Implementado | `order/usecases/CreateOrder.java`; `order/controllers/OrderController.java#createOrder` | `customer-checkout.html`, `order-success.html` | E8 cenário 02; E10 cenário 01 | Pedido criado a partir dos itens ativos do carrinho. |
| RF0034 | Calcular frete | Parcial | `CreateOrder#execute`; `checkout/controllers/CheckoutController.java`; `CheckoutApiController.java` | `customer-checkout.html` | E8 cenários 02, 03; E10 cenário 01 | Frete fixo por UF (SP R$ 10, demais R$ 20); não considera os itens. O carrinho mostra R$ 15 estimado. |
| RF0035 | Selecionar endereço de entrega | Parcial | `CheckoutController#selectAddress`, `#addAddress` | `customer-checkout.html` | E8 cenários 02, 03; E10 cenário 01 | Seleção e cadastro funcionam, mas o endereço novo é sempre gravado no perfil, mesmo sem marcar "salvar". |
| RF0036 | Selecionar forma de pagamento | Implementado | `CheckoutController#addCard`, `#updateCardPayment`, `#applyCoupons`; `checkout/dto/CheckoutSession.java` | `customer-checkout.html` | E8 cenários 02, 03, 04; E10 cenários 01, 02 | Cartões do perfil, cartão novo com opção de salvar e cupons. |
| RF0037 | Uso de cupom para pagamento | Implementado | `CreateOrder#execute` | `customer-checkout.html` | E8 cenários 05, 06; E10 cenários 03, 04, 11 | Combina cupom promocional, cupons de troca e cartões. |
| RF0038 | Finalizar Compra | Parcial | `CreateOrder#execute` | `customer-checkout.html`, `order-success.html` | E8 cenários 02, 07; E10 cenário 01 | EM PROCESSAMENTO só existe dentro da transação: a tela já mostra APROVADA ou REPROVADA. |
| RF0039 | Despachar produtos para entrega | Implementado | `order/usecases/UpdateOrderStatus.java#dispatchOrder`; `order/controllers/AdminOrderController.java` | `admin/orders/index.html` | E10 cenário 07 | Só APROVADA → EM TRANSPORTE. |
| RF0040 | Produtos entregues | Implementado | `UpdateOrderStatus#confirmDelivery` | `admin/orders/index.html` | E10 cenário 07; E11 cenário 06 | Só EM TRANSPORTE → ENTREGUE. |
| RF0041 | Solicitar troca | Implementado | `order/usecases/RequestExchange.java`; `OrderController#requestOrderExchange` | `customer-orders.html` | E10 cenários 09, 10 | Troca de um item (com quantidade) ou do pedido inteiro. |
| RF0042 | Autorizar trocas | Implementado | `order/usecases/ManageExchange.java#authorizeExchange` | `admin/orders/index.html` | E10 cenário 10 | Só EM TROCA → TROCA AUTORIZADA. |
| RF0043 | Visualização de trocas | Implementado | `AdminOrderController#listOrdersAndExchanges`; `order/repositories/ExchangeRepository.java` | `admin/orders/index.html` | E10 cenário 10 | Lista todas as trocas e filtra por situação. |
| RF0044 | Confirmar recebimento de itens para troca | Parcial | `ManageExchange#confirmReceipt`; `AdminOrderController#confirmReceipt` | `admin/orders/index.html` | E10 cenário 10 | Defeito: desmarcar "retornar ao estoque" não tem efeito, o item sempre volta (`defaultValue = "true"`). |
| RF0045 | Gerar cupom de troca após recebimento de itens | Implementado | `ManageExchange#confirmReceipt` | `customer-orders.html`, `customer-checkout.html` | E10 cenários 10, 11 | Cupom no valor dos itens trocados, disponível ao cliente. |
| RNF0042 | Apresentar itens retirados do carrinho | Implementado | `checkout/entities/Cart.java#getExpiredItems`; `GetCart#restoreExpiredItems` | `customer-cart.html` | E10 cenário 06 | Itens expirados listados, compra desabilitada e readição disponível. |
| RN0028 | Validar retorno da operadora de cartão de credito | Implementado | `CreateOrder#execute` | `order-success.html` | E10 cenários 01, 05 | Baixa de estoque só na compra APROVADA; a operadora é simulada. |
| RN0031 | Validar estoque para adição de itens no carrinho | Implementado | `AddBookToCart#execute`; `Book#getAvailableStock` | `customer-book-details.html`, `customer-cart.html` | E8 cenário 01 | Servidor rejeita quantidade acima do disponível. |
| RN0032 | Validar estoque para compra | Implementado | `GetCart#revalidateCartStock` | `customer-checkout.html`, `customer-cart.html` | — | Ajusta a quantidade ou remove o item e avisa o usuário. |
| RN0033 | Uso de cupom promocional para pagamento | Implementado | `CheckoutSession.promotionalCouponId`; `CreateOrder#execute` | `customer-checkout.html` | E8 cenário 05; E10 cenário 03 | Só cabe um cupom promocional por compra. |
| RN0034 | Uso de diversos cartões de crédito | Implementado | `CreateOrder#execute`; `CheckoutApiController#calculateSummary` | `customer-checkout.html` | E8 cenários 04, 05; E10 cenário 02 | Cartão abaixo de R$ 10,00 é recusado no caso de uso. |
| RN0035 | Uso de cupons junto a cartão de crédito | Implementado | `CreateOrder#execute` | `customer-checkout.html` | E8 cenário 05; E10 cenário 03 | Valor menor que R$ 10,00 no cartão só quando os cupons deixam restante menor que isso. |
| RN0036 | Gerar cupom de troca | Implementado | `CreateOrder#execute`; `CheckoutApiController#calculateSummary` | `customer-checkout.html`, `customer-orders.html` | E8 cenários 06, 08; E10 cenário 04 | O troco é gerado e o cupom desnecessário é recusado em qualquer ordem de seleção (o de menor valor é retirado). |
| RN0037 | Validar Forma de Pagamento para finalização de compra | Parcial | `CreateOrder#execute` | `customer-checkout.html` | E10 cenários 01, 05 | Valida validade e uso dos cupons; não confere se cupom, cartão e endereço pertencem ao cliente. |
| RN0038 | Alterar status da compra conforme processo de aprovação de forma de pagamento | Implementado | `CreateOrder#execute` | `order-success.html` | E10 cenários 01, 02, 05 | APROVADA ou REPROVADA gravadas no pedido e nos itens. |
| RN0039 | Alterar status da compra para transporte | Implementado | `UpdateOrderStatus#dispatchOrder` | `admin/orders/index.html` | E10 cenário 07 | Status exato EM TRANSPORTE. |
| RN0040 | Alterar status da compra após entrega | Implementado | `UpdateOrderStatus#confirmDelivery` | `admin/orders/index.html` | E10 cenário 07; E11 cenário 06 | Status exato ENTREGUE. |
| RN0041 | Gerar pedido de troca | Implementado | `RequestExchange#execute`; `order/entities/Exchange.java` | `customer-orders.html` | E10 cenários 09, 10 | Cria a troca com status EM TROCA; na troca parcial o pedido inteiro também muda. |
| RN0042 | Alterar status do pedido após recebimento de troca | Implementado | `ManageExchange#confirmReceipt` | `admin/orders/index.html` | E10 cenário 10 | Troca, pedido e itens passam a TROCADO. |
| RN0043 | Validação para solicitar troca | Implementado | `RequestExchange#execute` | `customer-orders.html` | E10 cenários 08, 09 | Recusado no servidor quando o pedido não está ENTREGUE. |
| RN0044 | Bloqueio de produtos | Parcial | `AddBookToCart#execute`; `GetCart#execute`; `Book.blockedStock` | `customer-cart.html` | E10 cenário 06 | Bloqueio e prazo parametrizado existem, mas a expiração só ocorre quando o dono abre o carrinho ou o checkout (não há rotina agendada). |
| RN0045 | Retirar item do carrinho | Implementado | `GetCart#execute`; `Cart#getActiveItems` | `customer-cart.html` | E10 cenário 06 | Ao desbloquear, o item vai para "Reserva expirada". |
| RN0046 | Gerar notificação de autorização de troca | Parcial | `OrderController#myOrders` | `customer-orders.html` | E10 cenário 10 | Não há notificação gravada: é um aviso derivado do status, visível só em "Meus pedidos". |

## Controle de estoque

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RF0051 | Realizar entrada em estoque | Parcial | `catalog/entities/InventoryEntry.java`; `database/populate/021_populate_inventory_entries_table.sql` | — | — | Só tabela, entidade e carga; não há tela de entrada. |
| RF0052 | Calcular valor de venda | Implementado | `Book#getSellingPrice` | `customer-book-details.html` | — | Custo + margem do grupo de precificação, calculado no servidor e usado no pedido. |
| RF0053 | Dar baixa em estoque | Implementado | `CreateOrder#execute` | `customer-book-details.html` | E10 cenários 01, 05 | Compra aprovada desconta das entradas mais antigas; o cenário 01 da Entrega 10 confere o estoque antes e depois. |
| RF0054 | Realizar reentrada em estoque | Implementado | `ManageExchange#confirmReceipt` | `admin/orders/index.html` | E10 cenário 10 | A quantidade trocada é somada à entrada mais antiga do livro. |
| RN0050 | Validar dados de estoque | Parcial | `database/create/021_create_inventory_entries_table.sql` | — | — | Quantidade, custo e data são NOT NULL; livro e fornecedor aceitam NULL e não há entrada pela aplicação. |
| RN0051 | Definir valor de item com diferentes custos | Parcial | `Book#getSellingPrice` | `customer-book-details.html` | — | Usa o maior custo entre as entradas, mas a carga tem uma única entrada por livro. |
| RN0061 | Quantidade de itens | Não implementado | — | — | — | Não há validação nem restrição no banco contra quantidade zero. |
| RN0062 | Valor de custo | Parcial | `inventory_entries.cost_price NOT NULL` | — | — | Obrigatoriedade só no banco. |
| RNF0064 | Data de entrada | Parcial | `inventory_entries.entry_date NOT NULL` | — | — | Obrigatoriedade só no banco. |

## Análise

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RF0055 | Analisar histórico de vendas | Implementado | `analytics/controllers/SalesAnalyticsController.java`; `analytics/usecases/AnalyzeSalesHistory.java`; `OrderRepository#findDeliveredSalesByCategoriesAndPeriod` | `admin/analytics/sales.html` | E11 cenários 01, 02, 04, 05, 06 | Consulta por período e categoria, restrita ao perfil administrador. |
| RF0056 | Filtrar período de análise de vendas | Implementado | `AnalyzeSalesHistory#execute` | `admin/analytics/sales.html` | E11 cenário 04 | Data de fim anterior à de início é recusada no servidor; não há cenário para essa recusa. |
| RF0057 | Selecionar categorias para comparação | Implementado | `SalesAnalyticsController#viewSalesAnalytics`; `AnalyzeSalesHistory#execute` | `admin/analytics/sales.html` | E11 cenário 02 | Uma ou mais categorias viram séries simultâneas. |
| RF0058 | Exportar dados do gráfico de vendas | Não implementado | — | — | — | Não há exportação em planilha; a Entrega 11 a deixou fora do escopo. |
| RNF0043 | Gráfico de linhas | Implementado | `static/js/sales-analytics.js#renderChart` | `admin/analytics/sales.html` | E11 cenário 03 | Chart.js, X = mês/ano, Y = valor em R$, uma cor por categoria. |
| RNF0044 (eixo) | Formatação monetária do eixo de valores | Implementado | `sales-analytics.js#renderChart` | `admin/analytics/sales.html` | — | Eixo em formato monetário brasileiro com escala automática. |
| RNF0045 | Legenda do gráfico | Implementado | `sales-analytics.js#renderChart` | `admin/analytics/sales.html` | — | Legenda inferior com nome e cor de cada categoria. |
| RNF0046 | Interatividade do gráfico | Implementado | `sales-analytics.js#renderChart` | `admin/analytics/sales.html` | — | Dica de valor ao passar o cursor; mostra todas as categorias do mês. |
| RN0071 | Granularidade do período | Implementado | `OrderRepository#findDeliveredSalesByCategoriesAndPeriod` | `admin/analytics/sales.html` | E11 cenário 03 | Soma mensal por categoria (quantidade × preço unitário). |
| RN0072 | Período mínimo e máximo de análise | Parcial | `AnalyzeSalesHistory#monthsCovered` | `admin/analytics/sales.html` | — | O máximo de 24 meses é barrado; o mínimo de 1 mês não. |
| RN0073 | Categorias sem vendas no período | Implementado | `AnalyzeSalesHistory#execute` | `admin/analytics/sales.html` | E11 cenário 01 | Mês sem venda vira ponto R$ 0,00 e a linha fica contínua. |
| RN0074 | Consideração de status para o cálculo | Parcial | `OrderRepository#findDeliveredSalesByCategoriesAndPeriod` | `admin/analytics/sales.html` | E11 cenário 05 | O código conta só ENTREGUE, como definiu o enunciado da Entrega 11; o DRS inclui APROVADA e EM TRANSPORTE. |

## IA generativa

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RNF0044 (IA) | Recomendação com IA Generativa | Parcial | `chat/usecases/ProcessChatMessage.java`, `EvaluateChatMessage.java`, `TrainRecommendationModel.java`; `chat/controllers/ChatApiController.java` | `fragments/chat-widget.html` | E12 cenários 01 a 08 | Recomendação, chat e avaliação das respostas existem; o ajuste fino do modelo é feito fora do sistema (`ai-training/`), o botão de treino só consolida o conjunto de dados. |

## Geral

| ID | Nome | Situação | Código | Tela | Cenário | Observação |
|---|---|---|---|---|---|---|
| RNF0011 | Tempo de resposta para consultas | Parcial | `AnalyzeSalesHistory#execute` | `admin/analytics/sales.html` | E11 cenário 08 | Só a consulta de análise de vendas é medida e testada. |
| RNF0012 | Log de transação | Parcial | `core/audit/AuditService.java` | — | — | Só pedidos e trocas gravam log, com usuário fixo; o cadastro de clientes não gera log. |

## Inconsistências do DRS

Registradas aqui e não resolvidas por suposição; devem ir para a seção de riscos do Plano de Testes e ser comunicadas ao professor.

| Item | O que foi encontrado |
|---|---|
| RNF0044 | O identificador é usado em dois requisitos diferentes: "Formatação monetária do eixo de valores" e "Recomendação com IA Generativa". |
| RNF0046 | No DRS é "Interatividade do gráfico"; o enunciado da Entrega 10 cita RNF0046 como notificação de autorização de troca, que no DRS é a RN0046. |
| RNF0064 | "Data de entrada" está listada entre as regras de negócio de estoque, mas tem identificador e tipo de requisito não funcional. |
| RN0074 | O DRS manda contabilizar APROVADA, EM TRANSPORTE e ENTREGUE; o enunciado da Entrega 11 restringe a ENTREGUE. |
| RF0058 | A descrição traz restos de cabeçalho de tabela ("Requisitos Não Funcionais / ID / Nome / Descrição"). |

## Cenários automatizados existentes

| Entrega | Onde | Quantidade | Padrão `tests/entrega-N/cenario-XX` |
|---|---|---|---|
| 2 — Protótipo | — | 0 | — |
| 6 — CRUD de clientes | `tests/entrega-6-crud-clientes/` | 13 | Sim |
| 8 — Criação de pedido | `tests/entrega-8-criacao-pedido/` | 8 | Sim |
| 10 — Vendas e trocas | `tests/entrega-10-vendas-e-trocas/` | 11 | Sim |
| 11 — Análise de vendas | `tests/entrega-11-analise-vendas/` | 8 | Sim |
| 12 — Chatbot | `tests/entrega-12-chatbot-recomendacao/` | 8 | Sim |
