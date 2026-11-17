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
│   ├── exceptions/               # Tratamento global de erros (@ControllerAdvice)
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

## Testes Automatizados (Selenium para Apresentação)

Os testes automatizados deste projeto têm como objetivo **apresentar os cenários funcionando ao vivo na tela (navegador)** para o professor durante as entregas da disciplina.

### Regras Obrigatórias para Testes

1. **Somente Testes Visuais no Navegador (Python + Selenium)**:
   - **NÃO** crie testes de backend sem interface (ex.: JUnit / `MockMvc` em `src/test/`).
   - Todos os testes devem usar **Python 3 + Selenium** dentro da pasta `tests/`.
   - **NÃO** crie scripts temporários de correção ou debug soltos na raiz do projeto (ex.: `fix_*.py`, `debug_*.py`).
2. **Organização por Entrega (conforme numeração de [LISTA DE ENTREGAS.md](docs/LISTA%20DE%20ENTREGAS.md)) e 1 Arquivo por Cenário**:
   - A pasta `tests/` deve conter subpastas separadas para cada entrega prática usando o **número oficial da entrega na lista de entregas** + o tema:
     - `tests/entrega-2-prototipo-funcional/` *(Atividade 2 - Apresentação Protótipo Funcional)*
     - `tests/entrega-6-crud-clientes/` *(Atividade 6 - Apresentação CRUD completo)*
     - `tests/entrega-8-criacao-pedido/` *(Atividade 8 - Apresentação da Implementação: Criação de Pedido)*
     - `tests/entrega-10-vendas-e-trocas/` *(Atividade 10 - Implementação do UC Gerenciar Vendas Eletrônicas)*
     - `tests/entrega-11-analise-vendas/` *(Atividade 11 - Análise de Vendas: Gráfico de Linhas por Categoria — já implementada neste padrão; as entregas anteriores ainda serão migradas de `tests_presentation/`)*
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
