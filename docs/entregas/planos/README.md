# Planos por entrega

Um plano por entrega da [LISTA DE ENTREGAS](../../LISTA%20DE%20ENTREGAS.md), escrito **antes** de alterar qualquer coisa. Cada plano tem a mesma estrutura: exigências do enunciado, (a) o que já existe, (b) o que está incompleto e como finalizar, (c) o que não existe e como criar, pendências que dependem do grupo e verificação.

Fluxo: escrever o plano → aprovar → executar as seções (b) e (c) → atualizar [RASTREABILIDADE.md](../../RASTREABILIDADE.md) e esta tabela → próxima entrega.

| # | Entrega | Data | Plano | Situação |
|---|---|---|---|---|
| 0 | Fundação (pastas, geradores, rastreabilidade) | — | — | Concluída |
| 1 | PPT de apresentação do projeto | 18/08/2026 | [entrega-01-apresentacao-projeto.md](entrega-01-apresentacao-projeto.md) | Concluída |
| 2 | Protótipo funcional | 25/08/2026 | [entrega-02-prototipo-funcional.md](entrega-02-prototipo-funcional.md) | Concluída |
| 3 | PPT atualizado | 25/08/2026 | [entrega-03-ppt-atualizado.md](entrega-03-ppt-atualizado.md) | Concluída |
| 4 | Estimativa | 05/09/2026 | [entrega-04-estimativa.md](entrega-04-estimativa.md) | Concluída (horas a revisar) |
| 5 | Documento de Visão de Projeto (DVP) | 12/09/2026 | [entrega-05-dvp.md](entrega-05-dvp.md) | Concluída |
| 6 | CRUD completo de clientes | 22/09/2026 | [entrega-06-crud-clientes.md](entrega-06-crud-clientes.md) | Concluída |
| 7 | Especificação de caso de uso: Gestão de Vendas | 29/09/2026 | [entrega-07-caso-de-uso.md](entrega-07-caso-de-uso.md) | Concluída |
| 8 | Criação de pedido | 06/10/2026 | [entrega-08-criacao-pedido.md](entrega-08-criacao-pedido.md) | Concluída (EM PROCESSAMENTO não aparece na tela) |
| 9 | Plano de Testes | 17/10/2026 | [entrega-09-plano-de-testes.md](entrega-09-plano-de-testes.md) | Concluída (falta a divisão de responsáveis) |
| 10 | UC Gerenciar Vendas Eletrônicas | 20/10/2026 | [entrega-10-vendas-e-trocas.md](entrega-10-vendas-e-trocas.md) | Concluída |
| 11 | Análise de vendas (gráfico de linhas) | 10/11/2026 | [entrega-11-analise-vendas.md](entrega-11-analise-vendas.md) | Concluída |
| 12 | Chatbot de recomendação com IA | 23/11/2026 | [entrega-12-chatbot.md](entrega-12-chatbot.md) | Corrigida em 07/12/2026: 8 de 8 cenários passam, com a seleção de livros feita no servidor |
| 13 | Entrega final | 05/12/2026 | [entrega-13-entrega-final.md](entrega-13-entrega-final.md) | Artefatos gerados; falta o vídeo, o commit e as pendências do grupo |

O deck tem seção para as Entregas 1, 3, 6, 8, 10, 11, 12 e 13. As entregas apresentadas por teste (6, 8, 10, 11 e 12) trazem objetivo, Kanban da data, regras de negócio, estrutura e comprovação dos testes; as que entregam outro arquivo (4, 5, 7 e 9) não têm seção.

## Onde fica cada coisa

| Pasta | Conteúdo |
|---|---|
| `docs/entregas/planos/` | Estes planos |
| `docs/entregas/fontes/` | Fontes versionadas: roteiro dos slides, CSV da estimativa, Markdown do DVP, caso de uso e plano de testes, diagramas PlantUML |
| `docs/entregas/out/` | Arquivos gerados por `make docs` (`.pptx`, `.xlsx`, `.docx`, `.png`); não editar à mão |
| `docs/entregas/out/slides-por-entrega/` | Histórico do deck: `Apresentacao_Entrega_NN.pptx` tem as seções da Entrega 1 até a N |
| `scripts/docs/` | Geradores, o tema visual (`tema.py`) e a captura de telas (`capturar_telas.py`) |
| `prototipo/` | Protótipo estático da Entrega 2 (HTML, Tailwind CSS e jQuery) |
