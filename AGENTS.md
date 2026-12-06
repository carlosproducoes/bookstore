# AGENTS.md

## Visão Geral

Esse projeto é o trabalho para a matéria de Laboratório de Engenharia de Software.

## Stack

* **Linguagem**: Java 17
* **Framework Backend**: Spring Boot (Spring WebMVC, Spring Data JPA, Spring Security Crypto)
* **Frontend**: Thymeleaf, HTML5, CSS e JS (manipulação de máscaras e DOM básico)
* **Banco de Dados**: MySQL 8.4 via Docker
* **Ferramenta de Build**: Maven
* **Testes Automatizados (E2E Visual)**: Python 3 + Selenium WebDriver (executados localmente via `.venv`)

## Requisitos

Todos os requisitos necessários para o desenvolvimento se encontra em [REQUISITOS.md](docs/REQUISITOS.md) e o roteiro de cada entrega em [LISTA DE ENTREGAS.md](docs/LISTA%20DE%20ENTREGAS.md), leia para ter o contexto do projeto inteiro.

## Banco de dados

O banco de dados utilizado é o MySQL 8.4.

A estrutura do banco de dados se encontra em [DATABASE.dbml](docs/DATABASE.dbml).

A pasta [database/create/](database/create/) contém os scripts de criação das tabelas.

A pasta [database/populate/](database/populate/) contém os scripts de população das tabelas.

Os nomes dos arquivos dos scripts devem seguir esse formato:

```text
000_create_name_table.sql
000_populate_name_table.sql
```

Os nomes das tabelas devem seguir essas regras:
- deve estar no plural
- deve estar no inglês
- deve seguir uma sequência de dependência. Exemplo: customers, customer_addresses, etc...
- para tabelas pivot, o nome deve ser os dois nomes das tabelas no singular, em ordem alfabética. Exemplo: `books`, `categories` => `book_category`
- para nome de foreing key, deve seguir o padrão `fk_tabela_chave`. Exemplo: `customer_addresses.customer_id` => `fk_customer_addresses_customer_id`.
    - Quando o nome ultrapassar a quantidade de caracteres permitidos, abrevie o nome da tabela. Exemplo: `order_payment_transaction_item_statuses.order_payment_transaction_item_id` => `fk_order_payment_transaction_item_statuses_order_payment_transaction_item_id`

### Banco como fonte da verdade

O banco respeita o [REQUISITOS.md](docs/REQUISITOS.md) e as **entidades seguem o banco**, nunca o contrário.

1. Ordem de toda mudança de dados: `REQUISITOS.md` → `docs/DATABASE.dbml` → `database/create/` → `database/populate/` → entidade JPA.
2. `spring.jpa.hibernate.ddl-auto=validate`: o Hibernate não cria nem altera colunas. Se o app não subir com erro de schema, corrija a entidade ou crie o script — nunca volte para `update`.
3. A propriedade da entidade tem o **nome da coluna em camelCase** (`birth_date` → `birthDate`, `is_active` → `isActive`, `zip_code` → `zipCode`, `password` → `password`). É proibido `@Column(name = "...")` para dar outro nome à coluna; `name` só para escapar palavra reservada (`year`, `key`). Booleanos `is_x` viram `isX` com `getIsX()`/`setIsX()`.
4. Valores de domínio (tipo, gênero, categoria de algo) são `enum` Java com `@Enumerated(EnumType.STRING)`:
   - **o código do enum é sempre em inglês e em MAIÚSCULAS** (`FEMALE`, `MOBILE`, `HOUSE`, `STREET`, `DELIVERY`);
   - o rótulo pode ser em português, em `getLabel()`, e é o único texto mostrado na tela;
   - a tela nunca grava o rótulo; os códigos válidos ficam na nota da coluna no `DATABASE.dbml` e são os mesmos do seed.
   - Exceção: status definidos no DRS (`EM PROCESSAMENTO`, `APROVADA`...) continuam com o nome exato do documento.
