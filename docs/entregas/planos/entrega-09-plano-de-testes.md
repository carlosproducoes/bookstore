# Entrega 9 — Plano de Testes (17/10/2026)

- **Tipo:** entrega pelo Teams, `.docx` nomeado `PlanoTestes_Grupo[X].docx`
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 9; template `docs/MATERIAIS DE REFERÊNCIA/Template_Plano_de_Testes.md`
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

Template preenchido: itens testados por RF/RN/RNF e itens fora do escopo; estratégia (níveis, ferramentas, técnicas); casos de teste com fluxo principal e cenários de erro; matriz de rastreabilidade; cronograma com PERT e responsáveis; casos a automatizar. Nenhum requisito fora do DRS; sem a ficha de exemplo e sem caixas de orientação.

O enunciado no repositório ainda tem marcadores não preenchidos pelo professor: a lista de funcionalidades do escopo, o número mínimo de casos por funcionalidade (`[N]`) e o número de casos automatizados (`[N]`).

## a) O que já existe

Nada: não havia plano de testes em nenhuma branch. Existiam os cenários automatizados das Entregas 11 e 12 e, agora, os das Entregas 6, 8 e 10.

## c) O que foi criado

- `docs/entregas/fontes/plano-de-testes/PLANO.md`: as 12 seções do template, na ordem. O texto fixo (estratégia, ambiente, critérios, riscos, defeitos) é escrito à mão.
- `scripts/docs/gerar_plano_testes.py`: gera, a partir dos arquivos de `tests/`, os itens a testar, o resumo, uma ficha por caso de teste (requisitos, dados de teste e passos tirados do próprio cenário), a matriz de rastreabilidade e a lista de requisitos sem caso. `make docs` roda o gerador.
- `docs/entregas/fontes/plano-de-testes/RESULTADOS.csv`: resultado da execução de cada caso. Caso sem linha sai como "Não executado nesta revisão".
- Saída: `docs/entregas/out/PlanoTestes_Grupo.docx`.

## Decisões tomadas sem consulta

- **Escopo:** todas as funcionalidades com cenário automatizado. Um caso de teste por cenário, todos marcados como automatizados.
- **Versões:** 1.0 em 17/10/2026 (data da entrega) e 1.1 em 05/12/2026 (casos alinhados aos cenários e resultados de execução), para o documento não registrar resultados com data anterior à execução.
- **Níveis de teste:** só sistema (E2E) e aceitação, porque o `AGENTS.md` proíbe testes sem interface.
- **Cronograma PERT:** a linha de implementação soma o grupo "Testes Automatizados" da planilha de estimativa; as outras linhas são proposta minha, a revisar.

## Pendências que dependem de você

- Número do grupo, para o nome do arquivo (`PlanoTestes_Grupo[X].docx`).
- RA do Carlos e do Luiz (campo "Autor(es)").
- Divisão de responsáveis entre Carlos e Luiz no cronograma.
- Confirmar com o professor o `[N]` mínimo de casos por funcionalidade.

## Verificação

- `make docs` gera o `.docx`; `make docs-check` passa (todos os IDs existem no DRS).
- Todo requisito da seção 2 aparece na matriz com pelo menos um caso.
- **Não conferido:** leitura do Word paginado.
