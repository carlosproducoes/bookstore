# Entrega 11 — Análise de Vendas: gráfico de linhas por categoria (10/11/2026)

- **Tipo:** apresentação online, por testes automatizados
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 11
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

Consulta por período e por categorias (RF0055), gráfico de linhas com valor em reais por mês (RNF0043), acesso só do administrador, só compras ENTREGUE, resposta em até 1 segundo (RNF0011), e os 8 cenários do roteiro por teste automatizado. Não pede PPT.

## a) O que já existe

| Exigência | Evidência | Situação |
|---|---|---|
| Tela e consulta | `analytics/` (controller, `AnalyzeSalesHistory`), `admin/analytics/sales.html`, `static/js/sales-analytics.js` (Chart.js 4.6) | Implementado |
| 8 cenários do roteiro | `tests/entrega-11-analise-vendas/cenario-01` a `cenario-08` | Existem, no padrão do `AGENTS.md` |
| Massa de dados | Carga com vendas de várias categorias e status, de janeiro a outubro de 2026 | Existe |

**Execução em 05/12/2026 (Chrome headless): os 8 cenários passaram.**

## b) Incompleto — o que foi ajustado

| Item | Ajuste |
|---|---|
| A entrega final pede o gráfico de 10/11/2025 a 15/03/2026, e a carga não tinha vendas em novembro e dezembro de 2025 | Seis pedidos ENTREGUE acrescentados no fim de `database/populate/023`, `026` e `027` (clientes 4, 5 e 6; quatro categorias). Os cenários desta entrega usam 2026 e não mudam. As mesmas linhas foram inseridas no banco em uso, para não exigir reset |

Ficam registrados, sem alteração de código: RN0072 (o mínimo de 1 mês de período não é barrado) e RF0058 (exportação, que o enunciado deixou fora do escopo).

## c) Não implementado

Nada exigido por esta entrega.

## Verificação

- `make analise-all` roda os 8 cenários.
- Consulta de 10/11/2025 a 15/03/2026 no banco: vendas ENTREGUE em 11/2025, 12/2025, 01/2026, 02/2026 e 03/2026.
- **Carga ampliada em 07/12/2026:** 45 pedidos ENTREGUE acrescentados no fim de `023_populate_orders_table.sql`, `026_populate_order_items_table.sql` e `027_populate_order_payments_table.sql` (pedidos 35 a 79, clientes 3 a 7). O período passou de 11 para 56 pedidos, com as 8 categorias em todos os meses. Conferido no banco: itens + frete = total = pagamento, endereço e cartão do próprio cliente, preço igual ao preço de venda do livro.
- As vendas novas de janeiro a março mudaram os totais conferidos: constantes recalculadas nos cenários 01, 02, 04 e 06 (junho não mudou). 8 de 8 aprovados em 07/12/2026.
- Conferido na tela (Chrome headless, 05/12/2026): o gráfico de 10/11/2025 a 15/03/2026 mostra os meses 11/2025 a 03/2026, 8 linhas (uma por categoria) e respondeu em 15 ms.
