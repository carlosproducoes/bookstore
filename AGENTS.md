# AGENTS.md

## Visão Geral

Esse projeto é o trabalho para a matéria de Laboratório de Engenharia de Software.

## Stack

* **Linguagem**: Java 17
* **Framework Backend**: Spring Boot (Spring WebMVC, Spring Data JPA, Spring Security Crypto)
* **Frontend**: Thymeleaf, HTML5, CSS e JS (manipulação de máscaras e DOM básico)
* **Banco de Dados**: MySQL 8.4 via Docker
* **Ferramenta de Build**: Maven

## Requisitos

Todos os requisitos necessários para o desenvolvimento se encontra em [REQUISITOS.md](docs/REQUISITOS.md), leia para ter o contexto do projeto inteiro.

## Banco de dados

O banco de dados utilizado é o MySQL 8.4.

A estrutura do banco de dados se encontra em [DATABASE.dbml](docs/DATABASE.dbml).

A pasta [database](database/) contém os scripts de criação e população das tabelas.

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