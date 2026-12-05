# Entrega 6 — Apresentação do CRUD completo de clientes (22/09/2026)

- **Tipo:** apresentação presencial, com PPT atualizado · **Situação no Teams:** Em atraso
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 6
- **Plano escrito em:** 05/12/2026

## Exigências do enunciado

1. CRUD completo de cliente: cadastrar, consultar, alterar e inativar/excluir, conforme os RFs e RNs do grupo Cadastro de Clientes.
2. Para cada operação, mostrar os RFs atendidos, as RNs aplicadas (com a distinção entre inativar e excluir) e os RNFs relevantes (formato dos dados, mensagens de erro).
3. Tudo demonstrado por **testes automatizados de interface**; demonstração manual não é aceita. Os testes cobrem os fluxos principais e as principais validações.
4. A equipe indica qual RF/RN cada teste valida.
5. PPT atualizado.

## a) O que já existe

| # | Exigência | Evidência | Situação |
|---|---|---|---|
| 1 | Cadastrar (RF0021) | `CreateCustomer`, `admin/customers/new.html` | Implementado |
| 1 | Alterar (RF0022) e só a senha (RF0028) | `UpdateCustomer`, `ChangeCustomerPassword` | Implementado |
| 1 | Inativar (RF0023) | `InactivateCustomer`, botão em `admin/customers/details.html` | Implementado (sem reativação) |
| 1 | Excluir | `DeleteCustomer`, rota `POST /admin/customers/{id}/delete` | Implementado |
| 1 | Consultar com filtros (RF0024) e transações (RF0025) | `FindCustomers`, `admin/customers/index.html` e `details.html` | Implementado |
| 1 | Endereços (RF0026, RNF0034) e cartões (RF0027) | `AddressController`, `CardController` | Implementado |
| 2 | RN0021 a RN0026 | Validações em `CreateCustomer`, `CreateCustomerAddress`, `CreateCustomerCard` | Implementado |
| 2 | RNF0031, RNF0032, RNF0033, RNF0035 | Senha forte, confirmação, hash e código único | Implementado |
| 3 | Biblioteca de teste | `tests/base.py` e `tests/menu.py` (padrão da Entrega 11) | Existe, sem funções de cliente |

## b) Incompleto — plano para finalizar

| Item | O que falta | Como finalizar |
|---|---|---|
| RN0027 Ranking de cliente | A coluna existe e aparece na tela, mas nada calcula o valor (fica 0). | Não implementar agora: registrar como Parcial no slide e na entrega final. |
| RNF0012 Log de transação | O cadastro de clientes não grava auditoria; só pedidos e trocas gravam. | Não implementar agora: registrar como Parcial. Implementar exigiria mexer em 12 casos de uso no dia da entrega final. |
| Testes antigos | A branch `feat/tests` tem `tests/test_client_crud.py` (pytest) e um teste JUnit, fora do padrão do `AGENTS.md`. | Não trazer para a `main`. Servem só de referência para os cenários novos. |

## c) Não implementado — plano para criar

1. **Funções de cliente em `tests/base.py`**: `abrir_lista_clientes`, `preencher_campo_id`, `selecionar_opcao_id`, `enviar_formulario_id`, `obter_mensagem_flash`, `obter_erro_do_campo`, `confirmar_acao_id` (dois cliques do `data-confirm`).
2. **`tests/entrega-6-crud-clientes/`**, um arquivo por cenário, cada um com os RFs/RNs que valida no título:

   | Cenário | Valida |
   |---|---|
   | 01 cadastrar cliente com sucesso | RF0021, RN0021, RN0022, RN0026, RNF0035 |
   | 02 cadastro com dados obrigatórios faltando | RN0026 |
   | 03 senha fraca e confirmação diferente | RNF0031, RNF0032 |
   | 04 CPF duplicado | RN0026 |
   | 05 consultar com filtros combinados | RF0024 |
   | 06 alterar dados cadastrais | RF0022 |
   | 07 alterar só a senha | RF0028 |
   | 08 adicionar endereço de entrega | RF0026, RN0023, RNF0034 |
   | 09 não permitir excluir o único endereço de cobrança | RN0021 |
   | 10 adicionar cartão e definir preferencial | RF0027, RN0024, RN0025 |
   | 11 inativar cliente (continua na consulta, como INATIVO) | RF0023 |
   | 12 excluir cliente (some da consulta) | distinção entre inativar e excluir |
   | 13 consultar transações do cliente | RF0025 |

   Rodo cada cenário contra o sistema real (Docker). Cenário que falhar por defeito do sistema fica registrado no plano, sem maquiar o teste.
3. **`tests/menu.py`**: incluir a pasta da Entrega 6 no menu.
4. **Slides — seção "Entrega 6 — CRUD de clientes"**: tabela "operação × RFs/RNs/RNFs", tabela "cenário × o que valida" e capturas das telas reais (tiradas por mim, em Chrome headless).

## Pendências que dependem de você

1. **O sistema precisa estar no ar** para eu escrever e rodar os cenários: `! make up` (Docker). Se já estiver rodando, sigo direto.
2. **Excluir cliente com pedidos:** se o banco recusar a exclusão por chave estrangeira, o cenário 12 usa um cliente recém-criado, sem pedidos. Confirma?
3. **Prazo:** são 13 cenários novos e a entrega final vence hoje às 23:59. Se preferir, reduzo para os 7 essenciais (01, 03, 05, 06, 08, 11, 12) e sigo para as Entregas 7 a 13.

## Verificação

- Cada cenário roda sozinho (`python tests/entrega-6-crud-clientes/cenario-XX-...py`) e pelo `make test`.
- A tabela de cenários do slide é igual à lista de arquivos da pasta.
- `make docs` e `make docs-check` sem erro; `docs/RASTREABILIDADE.md` com a coluna de teste preenchida para os requisitos cobertos.
