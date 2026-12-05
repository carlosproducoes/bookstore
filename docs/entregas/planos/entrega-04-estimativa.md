# Entrega 4 — Estimativa (05/09/2026)

- **Tipo:** entrega pelo Teams · **Situação no Teams:** Em atraso (sem arquivo de entrega)
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 4, e o modelo `docs/MATERIAIS DE REFERÊNCIA/ESTIMATIVA.csv`
- **Plano escrito em:** 05/12/2026 · **Executado em:** 05/12/2026

## Exigências do enunciado

1. Estimar **todas** as atividades previstas para a conclusão do projeto, seguindo o modelo anexo.
2. Para cada atividade, três valores em horas: Otimista, Realista e Pessimista.
3. Marcar com X uma das três colunas de certeza: `:(`, `:|` ou `:)`.
4. Alta granularidade: atividades pequenas e concretas, em vez de módulos inteiros.
5. Referências do guia (não são regras rígidas): Realista entre 1 e 8 horas na maioria das atividades; Pessimista até 3 vezes o Otimista; Pessimista entre 1,5 e 2 vezes o Realista; Otimista entre 0,5 e 1 vez o Realista.
6. Estrutura do modelo: grupos (Planejamento e Documentação, Banco de Dados, Backend, Frontend, Deploy e Integração), colunas `ID, Atividade, Otimista, Realista, Pessimista, :(, :|, :), Descrição` e uma linha de total.

Dependência da entrega final: o PPT deve trazer um slide com o resumo da estimativa.

## a) O que já existe

| # | Exigência | Evidência | Situação |
|---|---|---|---|
| 1 | Lista de atividades | `docs/kanban.md`, retrato da Entrega 12: 379 cards granulares, com etiqueta de tipo (132 BACK, 64 DB, 56 DOC, 46 TEST, 28 FRONT, 27 PROTÓTIPO, 11 ARQ, 10 PLAN, 5 INFRA) | Existe, sem horas |
| 2, 3 | Horas e certeza | Nenhum arquivo de estimativa preenchido no repositório; só o modelo do professor, com o exemplo | Não existe |
| 6 | Gerador da planilha | `scripts/docs/gerar_xlsx.py`: lê `fontes/estimativa/ESTIMATIVA.csv`, calcula PERT, subtotais e total por fórmula e destaca linhas fora das referências | Existe, mas com a certeza em uma coluna só |

## b) Incompleto — plano para finalizar

| Item | O que falta | Como finalizar |
|---|---|---|
| Colunas de certeza | O modelo tem três colunas (`:(`, `:|`, `:)`) marcadas com X; o gerador produz uma coluna "Certeza". | Ajustar `gerar_xlsx.py` para gerar as três colunas com X, como no modelo. O CSV continua com uma coluna só. |
| Limite de 1 a 8 horas | O gerador destaca Realista abaixo de 1 hora, mas criar uma tabela simples leva menos que isso. | Destacar só Realista acima de 8 horas e Pessimista acima de 3 vezes o Otimista. |

## c) Não implementado — plano para criar

1. **`docs/entregas/fontes/estimativa/ESTIMATIVA.csv`** — uma atividade por card do Kanban (379 linhas), para a estimativa e o quadro falarem das mesmas tarefas. Grupos do modelo, mais um de testes:

   | Grupo | Cards |
   |---|---|
   | Planejamento e Documentação | PLAN, ARQ e DOC |
   | Banco de Dados | DB |
   | Backend | BACK |
   | Frontend | PROTÓTIPO e FRONT |
   | Testes Automatizados | TEST |
   | Deploy e Integração | INFRA |

2. **Horas e certeza** — eu proponho os três valores e a certeza de cada linha por regra, e você revisa:
   - valor Realista pelo tipo e pelo verbo do card (por exemplo: criar ou popular uma tabela simples, 0,5 h; entidade ou repositório, 0,5 a 1 h; caso de uso com regra de negócio, 2 a 4 h; tela, 2 a 4 h; cenário automatizado, 1,5 a 2 h; seção de documento, 1 a 2 h);
   - Otimista = metade do Realista e Pessimista = 1,5 vez o Realista, como no exemplo do modelo; Pessimista de 2 vezes onde a certeza é baixa;
   - certeza `:(` para IA generativa, ajuste fino do modelo e gráfico; `:|` para regras de pagamento, estoque, trocas e automação de testes; `:)` para CRUD, tabelas, telas simples e documentos.
3. **`.claude/skills/gerar-estimativa/SKILL.md`** — regras do enunciado e da planilha.
4. **`docs/entregas/out/Estimativa_Livraria_LES.xlsx`** — gerado por `make docs`, com a aba "Estimativa" e a aba "Resumo" (horas por grupo e por nível de certeza).

## Pendências que dependem de você

Você mandou seguir sem responder item a item, então apliquei as três recomendações:

| Pendência | Aplicado |
|---|---|
| Horas | Proposta por regra, conforme o tipo de tarefa. **Não é medição: revise antes de entregar.** |
| Granularidade | Uma linha por card do Kanban (379) |
| Coluna Descrição | Em branco, exceto nas 20 linhas de baixa certeza, que descrevem o risco |

## Execução (05/12/2026)

- `scripts/docs/gerar_xlsx.py`: três colunas de certeza marcadas com X, como no modelo; destaque só para Realista acima de 8 h e P/O acima de 3; aba Resumo com horas por grupo e por certeza; horas com duas casas decimais.
- `docs/entregas/fontes/estimativa/ESTIMATIVA.csv` criado com 379 atividades em 6 grupos. Os cards de tela do protótipo ganharam o sufixo "(protótipo)", porque 2 deles tinham o mesmo texto de um card de front-end.
- Totais propostos: Otimista 311,25 h, Realista 602,5 h, Pessimista 923,75 h, PERT 607,5 h. Certeza: 20 baixas, 146 médias e 213 altas.
- Skill `.claude/skills/gerar-estimativa/SKILL.md` criada, com a regra usada para propor as horas.
- `docs/entregas/out/Estimativa_Livraria_LES.xlsx` gerado. Conferido por leitura do arquivo: 379 linhas, uma certeza por linha, nenhum Realista acima de 8 h, nenhum P/O acima de 3, atividades iguais aos cards do retrato final. A primeira página foi vista por imagem; as fórmulas aparecem zeradas na pré-visualização do macOS e só calculam no Excel.

## Verificação

- `make docs` gera o `.xlsx` sem erro e `make docs-check` passa.
- Total e subtotais são fórmulas; a aba Resumo bate com a soma das linhas.
- Nenhuma linha com Realista acima de 8 horas nem Pessimista acima de 3 vezes o Otimista; toda linha tem exatamente uma certeza marcada.
- As 379 atividades do CSV são os 379 cards do retrato da Entrega 12 do `kanban.md`, sem faltar nem sobrar.
- Conferência visual da planilha (cabeçalho, grupos, cores de certeza).
