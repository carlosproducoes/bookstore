---
name: gerar-plano-de-testes
description: Cria ou atualiza o Plano de Testes (docs/entregas/fontes/plano-de-testes/PLANO.md) e gera o .docx. Use ao criar, renomear ou remover um cenário de tests/, ao registrar o resultado de uma execução ou ao mudar estratégia, ambiente, riscos ou cronograma de testes.
---

# Gerar o Plano de Testes

Fonte: `docs/entregas/fontes/plano-de-testes/PLANO.md`. Saída: `docs/entregas/out/PlanoTestes_Grupo.docx`, por `make docs`.

## O que é escrito à mão e o que é gerado

- **À mão:** tudo fora dos marcadores `<!-- gerado:NOME -->` ... `<!-- /gerado:NOME -->` (introdução, estratégia, ambiente, critérios, cronograma, riscos, defeitos, entregáveis).
- **Gerado** por `scripts/docs/gerar_plano_testes.py`, a partir de `tests/entrega-*/cenario-*.py`: itens a testar, resumo, uma ficha por caso de teste, matriz de rastreabilidade e requisitos sem caso. Nunca edite dentro dos marcadores: mude o cenário e rode `make docs`.

Cada cenário vira um caso de teste (CT001, CT002...). O gerador lê do arquivo:

| Campo da ficha | De onde vem |
|---|---|
| Título | `titulo_cenario("CENÁRIO NN: ...")` |
| Objetivo | texto do cabeçalho (docstring) |
| Requisitos | linha `Requisitos:` do cabeçalho (só IDs que existem no DRS) |
| Dados de teste | constantes do bloco `⚙️ CONFIGURAÇÕES DO CENÁRIO` |
| Passos e resultado esperado | chamadas `passo("N. ...")`; um passo que começa com "Validando" vira o resultado esperado do passo anterior |

Por isso, ao escrever um cenário: comece cada passo de ação com um verbo no gerúndio ("Abrindo...", "Preenchendo...") e cada passo de conferência com "Validando ...".

## Regras

1. Pasta nova de cenários entra em `FUNCIONALIDADES`, no gerador, com a funcionalidade, o caso de uso e a prioridade.
2. Resultado de execução: uma linha por cenário em `RESULTADOS.csv` (`pasta;arquivo;resultado;data;observacao`). Só registre o que foi executado de fato; sem linha, a ficha diz "Não executado nesta revisão".
3. Defeito encontrado entra na tabela 11.2, com o caso de teste.
4. Nenhum requisito fora do DRS; `make docs-check` confere.

## Conferência

`make docs` e `make docs-check` sem erro; todo requisito da seção 2 aparece na matriz.
