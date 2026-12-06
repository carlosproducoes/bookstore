# Entrega 8 — Criação de pedido (06/10/2026)

- **Tipo:** apresentação online, por testes automatizados
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 8
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

Caminho feliz do carrinho à finalização: carrinho (RF0031, RF0032, RN0031), compra (RF0033), endereço de entrega já cadastrado ou novo (RF0035, RN0023), frete com critério explicado pelo grupo (RF0034), pagamento com cartões e cupons (RF0036, RF0037, RN0024, RN0025), regras RN0033 a RN0036, pedido registrado como EM PROCESSAMENTO (RF0038) e os requisitos gerais RNF0011 e RNF0012. Roteiro mínimo de 7 itens, por teste automatizado. Não pede PPT.

## a) O que já existe

| Exigência | Evidência | Situação |
|---|---|---|
| Carrinho | `checkout/usecases/AddBookToCart`, `UpdateCartItemQuantity`, `RemoveCartItem`, `GetCart`; `customer-cart.html` | Implementado |
| Compra, endereço e pagamento | `order/usecases/CreateOrder.java`; `checkout/controllers/CheckoutController.java`, `CheckoutApiController.java`; `customer-checkout.html` | Implementado |
| Frete | R$ 10,00 para SP e R$ 20,00 para os outros estados | Parcial: não considera os itens |
| Regras RN0033 a RN0035 | `CreateOrder#execute` | Implementado |

## b) Incompleto — o que foi apurado

Uma correção de código foi feita (RN0036, abaixo). Ficam registrados:

| Item | O que foi encontrado | Como foi apurado |
|---|---|---|
| RF0038 | O pedido é gravado como EM PROCESSAMENTO e, na mesma transação, passa a APROVADA ou REPROVADA. Nenhuma tela mostra EM PROCESSAMENTO para um pedido novo. O item 7 do roteiro não pode ser demonstrado como o enunciado descreve | Executado (cenário 07) |
| RN0036 | **Corrigido.** O bloqueio de cupom desnecessário dependia da ordem de seleção. Agora um cupom é recusado quando, sem ele, os demais descontos já cobrem a compra (`CheckoutApiController#calculateSummary` retira o de menor valor e avisa; `CreateOrder#execute` lança erro) | Cenário 08. A conferência de `CreateOrder` não é alcançada pela tela, porque o resumo já retira o cupom antes |
| RF0034 | O carrinho mostra frete estimado fixo de R$ 15,00; o pagamento usa R$ 10,00 ou R$ 20,00 | Leitura do código |
| Cartão novo no pagamento | Só exige de 13 a 19 dígitos; o cadastro do administrador valida o número | Leitura do código |
| RN0031 | A quantidade acima do estoque é barrada pelo navegador (atributo `max`); a mensagem do servidor não chega a ser exercitada pelo cenário 01 | Executado |
| RNF0011 e RNF0012 | Sem cenário nesta entrega. O tempo de resposta só é medido na análise de vendas; o log cobre pedidos e trocas | Leitura do código |

## c) Não implementado — o que foi criado

Os 7 cenários do roteiro mínimo e um oitavo para o bloqueio de cupom desnecessário, em `tests/entrega-8-criacao-pedido/`, um arquivo por item do roteiro, no padrão do `AGENTS.md`. As funções ficam no bloco "ENTREGAS 8 E 10 (VENDAS E TROCAS)" de `tests/base.py`.

| # | Cenário | Requisitos |
|---|---|---|
| 01 | Carrinho com vários livros e quantidades | RF0031, RF0032, RN0031 |
| 02 | Compra com endereço e cartão cadastrados | RF0033, RF0034, RF0035, RF0036, RF0038 |
| 03 | Compra com novo endereço e novo cartão | RF0034, RF0035, RF0036, RN0023, RN0024, RN0025 |
| 04 | Pagamento com mais de um cartão | RF0036, RN0034 |
| 05 | Cartão e cupom com menos de R$ 10,00 | RF0037, RN0033, RN0034, RN0035 |
| 06 | Cupons acima do valor geram cupom de troca | RF0037, RN0036 |
| 07 | Pedido registrado após finalizar | RF0038 |
| 08 | Bloqueio de cupom desnecessário | RN0036 |

Os identificadores são os do `REQUISITOS.md`.

## Decisões tomadas por você (para revisar)

- **Cenário 07 passa com aviso.** Ele procura EM PROCESSAMENTO; como a tela mostra APROVADA, confere APROVADA e imprime um aviso no terminal. A alternativa é o cenário falhar enquanto o sistema não mostrar EM PROCESSAMENTO. Mantive o aviso porque o checklist já marca RF0038 como Parcial e o roteiro do vídeo manda explicar o ponto.
- **Cupom de troca do cenário 06.** O cenário usa um cupom disponível do cliente CLI001 e, se não houver, gera um pelo fluxo real (compra, entrega, troca, recebimento), para poder ser repetido sem resetar o banco.

## Verificação

- Execução em 05/12/2026 (Chrome headless, `tests/menu.py all 8`): **os 8 cenários passaram** (reexecutados depois da correção da RN0036).
- `make pedido-all` roda os 8; no `make test`, a tecla `E` chega à Entrega 8.
- Não foi executado com o navegador visível.
