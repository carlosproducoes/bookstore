---
name: gerar-estimativa
description: Cria ou atualiza a estimativa de esforço em três pontos (docs/entregas/fontes/estimativa/ESTIMATIVA.csv) e gera a planilha .xlsx. Use ao incluir, dividir ou reestimar atividades, ou ao montar o resumo da estimativa para os slides.
---

# Estimativa de esforço (Entrega 4)

A fonte é `docs/entregas/fontes/estimativa/ESTIMATIVA.csv`; a planilha `docs/entregas/out/Estimativa_Livraria_LES.xlsx` é gerada por `make docs` e nunca editada à mão. O plano da entrega está em `docs/entregas/planos/entrega-04-estimativa.md`.

## Formato do CSV

Colunas: `ID,Atividade,Otimista,Realista,Pessimista,Certeza,Descrição`.

- Linha com `Realista` vazio é o nome de um grupo. Grupos: Planejamento e Documentação, Banco de Dados, Backend, Frontend, Testes Automatizados, Deploy e Integração.
- Horas com ponto decimal (`0.5`). `Certeza` é `:(` (baixa), `:|` (média) ou `:)` (alta); na planilha vira um X em uma das três colunas, como no modelo do professor.
- PERT `(O + 4R + P) / 6`, razão P/O, subtotais, total e a aba Resumo são fórmulas geradas; não entram no CSV.

## Regras do enunciado

- Estimar **todas** as atividades do projeto, com alta granularidade: uma atividade por card do retrato final de `docs/kanban.md`. Card novo no Kanban, linha nova no CSV.
- Realista até 8 h; passou disso, divida a atividade. Pessimista até 3 vezes o Otimista.
- Pessimista entre 1,5 e 2 vezes o Realista; Otimista entre 0,5 e 1 vez o Realista.
- Baixa certeza: o que depende de IA generativa ou de algo externo. Descreva o risco na coluna Descrição.

## Regra usada para propor as horas

As horas do CSV são uma proposta por tipo de tarefa, não uma medição. O grupo pode trocar qualquer valor direto no CSV.

| Tipo de atividade | Realista (h) |
|---|---|
| Criar ou popular tabela; entidade, repositório ou objeto de transferência | 0,5 |
| Caso de uso ou serviço | 3 |
| Controlador e demais regras de back-end | 2 |
| Validação | 1,5 |
| Tela do sistema | 3 |
| Tela do protótipo | 2 |
| Cenário automatizado | 2 |
| Seção de documento | 1,5 |
| Diagrama ou slides | 2 |

Otimista = 0,5 × Realista e Pessimista = 1,5 × Realista. Na baixa certeza, Otimista = 0,75 × Realista e Pessimista = 2 × Realista.

## Gerar e conferir

```bash
make docs        # gera docs/entregas/out/Estimativa_Livraria_LES.xlsx
make docs-check
```

Confira: toda linha com exatamente uma certeza; nenhuma linha destacada em vermelho (Realista acima de 8 h ou P/O acima de 3); as atividades do CSV são os cards do retrato final do Kanban. As fórmulas só mostram valor depois de abrir o arquivo no Excel; o QuickLook mostra zero.
