---
titulo: Livraria LES
subtitulo: E-commerce de livros com recomendação por inteligência artificial
autores: Carlos Gonçalves da Silva Neto · Luiz Felipe Pierre de Carvalho
data: 2º semestre de 2026
---

# Entrega 1 — Apresentação do projeto

18 de agosto de 2026 · Tema e escopo, tecnologias a serem utilizadas

## Tema e escopo

**Tema:** loja virtual que vende livros físicos, com entrega no endereço do cliente.

**Quem usa:** o cliente, que compra e acompanha os pedidos, e o administrador, que gerencia vendas, trocas e estoque.

**O que o sistema faz**

- Cadastro de clientes, com endereços de entrega e de cobrança e cartões de crédito
- Carrinho e compra com um ou mais cartões, cupons promocionais e cupons de troca
- Acompanhamento do pedido, da aprovação do pagamento até a entrega
- Solicitação de troca, com geração de cupom e retorno do item ao estoque
- Análise do histórico de vendas por categoria, em gráfico de linhas
- Recomendação de livros por um chatbot com IA generativa

Notas: O escopo segue os grupos do documento de requisitos: cadastro de clientes, vendas eletrônicas, controle de estoque, análise e recomendação com IA. O cadastro de livros não tem tela; os dados entram por scripts de banco.

## Tecnologias a serem utilizadas

<!-- fonte: 18 -->
| Item | Tecnologia planejada |
|---|---|
| Front-end | HTML, CSS e JavaScript · Thymeleaf · jQuery · Tailwind CSS |
| Back-end | Java · Spring |
| IA para recomendação de produtos | Gemini |
| Ferramenta de IA para o desenvolvimento | Gemini (Antigravity) |
| Automação de testes funcionais | Selenium |
| SGBD | MySQL |

Notas: Esta tabela é o planejamento de agosto e é a origem da coluna "Planejado" na comparação da entrega final. Não atualizar com o que foi usado de fato.

# Entrega 3 — Protótipo funcional

25 de agosto de 2026 · Objetivo, Kanban atualizado e telas do protótipo apresentado

## Objetivo da entrega

Apresentar o **protótipo navegável** do e-commerce, antes de qualquer código de back-end, para validar as telas e os fluxos com o professor.

- **Cliente:** cadastro e alteração de dados, carrinho, compra com cupons e mais de um cartão, endereço de entrega, pedidos, troca, cupons e chatbot
- **Administrador:** consulta de clientes e pedidos, alteração de status de pedidos e trocas, gráfico de análise de vendas
- **Como foi feito:** HTML, Tailwind CSS e jQuery, sem back-end; os dados são simulados e ficam guardados no navegador

Notas: O protótipo está na pasta prototipo/ do repositório. O chatbot devolve uma resposta fixa; a IA só entra na Entrega 12.

## Kanban

<!-- kanban: 3 -->

Notas: O quadro é desenhado a partir do retrato "Entrega 3" de docs/kanban.md. Done: tema, escopo e tecnologias (9 cards), slides das duas apresentações (2) e o protótipo (27).

## Protótipo: entrada e catálogo

![Seleção de perfil: cliente ou administrador](img/entrega-02-01-selecao-de-perfil.png)
![Catálogo com filtros de busca](img/entrega-02-02-catalogo.png)

## Protótipo: chatbot e carrinho

![Assistente de livros com recomendação simulada](img/entrega-02-03-chatbot.png)
![Carrinho com reserva temporária dos itens](img/entrega-02-04-carrinho.png)

## Protótipo: checkout e pedido

![Checkout: endereço, cupons e cartões](img/entrega-02-05-checkout.png)
![Pedido do cliente: linha do tempo, cancelamento e troca](img/entrega-02-06-pedido-do-cliente.png)

## Protótipo: troca e cupons

![Solicitação de troca e fluxo de status](img/entrega-02-07-troca.png)
![Cupons de troca e promocionais do cliente](img/entrega-02-08-cupons.png)

## Protótipo: clientes (administrador)

![Cadastro de cliente](img/entrega-02-09-cadastro-de-cliente.png)
![Consulta de clientes com filtros](img/entrega-02-10-clientes.png)

## Protótipo: cliente e pedido (administrador)

![Detalhes do cliente, com a ação de inativar](img/entrega-02-11-detalhes-do-cliente.png)
![Pedido: alteração de status](img/entrega-02-12-pedido-adm.png)

## Protótipo: trocas e análise (administrador)

![Trocas: autorizar, negar e confirmar recebimento](img/entrega-02-13-trocas-adm.png)
![Histórico de vendas por categoria](img/entrega-02-14-dashboard.png)
