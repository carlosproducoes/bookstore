# Entrega 5 — Documento de Visão de Projeto, DVP (12/09/2026)

- **Tipo:** entrega pelo Teams · **Situação no Teams:** Em atraso (sem arquivo de entrega)
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 5; modelo `docs/MATERIAIS DE REFERÊNCIA/DVP.md`; guia `docs/MATERIAIS DE REFERÊNCIA/Guia_Elaboracao_DVP.md`
- **Plano escrito em:** 05/12/2026 · **Executado em:** 05/12/2026

## Exigências do enunciado

O modelo preenchido, com todas as seções baseadas no projeto real:

1. Necessidades de negócio, objetivo do projeto e escopo preliminar do sistema.
2. Requisitos funcionais e não funcionais de alto nível (e regras de negócio).
3. Premissas e partes interessadas reais, ou simuladas no contexto da disciplina.
4. Diagrama de representação arquitetural feito pela equipe, com restrições e objetivos arquiteturais.
5. Diagrama de caso de uso geral e descrição dos casos de uso arquiteturalmente significativos.
6. Diagramas de camadas e pacotes (visão lógica) da estrutura real, com as camadas de apresentação, negócio e persistência e a realização de um caso de uso.
7. Visão de implantação, visão de implementação e visão de dados (DER ou modelo físico).
8. Tamanho e performance, qualidade.
9. Cronograma macro com os marcos reais da disciplina.
10. Seções de abertura do modelo: histórico de versões, página de assinaturas, índice, objetivo, escopo e referências.

**Regra fundamental:** nenhum texto ou diagrama do exemplo do modelo (sistema de biblioteca, Struts, Hibernate, Oracle, partes interessadas fictícias) pode aparecer no documento.

Critérios de avaliação: originalidade, completude, consistência, qualidade dos diagramas e clareza de escrita.

## a) O que já existe

| # | Exigência | Evidência | Situação |
|---|---|---|---|
| — | DVP do projeto | Nenhum DVP no repositório, em nenhuma branch; só o modelo e o guia | Não existe |
| 1, 2 | Escopo e requisitos | `docs/REQUISITOS.md` (37 RF, 39 RN, 15 RNF) e `docs/RASTREABILIDADE.md` | Insumo disponível |
| 4, 6 | Arquitetura real | `AGENTS.md` (stack e Package by Feature) e o código em `src/main/java/br/com/fatecmogidascruzes/bookstore/` | Insumo disponível |
| 7 | Implantação | `docker-compose.yml` (serviços `app` e `mysql`), `Dockerfile`, `.env.example`; Ollama no host e Gemini como alternativa | Insumo disponível |
| 7 | Dados | `docs/DATABASE.dbml` (30 tabelas) e `database/create/` | Insumo disponível |
| 9 | Cronograma | As 13 datas em `docs/LISTA DE ENTREGAS.md` | Insumo disponível |
| — | Gerador de Word | `scripts/docs/gerar_docx.py` (capa, sumário, tabelas, figuras, páginas em paisagem) | Existe |
| — | Gerador de diagramas | `scripts/docs/build.py` compila `fontes/diagramas/*.puml` com PlantUML | Existe, mas **o PlantUML não está instalado** |

Kanban: no retrato da Entrega 5, os cards `[DOC]` do documento de visão estão em Done, mas não há arquivo que corresponda a eles.

## b) Incompleto — plano para finalizar

| Item | O que falta | Como finalizar |
|---|---|---|
| Ferramenta de diagramas | PlantUML e Graphviz não instalados; este Mac também não tem Java. | Ver a pendência 1. Sem isso, o DVP sai com caixas `[PENDENTE: figura ...]` no lugar dos diagramas. |

## c) Não implementado — plano para criar

1. **Diagramas em `docs/entregas/fontes/diagramas/`** (PlantUML, um arquivo por diagrama), todos tirados do código e dos arquivos reais:
   - `arquitetura.puml`: navegador → Spring MVC com Thymeleaf → casos de uso → repositórios JPA → MySQL, mais a integração com a IA;
   - `casos-de-uso.puml`: atores Cliente e Administrador e os casos de uso por grupo do DRS;
   - `pacotes.puml`: os pacotes por funcionalidade que existem em `src/main/java` e as dependências entre eles;
   - `classes-apresentacao.puml`, `classes-negocio.puml`, `classes-persistencia.puml`: as classes reais de um fluxo (venda), uma camada por diagrama;
   - `sequencia-finalizar-compra.puml`: realização do caso de uso mais significativo, do controlador ao banco;
   - `implantacao.puml`: os containers `app` e `mysql`, o Ollama no host e o Gemini externo;
   - `der.puml`: as 30 tabelas do `DATABASE.dbml`, com chaves e relacionamentos.