5. CPF, CEP, DDD, telefone e número de cartão são gravados **só com dígitos**; a tela formata com `@fmt`.
6. Seeds (`database/populate/`) devem cumprir as regras de negócio (ex.: todo cliente com endereço residencial, de entrega e de cobrança). Linhas novas entram no fim do arquivo para não mudar ids referenciados por outros scripts.

## Regras

Algumas das regras que esse sistema deve seguir:
1. Não conter **LOGIN**.
2. Somente o CRUD de **clientes** deve ser implementado, para os outros módulos os dados serão cadastrados via scripts (regra 5).
3. Mesmo sem ter a implementação do CRUD, todas as tabelas do sistema deve existir.
4. Toda tabela do banco de dados deve possuir um script de criação na pasta database/.
5. Toda tabela do banco de dados deve possuir um script de população na pasta database/.

## Arquitetura

A organização de pastas seguirá o **Package by Feature** (Agrupamento por Funcionalidade). Em vez de separar tecnicamente por pastas como `controllers`, `services` e `repositories`, nós separamos pelo **domínio do negócio**.

**Exemplo da Estrutura:**
```text
src/main/java/br/com/fatecmogidascruzes/bookstore/
├── core/                         # Configurações globais e infraestrutura
│   ├── config/                   # Configurações do Spring (ex: WebConfig)
│   ├── exceptions/               # Tratamento global de erros (@ControllerAdvice, NotFoundException)
│   ├── web/                      # Helpers de view: @fmt (ViewFormat), @covers (BookCoverStyle)
│   └── audit/                    # Entidade e lógica de log de auditoria (RNF0012)
├── customer/                       # Módulo de Clientes (Customer) (onde 90% do código ficará)
│   ├── controllers/              # CustomerController (recebe rotas)
│   ├── usecases/                 # Casos de Uso (Substitui os "Services" genéricos)
│   │   ├── CreateCustomerUseCase.java
│   │   ├── UpdateCustomerUseCase.java
│   │   └── InactivateCustomerUseCase.java
│   ├── repositories/             # CustomerRepository, AddressRepository
│   ├── entities/                 # Customer, CustomerAddress, CustomerCard
│   └── dtos/                     # Objetos de transferência de dados (Forms do Thymeleaf)
└── home/                         # Módulos genéricos (ex: HomeController)
```

## Interface (UI/UX)

Toda tela nova ou alterada segue [UI_GUIDELINES.md](docs/UI_GUIDELINES.md). A referência visual é `/styleguide` e a verificação é `make ui-check`.

Regras obrigatórias:
1. Toda página usa `<head th:replace="~{fragments/layout :: head('Título')}">`, `<header th:replace="~{fragments/layout :: header(active='...')}">` e `<main class="page">`. **Proibido** `<head>` ou `<header>` próprio e `<script src="https://...">`; tudo é servido localmente (`static/vendor/`).
2. Botões, campos, alertas, badges, tabelas, títulos, estados vazios e capas **só** pelas classes (`.btn-primary`, `.field`, `.card`...) e pelos fragmentos de `fragments/ui.html`, `fragments/address-fields.html` e `fragments/card-fields.html`. Não copie markup de outra tela: chame o fragmento.
3. Todo campo tem `<label>` visível e erro junto ao campo (`ui :: field` / `ui :: fieldError`).
4. Mensagens ao usuário só por `success`, `error`, `warning` e `info`, exibidas por `ui :: flash`.
5. Status com os nomes exatos do DRS, via `ui :: statusBadge`. Valores via `${@fmt.brl(v)}`, `${@fmt.cpf(v)}`, `${@fmt.data(d)}`.
6. Sem códigos RF/RN/RNF no texto das telas.
7. Ações destrutivas usam `data-confirm` (dois cliques). **Proibido** `confirm()`, `alert()` e `prompt()`. Erros de `fetch` usam `App.notifyHttpError` / `App.notifyNetworkError`.
8. Ferramentas de demonstração ficam dentro de `ui :: simulacao`.
9. Um `id` existente nunca é renomeado (testes Selenium); ids novos em kebab-case.
10. Erros: o use case lança `NotFoundException` (recurso inexistente → 404) ou `IllegalArgumentException` (regra de negócio → mensagem na tela). Nenhuma tela monta a própria página de erro; `templates/error.html` é a única.
11. Componente novo entra em `fragments/ui.html`, ganha seção no `/styleguide` e linha em `docs/UI_GUIDELINES.md`.

