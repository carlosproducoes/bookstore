# Entrega 13 — Entrega final (05/12/2026, 23:59)

- **Tipo:** entrega no Teams: vídeo, PPT e pacote de artefatos
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 13, e `docs/MATERIAIS DE REFERÊNCIA/ENTREGA_FINAL.md`
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado e situação

| Item | Onde está | Situação |
|---|---|---|
| Vídeo | Roteiro em `docs/entregas/fontes/video/ROTEIRO.md` | **A gravar por vocês.** O roteiro segue a seção 4 do enunciado |
| PPT | `docs/entregas/out/Apresentacao_Livraria_LES.pptx`, seção "Entrega 13 — Entrega final" | Gerado. Os motivos de jQuery e Deploy devem ser conferidos pelo grupo |
| DVP | `docs/entregas/out/DVP_Livraria_LES.docx` | Gerado na versão 1.1, de 05/12/2026 |
| Documento de caso de uso | `docs/entregas/out/UC_Gestao_de_Vendas.docx` | Gerado |
| Casos de teste | `docs/entregas/out/PlanoTestes_Grupo.docx` (48 casos, cada um com os requisitos) | Gerado. 1 pendência |
| Estimativa | `docs/entregas/out/Estimativa_Livraria_LES.xlsx` | Gerada (horas a revisar, ver plano da Entrega 4) |
| Código-fonte | O repositório | **Falta o commit**: nada depois da Entrega 5 está commitado |
| Banco de dados | `database/create/` e `database/populate/` (30 scripts cada) | Existe; a carga tem as vendas do período do gráfico (11/2025 a 03/2026) |
| Instruções de ambiente e deploy | `README.md` | Reescrito. 1 pendência |

## a) O que já existia

Sistema, scripts do banco, `.env.example` sem chaves, cenários das Entregas 11 e 12, deck até a Entrega 6.

## b) Incompleto — o que foi ajustado

| Item | Ajuste |
|---|---|
| README | Reescrito como passo a passo: versões, `cp .env.example .env`, `make setup`, banco, variáveis e chaves, chatbot (Gemini ou Ollama), testes, publicação com Docker Compose e problemas comuns |
| `requirements.txt` | Incluído `webdriver-manager`, usado pelos testes |
| Carga do gráfico | 56 pedidos ENTREGUE de 10/11/2025 a 15/03/2026, 8 categorias em todos os meses (plano da Entrega 11) |
| Cenários de clientes, pedido e vendas | Criados nas Entregas 6, 8 e 10 |

## c) Não existia — o que foi criado

| Item | Como |
|---|---|
| Seção final do deck | `roteiro.md`: o e-commerce, tecnologias planejadas e utilizadas, checklist (resumo e tabelas de RF, RNF e RN), cenários automatizados e demais entregas |
| Checklist e cenários gerados | `scripts/docs/gerar_final.py` preenche os trechos `<!-- gerado:... -->` a partir de `docs/RASTREABILIDADE.md` e das docstrings de `tests/`. Checklist: 59 Implementado, 25 Parcial, 8 Não implementado (92 linhas; o DRS repete o RNF0044). Cenários: 48, em 5 grupos |
| Roteiro do vídeo | `docs/entregas/fontes/video/ROTEIRO.md`: preparação, as 7 partes, comando do cupom de troca, ponteiros de código para o fluxo de venda, o gráfico e o chat |

## Decisões tomadas por você (para revisar)

- **DVP na versão 1.1, de 05/12/2026** (aprovado por você nesta data): a linha da versão 1.0, de 12/09/2026, foi mantida no histórico; a coluna "Aprovado por" da 1.1 ficou em branco.
- **RN0036 corrigida no código** para o cenário do cupom desnecessário passar de forma honesta (plano da Entrega 8).
- **Motivos na tabela de tecnologias.** Os motivos de jQuery e de Deploy foram escritos por mim a partir do repositório; confiram se são os de vocês. O da IA é o que você informou.
- **Checklist por leitura do código.** Só os requisitos com cenário foram conferidos em execução.

## Pendências que dependem de vocês

| Onde | O quê |
|---|---|
| `PLANO.md` | Divisão de responsáveis; o nome do arquivo usa "Grupo" porque o número do grupo não é conhecido (renomear ao enviar, se o professor informar) |
| `README.md` | Link para baixar o `.gguf` treinado (940 MB, fora do repositório) |
| `ROTEIRO.md` do vídeo | Participação de cada integrante; quinto livro da compra; pedido fora de contexto criado pelo grupo; motivo da escolha do Chart.js; conferir no código onde a resposta do chat é validada contra o catálogo |

## Riscos para o vídeo

1. **Chatbot:** corrigido em 07/12/2026; os 8 cenários passaram em duas execuções seguidas com o banco recriado (plano da Entrega 12). Risco que resta: o Ollama tem limite de 15 s e não há chave do Gemini; com o computador ocupado pela gravação, uma resposta pode estourar o tempo. Os pedidos fora de contexto do enunciado foram recusados pela aplicação, sem card; ensaiar mesmo assim.
2. **EM PROCESSAMENTO** não aparece na tela (RF0038 Parcial). O roteiro manda explicar.
3. **Banco sujo:** os testes de hoje deixaram clientes, pedidos, cupons e trocas. `make db:reset` antes do ensaio e antes da gravação.
4. **Operação manual não ensaiada por mim:** os blocos 3 a 5 do roteiro não foram executados à mão nesta preparação; os mesmos fluxos passaram nos cenários automatizados, exceto três cartões na mesma compra e a compra de 9 itens.

## Verificação

- `make docs` e `make docs-check` sem erro.
- 48 de 48 cenários aprovados em 07/12/2026, com a carga de vendas ampliada e o banco recriado antes de cada entrega (Entrega 12 em duas execuções seguidas).
- Slides de cenários conferidos em imagem (sem texto cortado nos mais longos).
