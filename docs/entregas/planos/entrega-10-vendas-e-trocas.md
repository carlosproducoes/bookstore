# Entrega 10 — UC Gerenciar Vendas Eletrônicas (20/10/2026)

- **Tipo:** apresentação presencial, por testes automatizados
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 10
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

Caso de uso de venda de ponta a ponta: carrinho com bloqueio e expiração, compra e pagamento, status do pedido pelo sistema e pelo administrador, troca com cupom e reentrada no estoque. Roteiro mínimo de 11 cenários, por teste automatizado. Recusa de troca e estorno ficam fora do escopo. Não pede PPT.

O enunciado usa numeração de requisitos deslocada em relação ao `REQUISITOS.md`. Os cenários e os documentos usam a do `REQUISITOS.md`:

| No enunciado | No `REQUISITOS.md` esse ID é | ID usado |
|---|---|---|
| RF0037 (finalizar) | Uso de cupom | RF0038 |
| RF0038 e RF0039 (despachar e entregar) | Finalizar e despachar | RF0039 e RF0040 |
| RF0040 a RF0044 (troca) | Entrega e troca | RF0041 a RF0045 |
| RNF0045 (retirar item do carrinho) | Legenda do gráfico | RN0045 |
| RNF0046 (notificação de troca) | Interatividade do gráfico | RN0046 |

## a) O que já existe

| Exigência | Evidência | Situação |
|---|---|---|
| Venda, status e troca | `order/usecases/CreateOrder`, `UpdateOrderStatus`, `RequestExchange`, `ManageExchange`; `admin/orders/index.html`, `customer-orders.html` | Implementado |
| Bloqueio e expiração no carrinho | `AddBookToCart`, `GetCart`, `Cart#getExpiredItems` | Parcial: a expiração só ocorre quando o cliente abre o carrinho ou o pagamento |
| Cenários antigos | `tests_presentation/test_roteiro_11_cenarios.py` (arquivo único, fora do padrão) | Substituídos pelos de `tests/` |

## b) Incompleto — o que foi apurado

Ficam registrados:

| Item | O que foi encontrado | Como foi apurado |
|---|---|---|
| RF0038 | EM PROCESSAMENTO só existe dentro da transação; a tela mostra APROVADA ou REPROVADA | Executado |
| RN0036 | Corrigido: o bloqueio de cupom desnecessário não depende mais da ordem (ver plano da Entrega 8) | Cenário 08 da Entrega 8 |
| RN0041 | Na troca de um só item, o pedido inteiro passa a EM TROCA. O DRS só exige isso na troca da compra toda | Executado (cenário 09) |
| RF0044 | Desmarcar "retornar ao estoque" não tem efeito: o item sempre volta | Leitura do código |
| RN0046 | A notificação é um aviso derivado do status, visível em "Meus pedidos"; nada é gravado | Leitura do código |
| RN0032 | Revalidação do estoque na finalização: existe no código, sem cenário | Leitura do código |
| RNF0011 e RNF0012 | Sem cenário nesta entrega | Leitura do código |

## c) Não implementado — o que foi criado

Os 11 cenários do roteiro mínimo, em `tests/entrega-10-vendas-e-trocas/`, um arquivo por item do roteiro.

| # | Cenário | Requisitos |
|---|---|---|
| 01 | Compra aprovada com um cartão | RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038 |
| 02 | Dois cartões e mínimo de R$ 10,00 | RF0036, RN0034, RN0038 |
| 03 | Cupom promocional e cartão abaixo de R$ 10,00 | RF0037, RN0033, RN0035 |
| 04 | Cupom de troca maior que a compra | RF0037, RN0036 |
| 05 | Compra reprovada sem baixa de estoque | RF0053, RN0028, RN0037, RN0038 |
| 06 | Expiração do bloqueio no carrinho | RN0044, RN0045, RNF0042 |
| 07 | Fluxo do administrador até ENTREGUE | RF0039, RF0040, RN0039, RN0040 |
| 08 | Troca bloqueada em pedido não entregue | RN0043 |
| 09 | Troca de um item e da compra inteira | RF0041, RN0041, RN0043 |
| 10 | Fluxo completo da troca | RF0041 a RF0045, RF0054, RN0041, RN0042, RN0046 |
| 11 | Uso do cupom de troca em nova compra | RF0037, RF0045 |

`tests_presentation/` e os alvos `make cenario-N` continuam no repositório como versão antiga; não foram apagados.

## Efeitos dos cenários no banco

- Cada execução consome de 1 a 4 unidades do estoque dos livros 1 a 12 (cerca de 45 a 50 unidades cada na carga).
- Ficam no cliente CLI001: pedidos novos, cupons de troco e duas trocas paradas em EM TROCA por execução do cenário 09.
- Os cenários dependem da carga: CLI001 com dois cartões e o endereço "Trabalho" em SP; cupons BEMVINDO10 e PROMO25.
- Antes de gravar o vídeo: `make db:reset`.

## Verificação

- Execução em 05/12/2026 (Chrome headless, `tests/menu.py all 10`): **os 11 cenários passaram** (reexecutados depois da correção da RN0036), incluindo a conferência do estoque antes e depois da compra (01, 05) e da troca (10).
- `make vendas-all` roda os 11; no `make test`, a tecla `E` chega à Entrega 10.
- Não foi executado com o navegador visível.
