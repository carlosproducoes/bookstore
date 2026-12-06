---
name: gerar-slides
description: Cria ou atualiza o deck cumulativo das entregas (docs/entregas/fontes/slides/roteiro.md) e gera o .pptx. Use ao adicionar a seção de uma entrega, corrigir um slide ou montar a apresentação da entrega final.
---

# Deck cumulativo das entregas

O deck é um só e cresce a cada entrega. A fonte é `docs/entregas/fontes/slides/roteiro.md`; os `.pptx` em `docs/entregas/out/` são gerados e nunca editados à mão.

`make docs` gera dois resultados a partir do mesmo roteiro:

- `out/Apresentacao_Livraria_LES.pptx`: o deck completo, usado na entrega final.
- `out/slides-por-entrega/Apresentacao_Entrega_NN.pptx`: o histórico. O arquivo da entrega N tem a capa e as seções da Entrega 1 até a N. Só entregas com seção `# Entrega N` no roteiro ganham arquivo.

A capa (título e nomes dos alunos) é o slide 1 exigido pela Entrega 1; não repita os nomes em outro slide.

## Antes de escrever

1. Leia o plano da entrega em `docs/entregas/planos/entrega-NN-tema.md`. Se não existir, crie-o primeiro (regra do `AGENTS.md`).
2. Leia o enunciado da entrega em `docs/LISTA DE ENTREGAS.md` e, para a entrega final, a seção 3 de `docs/MATERIAIS DE REFERÊNCIA/ENTREGA_FINAL.md`.

## Formato do roteiro

| Marcação | Resultado |
|---|---|
| Cabeçalho `---` com `titulo`, `subtitulo`, `autores`, `data` | Slide de capa |
| `# Entrega N — Título` | Slide de abertura da seção; o parágrafo logo abaixo vira subtítulo (use a data da entrega) |
| `## Título` | Slide de conteúdo: parágrafos, listas, tabelas e imagens |
| `![legenda](img/arquivo.png)` | Captura de tela; uma imagem com texto fica lado a lado |
| `<!-- fonte: 18 -->` | Tamanho da fonte da próxima tabela |
| `<!-- kanban: 3 -->` | Desenha o quadro Kanban do retrato "Entrega 3" de `docs/kanban.md`, sozinho no slide. To do e In progress listam tudo; Done lista o que foi concluído depois da entrega anterior com seção no deck, e o resto vira "+ N cards de entregas anteriores" no último slide. Até 8 cards por coluna; passando disso, o quadro continua em mais slides com o título "Kanban x/y" |
| `Notas: texto` | Roteiro de fala; fica só no Markdown, não vai para o `.pptx` |

Tabelas longas são divididas sozinhas em slides de continuação. Imagem que não existe vira uma caixa `[PENDENTE: captura ...]`.

## Conteúdo de cada seção de entrega

1. Abertura com número, título e data da entrega.
2. Objetivo da entrega, em uma ou duas frases tiradas do enunciado.
3. Kanban da entrega, só quando o enunciado pede (hoje, só a Entrega 3): um slide de título "Kanban" só com `<!-- kanban: N -->`, sem data nem legenda (a data está na subcapa); o quadro é desenhado a partir do retrato `## Entrega N` de `docs/kanban.md`. Não use print de ferramenta externa. O To do do retrato é gerado por `make docs-kanban`; não o edite à mão.
4. Telas ou artefatos entregues, com capturas em `docs/entregas/fontes/slides/img/` (nome `entrega-NN-descricao.png`). As capturas são tiradas por `scripts/docs/capturar_telas.py <conjunto>` (Chrome headless); tela nova entra na lista do conjunto, não é tirada à mão.

A seção da Entrega 1 guarda as tecnologias **planejadas** em agosto. Não a atualize com o que foi usado: ela é a origem da coluna "Planejado" na comparação da entrega final.

## Regras

- Fatos saem do repositório. O que depende do grupo fica como `[PENDENTE: ...]`.
- Situação de requisito vem só de `docs/RASTREABILIDADE.md`; nenhum requisito fora de `docs/REQUISITOS.md`.
- Só liste cenário automatizado cujo arquivo exista em `tests/`.
- Aparência só em `scripts/docs/tema.py`; não formate no roteiro.
- Só entra slide que o enunciado da entrega pede; explicações extras ficam no plano da entrega.
- Um slide, uma ideia: até 6 itens de lista; tabela com mais de 4 colunas pede `<!-- fonte: N -->` menor.

## Gerar e conferir

```bash
make docs        # gera o deck completo e o histórico em out/slides-por-entrega/
make docs-check  # IDs de requisitos, marcadores de modelo e cenários citados
```

Confira cada slide novo por imagem antes de dar por pronto (texto sem transbordar, tabela legível, capturas nítidas). Neste Mac não há Office: `qlmanage -t -s 1100 -o <pasta> <arquivo.pptx>` mostra só o primeiro slide, então reordene uma cópia do arquivo para ver os demais. Abra o arquivo final no PowerPoint antes de enviar.

## Entrega final: trechos gerados

Na seção "Entrega 13", o checklist de requisitos e a lista de cenários ficam entre marcadores `<!-- gerado:NOME -->` ... `<!-- /gerado:NOME -->` e são reescritos por `scripts/docs/gerar_final.py` a cada `make docs`:

- `checklist-resumo`, `checklist-RF`, `checklist-RNF`, `checklist-RN`: de `docs/RASTREABILIDADE.md` (mudou a situação de um requisito, mude lá);
- `cenarios` e `cenarios-total`: dos arquivos `tests/entrega-*/cenario-*.py` (título, descrição e requisitos do cabeçalho).

Não edite dentro dos marcadores. O marcador de abertura fica no fim do slide anterior, porque o trecho gerado pode criar slides novos.

## Seções das entregas apresentadas por teste (6, 8, 10, 11 e 12)

Cada uma tem: objetivo da entrega (escrito à mão), Kanban completo (`<!-- kanban: N -->`, paginado como "Kanban x/y"), regras de negócio, estrutura dos testes, comprovação dos testes e uma tela do sistema.

Três trechos são gerados por `scripts/docs/gerar_final.py` a cada `make docs`; não edite dentro deles:

- `<!-- gerado:regras-N -->`: regras de negócio citadas nos cenários da entrega, com nome, situação e descrição de `docs/RASTREABILIDADE.md`.
- `<!-- gerado:estrutura-N -->`: pasta e arquivos de `tests/entrega-N-.../`.
- `<!-- gerado:comprovacao-N -->`: resultado de cada cenário, de `docs/entregas/fontes/plano-de-testes/RESULTADOS.csv`.

As telas vêm de `scripts/docs/capturar_telas.py` (conjuntos `pedido`, `vendas`, `analise` e `chat`), com o sistema no ar.