## Documentação das entregas

Slides, estimativa, DVP, caso de uso e plano de testes ficam em [docs/entregas/](docs/entregas/).

1. **Markdown/CSV/PlantUML é a fonte; o arquivo Office é build.** Edite sempre em `docs/entregas/fontes/` e rode `make docs`; nunca edite à mão um arquivo de `docs/entregas/out/`.
2. Antes de mexer em uma entrega, leia (ou crie) o plano dela em `docs/entregas/planos/entrega-NN-tema.md`: exigências do enunciado, o que já existe, o que está incompleto e o que falta criar.
3. [docs/RASTREABILIDADE.md](docs/RASTREABILIDADE.md) é a única fonte da situação de cada requisito (Implementado / Parcial / Não implementado). Checklist do PPT, DVP e Plano de Testes copiam dela; mudou o código, atualize a tabela primeiro.
4. Fatos saem do repositório. O que depende de decisão do grupo fica como `[PENDENTE: ...]`; nenhum requisito fora do `REQUISITOS.md` é citado. `make docs-check` confere isso.
5. A aparência dos documentos é definida só em `scripts/docs/tema.py`; os geradores (`gerar_docx.py`, `gerar_pptx.py`, `gerar_xlsx.py`) ficam em `scripts/docs/`.
6. Trechos entre `<!-- gerado:NOME -->` e `<!-- /gerado:NOME -->` (fichas e matriz do Plano de Testes; checklist e cenários dos slides finais) são reescritos por `make docs` a partir de `tests/` e de `docs/RASTREABILIDADE.md`: nunca edite dentro deles.

## Testes Automatizados (Selenium para Apresentação)

Os testes automatizados deste projeto têm como objetivo **apresentar os cenários funcionando ao vivo na tela (navegador)** para o professor durante as entregas da disciplina.

### Regras Obrigatórias para Testes

1. **Somente Testes Visuais no Navegador (Python + Selenium)**:
   - **NÃO** crie testes de backend sem interface (ex.: JUnit / `MockMvc` em `src/test/`).
   - Todos os testes devem usar **Python 3 + Selenium** dentro da pasta `tests/`.
   - **NÃO** crie scripts temporários de correção ou debug soltos na raiz do projeto (ex.: `fix_*.py`, `debug_*.py`).
2. **Organização por Entrega (conforme numeração de [LISTA DE ENTREGAS.md](docs/LISTA%20DE%20ENTREGAS.md)) e 1 Arquivo por Cenário**:
   - A pasta `tests/` deve conter subpastas separadas para cada entrega prática usando o **número oficial da entrega na lista de entregas** + o tema:
     - `tests/entrega-6-crud-clientes/` *(Atividade 6 - Apresentação CRUD completo)*
     - `tests/entrega-8-criacao-pedido/` *(Atividade 8 - Apresentação da Implementação: Criação de Pedido)*
     - `tests/entrega-10-vendas-e-trocas/` *(Atividade 10 - Implementação do UC Gerenciar Vendas Eletrônicas)*
     - `tests/entrega-11-analise-vendas/` *(Atividade 11 - Análise de Vendas: Gráfico de Linhas por Categoria)*
     - `tests/entrega-12-chatbot-recomendacao/` *(Atividade 12 - Chatbot de Recomendação com IA Generativa)*
   - `tests_presentation/` é a versão antiga, em arquivo único, dos cenários da Entrega 10; os cenários válidos são os de `tests/`.
   - A Entrega 2 não tem cenários automatizados: o protótipo estático fica em `prototipo/` e foi substituído pelo sistema real.
   - Dentro da pasta de cada entrega, **cada cenário do roteiro deve ter seu próprio arquivo `.py` individual**, nomeado como `cenario-XX-descricao-curta.py` (nunca agrupe vários cenários dentro de um único arquivo monolítico).