2. **`docs/entregas/fontes/dvp/DVP.md`** com as seções do modelo, na mesma ordem e com os mesmos títulos, e texto próprio:
   - abertura: histórico de versões, assinaturas, objetivo, escopo e referências;
   - necessidades de negócio, objetivo do projeto, declaração de escopo, produtos a entregar;
   - requisitos: tabelas com ID e nome dos 91 requisitos, copiados do `REQUISITOS.md`;
   - premissas (sem login, só o CRUD de clientes, dados por scripts, banco como fonte da verdade) e partes interessadas (professor, alunos, cliente e administrador como papéis simulados);
   - representação, restrições e objetivos arquiteturais; visão de casos de uso com os significativos descritos; visão lógica por camada; realização do caso de uso; implantação; implementação; dados;
   - tamanho e performance (números medidos no repositório: tabelas, telas, casos de uso; requisito de 1 segundo do DRS), qualidade (cenários Selenium, `make ui-check`);
   - cronograma macro com as 13 entregas e suas datas.
3. **`.claude/skills/gerar-diagramas/SKILL.md`** e **`.claude/skills/gerar-dvp/SKILL.md`**.
4. **`docs/entregas/out/DVP_Livraria_LES.docx`** e os PNGs em `out/diagramas/`, por `make docs`.
5. Conferência final: busca pelos termos do exemplo (biblioteca, Struts, Hibernate, Oracle) no DVP, que deve voltar vazia.

## Pendências que dependem de você

1. **Ferramenta de diagramas (bloqueia os diagramas).** Duas formas:
   - você roda `! brew install plantuml graphviz` (instala também o Java); ou
   - eu uso o PlantUML pelo Docker, que o projeto já usa, sem instalar nada no Mac: o `make docs` baixaria a imagem `plantuml/plantuml` na primeira vez. Recomendo esta, mas só faço com a sua autorização, porque a instalação pelo `brew` foi negada antes.
2. **Página de assinaturas:** quem assina e com qual papel (proponho os dois alunos como responsáveis e o professor como aprovador, com o nome do professor como `[PENDENTE]` até você informar).
3. **Histórico de versões:** proponho uma versão 1.0, com a data real de elaboração (05/12/2026), em vez de datas de setembro.
4. **Partes interessadas:** confirma os papéis simulados acima?

Respondidas em 05/12/2026:

| Pendência | Resposta |
|---|---|
| Ferramenta de diagramas | PlantUML pelo Docker (imagem `plantuml/plantuml`), com a qualidade conferida por imagem |
| Assinaturas | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho como responsáveis; professor Rodrigo Rocha Silva como aprovador |
| Histórico de versões | Versão 1.0 com a data da entrega, 12/09/2026 |
| Partes interessadas | Sem resposta; seguiu a proposta: professor, alunos, e cliente e administrador como papéis simulados |

## Execução (05/12/2026)

- `scripts/docs/build.py`: os diagramas são compilados pelo `plantuml` local ou, se ele não existir, pelo Docker; `scripts/docs/gerar_der.py` gera `der.puml` a partir de `docs/DATABASE.dbml` (30 tabelas, 35 relacionamentos).
- `docs/entregas/fontes/diagramas/`: `_tema.puml` (aparência comum) e nove diagramas: arquitetura, casos de uso, pacotes, classes de apresentação, de negócio e de persistência, sequência de finalizar compra, implantação e DER. As setas do diagrama de pacotes são os imports reais entre os pacotes de `src/main/java`.
- `docs/entregas/fontes/dvp/DVP.md`: todas as seções do modelo, na mesma ordem. Único título diferente: "Diagrama de Casos de Uso Geral", no lugar de "Diagrama de Caso de Manter Dados de Atributos", que é o nome do exemplo do modelo.
- Requisitos: 37 funcionais, 16 não funcionais e 39 regras de negócio, copiados do `REQUISITOS.md` por código, nome e grupo. O código RNF0044 aparece duas vezes no DRS, com nomes diferentes, e foi mantido assim.
- O texto não usa a palavra "Hibernate" (o projeto usa Spring Data JPA) para a busca por termos do exemplo continuar vazia.
- Skills `gerar-diagramas` e `gerar-dvp` criadas.
- Ajustes pedidos na revisão: as referências citam os documentos por título, versão, data e autor, sem caminho do repositório; o índice fica dentro da seção "Índice" (comando `<!-- sumario -->` em `gerar_docx.py`), sem o "Sumário" separado depois da capa.
- Saída: `docs/entregas/out/DVP_Livraria_LES.docx` (9 figuras, 15 tabelas) e `docs/entregas/out/diagramas/*.png`.

Conferido: `make docs` e `make docs-check` sem erro; títulos comparados com o modelo por script; busca por termos do exemplo vazia; diagramas e a capa do Word vistos por imagem. **Não conferido:** as demais páginas do Word (este Mac não tem Word); abra o arquivo, atualize o sumário (F9) e confira as quebras de página.

## Verificação

- `make docs` gera os PNGs e o `.docx` sem erro; `make docs-check` passa (IDs de requisitos existentes, nenhum marcador do modelo).
- Checklist seção a seção contra o `DVP.md` do professor: todos os títulos presentes e na ordem.
- Nenhum termo do exemplo no documento.
- DER com as 30 tabelas; pacotes do diagrama iguais aos de `src/main/java`; implantação igual ao `docker-compose.yml`.
- Conferência visual dos diagramas e da primeira página do Word; revisão independente do documento contra o enunciado.
