# Entrega 3 — PPT atualizado (25/08/2026)

- **Tipo:** entrega pelo Teams · **Situação no Teams:** Em atraso (sem arquivo de entrega)
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, linhas 63 a 72
- **Plano escrito em:** 05/12/2026 · **Executado em:** 05/12/2026

## Exigências do enunciado

O PPT atualizado deve ter:

1. Slide com a data de entrega.
2. Objetivo da entrega.
3. Slide com o Kanban atualizado.
4. Slides com os protótipos de tela apresentados.

## a) O que já existe

| # | Exigência | Evidência | Situação |
|---|---|---|---|
| — | Deck cumulativo | `docs/entregas/fontes/slides/roteiro.md` com a capa e a seção da Entrega 1; `make docs` gera o deck completo e o histórico em `out/slides-por-entrega/` | Existe, sem a seção da Entrega 3 |
| 1 | Data de entrega | `docs/LISTA DE ENTREGAS.md`: 25 de agosto de 2026 | Informação disponível |
| 2 | Objetivo | Enunciado da Entrega 2 (protótipo das funcionalidades de cliente e administrador) | Informação disponível |
| 3 | Kanban | `docs/kanban.md`, seção "Entrega 3": 3 cards em To do, 4 em In progress e 38 em Done (To do regenerado em 05/12/2026 para mostrar só a entrega seguinte) | Informação disponível, em texto |
| 4 | Telas do protótipo | 14 capturas em `docs/entregas/fontes/slides/img/entrega-02-*.png` e o protótipo em `prototipo/` | Existe |

Código: esta entrega não tem código.

## b) Incompleto — plano para finalizar

Nada parcialmente feito: os insumos existem, mas nenhum slide da Entrega 3 foi escrito.

## c) Não implementado — plano para criar

Acrescentar ao `roteiro.md` a seção **"Entrega 3 — Protótipo funcional"**, com a data na subcapa. Slides previstos:

1. **Objetivo da entrega** — o que foi apresentado: protótipo navegável em HTML, Tailwind CSS e jQuery, com dados simulados no navegador, cobrindo as funcionalidades de cliente e de administrador do enunciado da Entrega 2.
2. **Kanban em 25/08/2026** — os três totais (To do 3, In progress 4, Done 38) e o conteúdo de cada coluna resumido. Os 38 cards de Done não cabem legíveis em um slide.
3. **Telas do cliente** — catálogo, chatbot, carrinho, checkout, pedido, troca e cupons, duas capturas por slide com legenda.
4. **Telas do administrador** — cadastro de cliente, listagem, detalhes do cliente, pedido, trocas e dashboard, duas por slide.
5. ~~Status no protótipo~~ — retirado na revisão: o enunciado não pede.

Depois: `make docs`, que atualiza o deck completo e cria `out/slides-por-entrega/Apresentacao_Entrega_03.pptx`. Se duas capturas por slide ficarem pequenas, ajusto `scripts/docs/gerar_pptx.py` ou passo para uma por slide.

## Pendências que dependem de você

Respondidas em 05/12/2026:

| Pendência | Resposta |
|---|---|
| Título da seção | "Protótipo funcional" |
| Kanban | O `kanban.md` foi regenerado no padrão "Done acumulado; In progress e To do só da entrega seguinte" (`make docs-kanban`). Só a Entrega 3 exige slide de Kanban; a entrega final não pede. |

## Execução (05/12/2026)

- `scripts/docs/gerar_kanban.py` e o alvo `make docs-kanban` criados; `docs/kanban.md` regenerado (12 retratos, Done e In progress inalterados, nenhuma inconsistência encontrada).
- Seção "Entrega 3 — Protótipo funcional" no `roteiro.md`, com 13 slides: subcapa, objetivo, quatro slides de Kanban ("Kanban 1/4" a "Kanban 4/4") e sete slides de telas (duas capturas cada).
- Gerados `out/Apresentacao_Livraria_LES.pptx` e `out/slides-por-entrega/Apresentacao_Entrega_03.pptx` (17 slides cada, por enquanto iguais).
- O slide do Kanban deixou de ser tabela: `<!-- kanban: 3 -->` desenha o quadro a partir do `kanban.md` (três colunas, cards com etiqueta colorida, Done com os 7 mais recentes e "+ 31 cards concluídos antes"). Não depende de print do Trello. Cores das etiquetas em `scripts/docs/tema.py`.
- Ajustes pedidos na revisão: o slide do Kanban ficou sem data e sem legenda; o slide "Status no protótipo" saiu, porque o enunciado não pede (a tabela está no plano da Entrega 2); e o quadro passou a listar todos os cards de To do e In progress e, no Done, os 28 concluídos depois da Entrega 1 (27 do protótipo, da Entrega 2, e 1 dos slides), em quatro slides de até 8 cards por coluna. Os 10 cards da Entrega 1 aparecem como "+ 10 cards de entregas anteriores" no último.
- Conferidos por imagem: objetivo, Kanban, um slide de telas e a tabela de status.

## Verificação

- `make docs` e `make docs-check` sem erro.
- `Apresentacao_Entrega_03.pptx` tem a capa, a seção da Entrega 1 e a da Entrega 3; `Apresentacao_Entrega_01.pptx` continua igual.
- Conferência visual de cada slide novo: capturas nítidas, legendas legíveis, tabela sem transbordar.
- Os totais do Kanban no slide batem com a seção "Entrega 3" do `docs/kanban.md`.
