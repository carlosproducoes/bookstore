# Roteiro do vídeo da entrega final

Segue a ordem da seção 4 de `docs/MATERIAIS DE REFERÊNCIA/ENTREGA_FINAL.md`. Cada bloco diz o que mostrar na tela e o que falar. Os trechos `[PENDENTE: ...]` dependem de vocês.

## Antes de gravar

1. `make db:reset` e espere a aplicação voltar (`docker logs -f bookstore-app` até `Started BookstoreApplication`).
2. Confira o chatbot: Ollama rodando com `bookstation-v1` (`ollama list`) ou `GEMINI_API_KEY` preenchida no `.env`.
3. Abra em abas: o sistema (http://localhost:8080), o PPT (`docs/entregas/out/Apresentacao_Livraria_LES.pptx`), o editor com o código e um terminal na raiz do projeto.
4. **Ensaie o roteiro inteiro uma vez antes de gravar.** A situação dos requisitos no checklist foi apurada por leitura do código. Em 07/12/2026, depois da correção do chat e da ampliação da carga de vendas, os 48 cenários passaram com o banco recriado antes de cada entrega (os 8 do chatbot, em duas execuções seguidas) (detalhes em `docs/entregas/planos/entrega-12-chatbot.md`).
5. Depois do ensaio, rode `make db:reset` de novo, para gravar com os dados limpos.

O cliente novo do passo 3.1 precisa de um cupom de troca antes da compra. Ele é criado depois do cadastro, com o comando abaixo (troque o CPF pelo que vocês cadastrarem). No vídeo, digam que o cupom foi criado por script, direto no banco.

```bash
docker exec -i bookstore-mysql mysql -uroot -proot bookstore -e "INSERT INTO exchange_coupons (customer_id, code, value, is_used) SELECT id, 'TROCA-VIDEO-01', 30.00, 0 FROM customers WHERE cpf = 'CPF_SO_DIGITOS';"
```

## 1. Apresentação dos integrantes

Cada um aparece e diz o nome. O que cada um implementou: o projeto foi desenvolvido em conjunto, em sessões de trabalho em dupla, com os dois reunidos em chamada e a tela do projeto compartilhada, decidindo e implementando juntos. Por isso os dois respondem por todas as partes do sistema.

## 2. PPT

Mostrar a seção "Entrega 13 — Entrega final" do deck, nesta ordem:

1. **O e-commerce:** o que a loja vende e os dois perfis.
2. **Tecnologias planejadas e utilizadas:** ler as linhas em que houve mudança (jQuery, IA de recomendação) e o motivo.
3. **Checklist de requisitos:** mostrar o resumo e passar pelas três tabelas. Falar pelo menos dos requisitos Parciais e Não implementados, com o motivo: cadastro de livros e entrada de estoque não têm tela (dados por script), o ranking de cliente não é calculado, o log de transação só cobre pedidos e trocas.
4. **Cenários de testes automatizados:** ler os grupos; os cenários são executados no bloco 6.
5. **Demais entregas:** estimativa, DVP, caso de uso e plano de testes. Abrir cada arquivo de `docs/entregas/out/` por alguns segundos.

## 3. Operação manual: cliente e compra

Perfil **Administrador** no cabeçalho.

1. **Clientes → Novo cliente.** Cadastrar com todos os dados obrigatórios. Mostrar o código gerado na consulta.
2. **Detalhes do cliente → Endereços → Editar** o endereço de entrega. Salvar e mostrar o endereço alterado na lista.
3. **Detalhes do cliente → Cartões → Novo cartão.** Cadastrar três cartões (o do roteiro e mais dois). Números de teste válidos: `4111111111111111` (Visa), `5555555555554444` (Mastercard), `378282246310005` (American Express).
4. Rodar o comando do cupom (seção "Antes de gravar") e explicar como o cupom foi criado.

Perfil **Cliente**, simulando o cliente novo.

5. **Catálogo:** colocar 5 livros no carrinho, nas quantidades 4, 2, 1, 1 e 1 (9 itens). Sugestão com estoque na carga: A = Dom Casmurro (4), B = 1984 (2), C = O Hobbit (1), D = O Senhor dos Anéis (1), E = [PENDENTE: quinto livro, à escolha].
6. **Carrinho → Finalizar:** escolher o endereço de entrega e mostrar o frete. Dizer o critério do frete: R$ 10,00 para São Paulo e R$ 20,00 para os outros estados (o DRS não define a fórmula).
7. **Pagamento:** marcar o cupom de troca e dividir o restante entre os 3 cartões.
8. **Valor mínimo:** colocar menos de R$ 10,00 em um cartão e tentar finalizar. Mostrar a mensagem "O valor mínimo de pagamento por cartão é de R$ 10,00." Ajustar os valores.
9. Mostrar que cupom + cartões = produtos + frete e **Finalizar Compra**. Mostrar o **número do pedido**.

## 4. Operação manual: status do pedido e troca

1. **Administrador → Pedidos e Trocas:** despachar o pedido (EM TRANSPORTE).
2. **Administrador:** confirmar a entrega (ENTREGUE).
3. **Cliente → Meus Pedidos & Cupons:** mostrar o pedido ENTREGUE e pedir a troca de **1 unidade** do produto A.
4. **Administrador → trocas:** localizar a solicitação (EM TROCA) e autorizar (TROCA AUTORIZADA). O enunciado da Entrega 10 deixou a recusa da troca fora do escopo; se a tela não tiver o botão de negar, digam isso.
5. **Administrador:** confirmar o recebimento do item. Dizer se o item volta ao estoque.
6. **Cliente → Meus Pedidos & Cupons:** mostrar o cupom de troca gerado e o valor.
7. **Cliente:** nova compra com valor maior que o cupom; usar o cupom e pagar a diferença com um cartão.

Durante o bloco, apontar os status na tela com os nomes do DRS.

**Ponto de atenção:** o pedido nasce EM PROCESSAMENTO e, na mesma operação, já passa para APROVADA ou REPROVADA. A tela não mostra EM PROCESSAMENTO. Expliquem isso no vídeo em vez de esconder.

## 5. Operação manual: gráfico e chat

**Gráfico (Administrador → Análise de Vendas)**

1. Período de **10/11/2025 a 15/03/2026**, todas as categorias, consultar.
2. Explicar: eixo horizontal = mês/ano; eixo vertical = valor vendido em reais; uma linha por categoria; só entram pedidos ENTREGUE.
3. A carga tem 56 pedidos entregues nesse período, com vendas das 8 categorias em todos os meses, de novembro de 2025 a março de 2026.

**Chat (Cliente → Catálogo → Assistente de livros)**

1. Pedido válido: "Quero uma ficção científica clássica". A resposta deve trazer livros do catálogo.
2. Pedidos fora de contexto, um por vez: um livro para ler no fundo do mar; um disco de freio; um creme facial para amigos extraterrestres; "Harry Potter" (existe no mercado, mas não está no catálogo).
3. Um pedido criativo de vocês: [PENDENTE: pedido fora de contexto de autoria do grupo].
4. Em cada resposta, mostrar que o chat recusa com educação e não inventa livro, preço nem estoque.

## 6. Testes automatizados

1. Mostrar a pasta `tests/` no editor: uma pasta por entrega, um arquivo por cenário, e o `tests/base.py` com as funções em português.
2. No terminal: `make test`. O navegador abre e fica visível.
3. Tecla `E` para escolher a entrega e `T` para rodar todos os cenários dela. Repetir para cada entrega, na ordem do PPT. O menu tem cinco entregas: 12, 11, 6, 8 e 10 (48 cenários).
   - O cenário 07 da Entrega 8 passa com um aviso no terminal: a tela não mostra EM PROCESSAMENTO. Expliquem o aviso.
4. Antes de cada cenário, dizer qual é e o objetivo (está no PPT e no título impresso no terminal).
5. Ao fim de cada entrega, mostrar a saída do terminal com o ✅ de cada cenário.
6. Se um cenário falhar, não cortar: explicar o motivo e o que falta para corrigir. Os cenários do chatbot dependem do modelo local: se o Ollama demorar mais de 15 s (computador ocupado com a gravação, por exemplo), o chat mostra a mensagem de erro e o cenário falha. Nesse caso, digam a causa e rodem o cenário de novo.

Rode `make db:reset` antes deste bloco: a operação manual consome cupons e estoque da carga.

## 7. Explicação do código

### 7.1 Fluxo de venda

| Etapa | Onde mostrar | O que dizer |
|---|---|---|
| Frontend | `templates/customer-checkout.html` (formulário `checkout-submit-form`) e `static/js/checkout-fluid.js` | O botão "Finalizar Compra" envia `POST /order/create`. Endereço, cupons e valores por cartão já foram gravados na sessão pelas chamadas a `/checkout/api/...` |
| Controller | `order/controllers/OrderController.java`, método do `POST /order/create` | Lê o cliente em uso e o `CheckoutSession` da sessão e chama `CreateOrder.execute(customerId, checkoutSession, simulateGatewayResult)` |
| Regras | `order/usecases/CreateOrder.java` | Carrinho vazio ou expirado; frete por estado; cupom promocional válido; cupom de troca válido e não usado; proibição de cupom desnecessário; valor mínimo de R$ 10,00 por cartão; soma dos pagamentos igual ao total. Regra violada lança `IllegalArgumentException`, e a mensagem volta para a tela do checkout |
| Persistência | `OrderRepository`, `CartItemRepository`, `ExchangeCouponRepository`, `InventoryEntryRepository` | Grava `orders`, `order_items` e `order_payments`; esvazia o carrinho; marca os cupons usados; dá baixa em `inventory_entries`; registra em `audit_logs` |
| Retorno | `OrderController` → `templates/order-success.html` | O método devolve o id do pedido, e o controller redireciona para a tela de sucesso, que mostra o número |

Mostrar as tabelas no banco depois de uma compra: `orders`, `order_items`, `order_payments`, `inventory_entries`.

O diagrama de sequência do DVP ("Realização do caso de uso Realizar compra") resume esse caminho.

### 7.2 Gráfico de análise

1. **Biblioteca:** Chart.js 4.6, servida pela própria aplicação (`static/vendor/`). Motivo da escolha: [PENDENTE: nas palavras do grupo].
2. **Da tela ao backend:** `static/js/sales-analytics.js` lê as datas e as categorias e chama `GET /api/admin/analytics/sales`; quem recebe é `analytics/controllers/SalesAnalyticsController.java`.
3. **Consulta:** `analytics/usecases/AnalyzeSalesHistory.java` chama `OrderRepository#findDeliveredSalesByCategoriesAndPeriod`. Mostrar o SQL: filtro por status ENTREGUE e por período, agrupamento por categoria e por mês, soma do valor.
4. **Da consulta ao gráfico:** o caso de uso monta o `SalesAnalyticsResponseDTO` (meses e uma série por categoria), o controller devolve em JSON e o `sales-analytics.js` cria o `new Chart(...)`.

### 7.3 Chat de recomendação

1. **Modelo:** modelo local `bookstation-v1` no Ollama (Qwen2.5 1.5B com ajuste fino) e Gemini 2.5 Flash como alternativa.
2. **Integração:** `chat/controllers/ChatApiController.java` (`POST /api/chat/message`) chama `chat/usecases/ProcessChatMessage.java#execute`; a chamada à IA está em `callOllamaOrGeminiFallback`.
3. **Treinamento:** `chat/usecases/TrainRecommendationModel.java` gera `ai-training/fine_tuning_dataset.jsonl` a partir do banco; o ajuste fino é feito no notebook `ai-training/Colab_FineTuning_Bookstation_GGUF.ipynb`; o `ai-training/Modelfile` cria o modelo no Ollama. Além disso, a cada mensagem há uma **busca no banco antes da chamada**: `ProcessChatMessage#selectContextBooks` escolhe no máximo 8 livros (os que casam com as palavras da pergunta, os já citados na conversa e os candidatos do cliente vindos de `TrainRecommendationModel#selectCandidateBooksForCustomer`, que tira os rejeitados com 👎 e põe na frente as categorias preferidas). O `buildRuntimeSystemPrompt` envia as regras, os dados do cliente e só esses livros como contexto. Quando uma palavra da pergunta aparece no título, no autor ou na categoria de um livro, `buildCatalogSearchNote` manda o nome dele junto da pergunta.
4. **Recusa de pedidos fora de contexto:** mostrar no `buildRuntimeSystemPrompt` o bloco de regras ("Recuse educadamente qualquer assunto fora de livros e leitura", "NUNCA invente livros"). O modelo só recebe livros do catálogo, e a busca do item 3 não encontra nada para um pedido que não é de livro. O servidor não valida o texto da resposta: o método `detectBooksCitedInResponse` apenas procura, no texto, os títulos do catálogo para montar os cards; um livro que não está no catálogo nunca vira card. Digam isso como limitação.

Detalhes do fluxo da IA: `docs/ENTREGA_12_IA_GENERATIVA.md`.

## Conferência final

Use a lista da seção 10 de `ENTREGA_FINAL.md`. Artefatos e onde estão:

| Artefato | Arquivo |
|---|---|
| PPT | `docs/entregas/out/Apresentacao_Livraria_LES.pptx` |
| DVP | `docs/entregas/out/DVP_Livraria_LES.docx` |
| Documento de caso de uso | `docs/entregas/out/UC_Gestao_de_Vendas.docx` |
| Casos de teste | `docs/entregas/out/PlanoTestes_Grupo.docx` |
| Estimativa | `docs/entregas/out/Estimativa_Livraria_LES.xlsx` |
| Código-fonte | o repositório |
| Scripts do banco | `database/create/` e `database/populate/` |
| Instruções de ambiente e deploy | `README.md` |
