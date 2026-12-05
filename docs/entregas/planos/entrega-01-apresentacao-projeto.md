# Entrega 1 — Apresentação de Projeto (18/08/2026)

- **Tipo:** entrega pelo Teams · **Situação no Teams:** Concluída (`PRIMEIRA ENTREGA.pptx`)
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, linhas 5 a 22
- **Plano escrito em:** 03/12/2026 · **Executado em:** 04/12/2026

## Exigências do enunciado

Um PPT com a estrutura abaixo (linhas 14 a 22):

1. **Slide 1:** título do projeto e nome dos alunos.
2. **Slide 2:** tema e explicação (escopo do e-commerce, que tipos de produto vende).
3. **Slide 3:** tecnologias a serem utilizadas, cobrindo seis itens:
   - a) front-end;
   - b) back-end;
   - c) IA para a recomendação de produtos;
   - d) ferramenta de IA para o desenvolvimento;
   - e) ferramenta de automação de testes funcionais;
   - f) SGBD.

Dependência da entrega final (`ENTREGA_FINAL.md`, seção 3): o bloco "Tecnologias planejadas e utilizadas" compara, lado a lado, o que foi planejado **nesta** entrega com o que foi usado de fato. O slide 3 é, portanto, a origem da coluna "Planejado no início".

## a) O que já existe

| Exigência | Evidência | Situação |
|---|---|---|
| PPT entregue | A lista de entregas registra `PRIMEIRA ENTREGA.pptx` como entregue e concluída. **O arquivo não está no repositório** (nenhum `.pptx` em nenhuma branch). | Entregue, mas sem cópia versionada |
| 1. Título e alunos | Nome usado no sistema: "Livraria LES" (`src/main/resources/templates/fragments/layout.html`, `<title>`). Alunos: Carlos Gonçalves e Luiz Felipe (nome do arquivo da Entrega 7 na lista de entregas). | Informação disponível |
| 2. Tema e escopo | `docs/REQUISITOS.md` (e-commerce de livros) e cards concluídos no kanban da Entrega 1: "Definir tema e nome do e-commerce de livros", "Definir escopo preliminar do sistema". | Informação disponível |
| 3. Tecnologias planejadas | O kanban da Entrega 1 registra as decisões como concluídas ("Escolher linguagem e framework do backend", "motor de templates e tecnologias do frontend", "SGBD", "solução de IA generativa", "ferramentas para testes automatizados"), **mas não diz quais foram as escolhas**. | Só o registro de que a decisão foi tomada |
| Tecnologias utilizadas de fato | `AGENTS.md` (seção Stack), `pom.xml`, `docker-compose.yml`, `.env.example`, `tests/base.py`. | Disponível (serve à comparação da entrega final) |

Código: esta entrega não tem código.

## b) Incompleto — plano para finalizar

| Item | O que falta | Como finalizar |
|---|---|---|
| Cópia do PPT entregue | O `.pptx` original não está versionado. | Recriar os 3 slides como a primeira seção do deck cumulativo, em `docs/entregas/fontes/slides/roteiro.md`, com a identidade visual nova. Se você tiver o arquivo original, copie-o para `docs/MATERIAIS DE REFERÊNCIA/originais/` para eu transcrever o conteúdo exato. |
| Slide 3 — tecnologias planejadas | Não há registro, no repositório, do que foi declarado em agosto. | Preencher os seis itens com o que você informar (ver Pendências). O que não for informado fica como `[PENDENTE: ...]` no roteiro; não vou deduzir o planejado a partir do que foi usado. |

## c) Não implementado — plano para criar

1. **`docs/entregas/fontes/slides/roteiro.md`** — criar o deck cumulativo, com o cabeçalho (título, subtítulo, alunos, data) que gera a capa e a seção "Entrega 1 — Apresentação do projeto":
   - *Título e equipe*: nome do projeto, alunos, disciplina.
   - *Tema e escopo*: o que a loja vende (livros físicos), os dois perfis (cliente e administrador) e as funcionalidades principais, tiradas dos grupos do DRS: cadastro de clientes, carrinho e compra com cartões e cupons, acompanhamento e troca, análise de vendas e chatbot de recomendação.
   - *Tecnologias a serem utilizadas*: tabela com os seis itens do enunciado.
2. **`.claude/skills/gerar-slides/SKILL.md`** — skill do projeto com as regras do deck: uma seção por entrega (data, objetivo, Kanban, telas), fatos vindos do repositório, capturas em `fontes/slides/img/`, checklist do `ENTREGA_FINAL.md` seção 3 e o comando `make docs`.
3. **`docs/entregas/out/Apresentacao_Livraria_LES.pptx`** — gerado por `make docs`.

## Pendências que dependem de você

Respondidas em 04/12/2026:

| Pendência | Resposta |
|---|---|
| Tecnologias planejadas em agosto | Java, Spring, HTML, CSS e JS, Thymeleaf, jQuery, Tailwind CSS, MySQL, Gemini e Selenium |
| Ferramenta de IA para o desenvolvimento | Gemini, pelo Antigravity; o Gemini foi planejado para a recomendação e para o desenvolvimento (informado em 05/12/2026) |
| Nome completo dos alunos | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho |
| Nome do projeto na capa | Livraria LES |
| PPT original | Não usado: o deck é uma versão nova, sem referência ao original |

## Execução (04/12/2026)

- Criado `docs/entregas/fontes/slides/roteiro.md`: a capa (título e alunos) é o slide 1 do enunciado; a seção "Entrega 1" tem os slides *Tema e escopo* e *Tecnologias a serem utilizadas*. O slide *Projeto e equipe* foi removido em 05/12/2026 por repetir a capa.
- Criada a skill `.claude/skills/gerar-slides/SKILL.md`.
- Gerado `docs/entregas/out/Apresentacao_Livraria_LES.pptx` (4 slides: capa, abertura da seção e os 2 de conteúdo) e o histórico `docs/entregas/out/slides-por-entrega/Apresentacao_Entrega_01.pptx`.
- `make docs` e `make docs-check` sem erro; os slides foram conferidos por imagem (QuickLook), sem texto transbordando.

## Verificação

- `make docs` gera o `.pptx` sem erro e `make docs-check` passa.
- A capa e a seção da Entrega 1 cobrem os 3 slides exigidos, e o slide de tecnologias cobre os seis itens (a–f).
- Conferência visual dos slides gerados (capa, texto sem transbordar, tabela legível).
- Nenhuma tecnologia "planejada" aparece sem ter sido informada pelo grupo.