3. **Padrão de Código Legível ("Receita de Bolo" em Português)**:
   - Toda lógica técnica do Selenium (`By.ID`, `By.XPATH`, `execute_script`, `scrollIntoView`, `Select`, `time.sleep`) deve ficar encapsulada no arquivo central [tests/base.py](tests/base.py), expondo funções de alto nível em **português claro**.
   - **Destaque Visual de Foco com Limpeza Automática (`destacar_elemento`)**:
     - Em [tests/base.py](tests/base.py), sempre que o robô interage com um elemento ou valida um resultado na tela, `destacar_elemento()` primeiro **remove todas as classes de foco existentes na página** (`document.querySelectorAll('.robo-foco-acao, .robo-foco-validacao')`), rola suavemente até o elemento atual e aplica uma das classes CSS:
       - `.robo-foco-acao` (borda azul `#2563eb`): usada em cliques e preenchimento de campos.
       - `.robo-foco-validacao` (borda verde `#16a34a`): usada ao focar no gráfico ou em elementos de resultado validados.
4. **Estrutura Interna de Todo Arquivo `cenario-XX-...py`**:
   - **Bloco 1 — `⚙️ CONFIGURAÇÕES DO CENÁRIO` no topo**: Todas as variáveis de entrada (datas, IDs, valores, textos) e resultados esperados devem ficar em constantes no topo do arquivo, para que o aluno consiga alterá-las em segundos durante a apresentação caso o professor peça.
   - **Bloco 2 — Função `rodar(driver)`**: Sequência curta e autoexplicativa de chamadas em português vindas de `tests/base.py` (`titulo_cenario`, `passo`, `abrir_pagina`, `clicar_id`, `concluir_cenario`, etc.).
   - **Bloco 3 — Execução direta**: `if __name__ == "__main__": executar_cenario(rodar)` no final do arquivo.
5. **Central Interativa de Apresentação ([tests/menu.py](tests/menu.py) / `make test`)**:
   - O comando `make test` (ou `make apresentar`) inicia o [tests/menu.py](tests/menu.py).
   - Ele abre o navegador Chrome **uma única vez** e o mantém aberto entre as execuções (a tela final de cada cenário permanece aberta para o professor inspecionar).
   - Os arquivos de cenário são carregados dinamicamente via `importlib.util.spec_from_file_location` a cada execução (**Hot-Reload**), permitindo editar variáveis no VS Code e rodar o cenário novamente no menu sem fechar o navegador.

**Estrutura da Pasta `tests/`:**
```text
tests/
├── base.py                                                  # Funções em português + foco visual (.robo-foco-acao / .robo-foco-validacao)
├── menu.py                                                  # Menu interativo (make test) com navegador persistente e Hot-Reload
├── README.md                                                # Guia rápido de uso e comandos para apresentação
├── entrega-6-crud-clientes/                                 # Cenários da Entrega 6 (CRUD de clientes): cenario-01 a cenario-13
├── entrega-8-criacao-pedido/                                # Cenários da Entrega 8 (criação de pedido): cenario-01 a cenario-08
├── entrega-10-vendas-e-trocas/                              # Cenários da Entrega 10 (vendas e trocas): cenario-01 a cenario-11
└── entrega-11-analise-vendas/                               # Cenários da Entrega 11 (Análise de Vendas / Gráfico)
    ├── cenario-01-consulta-uma-categoria-periodo.py
    ├── cenario-02-comparacao-multiplas-categorias.py
    ├── cenario-03-validacao-grafico-linhas-reais-mes.py
    ├── cenario-04-alteracao-datas-atualiza-grafico.py
    ├── cenario-05-status-diferente-entregue-ignorado.py
    ├── cenario-06-novo-pedido-entregue-reflete-grafico.py
    ├── cenario-07-controle-acesso-admin-vs-cliente.py
    └── cenario-08-tempo-resposta-menor-1-segundo.py
```
