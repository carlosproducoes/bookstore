---
titulo: Plano de Testes
subtitulo: Livraria LES · E-commerce de livros
autores: Carlos Gonçalves da Silva Neto · Luiz Felipe Pierre de Carvalho
versao: 1.2
data: 07/12/2026
---

# Plano de Testes

## Histórico de Versões

| Data | Versão | Descrição | Autor | Revisor |
|---|---|---|---|---|
| 17/10/2026 | 1.0 | Primeira versão do plano | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Rodrigo Rocha Silva |
| 05/12/2026 | 1.1 | Casos de teste alinhados aos cenários automatizados do repositório e registro dos resultados de execução | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Rodrigo Rocha Silva |
| 07/12/2026 | 1.2 | Nova execução dos 48 cenários depois da correção da seleção de livros enviada ao modelo do chatbot e da ampliação da carga de vendas; valores esperados da análise de vendas recalculados | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Rodrigo Rocha Silva |

| Campo | Valor |
|---|---|
| **Cliente** | Disciplina Laboratório de Engenharia de Software, FATEC Mogi das Cruzes |
| **Documento** | Plano de Testes: Livraria LES |
| **Data** | 7 de dezembro de 2026 |
| **Autor(es)** | Carlos Gonçalves da Silva Neto (RA 1840482313037) e Luiz Felipe Pierre de Carvalho (RA 1840482313018) |
| **Documento base** | Documento de Requisitos — E-commerce de Livros, versão 0.7, de 10/08/2026 |

## Página de Assinaturas

| Revisado e Aprovado por: | Data |
|---|---|
| Carlos Gonçalves da Silva Neto | |
| Luiz Felipe Pierre de Carvalho | |
| Rodrigo Rocha Silva (professor) | |

## Índice

<!-- sumario -->

<!-- quebra -->

## 1. Introdução

### 1.1 Objetivo

Este plano define como a Livraria LES é verificada: o que é testado, com quais técnicas e ferramentas, por quem e com qual critério de aprovação. Ele apoia a decisão de apresentar cada incremento ao professor e, ao fim do semestre, a entrega final do projeto.

### 1.2 Escopo

O plano cobre as funcionalidades com interface do sistema: cadastro de clientes, criação de pedido, vendas eletrônicas com troca, análise de vendas e recomendação com IA generativa. Os testes são de sistema, feitos pela interface, no navegador. O detalhe por requisito está nas seções 2 e 3.

<!-- gerado:totais -->
O plano tem **48 casos de teste**, todos automatizados, que cobrem **56 dos 91 requisitos** do DRS.
<!-- /gerado:totais -->

### 1.3 Documentos de referência

| Documento | Versão | Observação |
|---|---|---|
| Documento de Requisitos — E-commerce de Livros (DRS) | 0.7 | Fonte dos requisitos rastreados |
| Especificação de Caso de Uso CDU01 — Gestão de Vendas | 1.0 | Fluxos de carrinho, compra, status e troca |
| Documento de Visão de Projeto da Livraria LES | 1.1 | Arquitetura e escopo |

### 1.4 Definições e siglas

| Termo | Definição |
|---|---|
| RF / RN / RNF | Requisito Funcional / Regra de Negócio / Requisito Não Funcional |
| CT | Caso de Teste |
| E2E | End to End: teste que percorre o fluxo completo pela interface do usuário |
| DRS | Documento de Requisitos de Software |
| Cenário | Arquivo de teste automatizado que executa um caso de teste no navegador |
| Carga inicial | Dados gravados no banco pelos scripts de população |

## 2. Itens a serem testados

<!-- gerado:itens -->
| Funcionalidade | Requisitos (DRS) | Caso de uso | Prioridade |
|---|---|---|---|
| Cadastro de clientes | RF0021, RF0022, RF0023, RF0024, RF0025, RF0026, RF0027, RF0028, RN0021, RN0022, RN0023, RN0024, RN0025, RN0026, RNF0031, RNF0032, RNF0034, RNF0035 | Manter cadastro de cliente | Alta |
| Criação de pedido | RF0031, RF0032, RF0033, RF0034, RF0035, RF0036, RF0037, RF0038, RN0023, RN0024, RN0025, RN0031, RN0033, RN0034, RN0035, RN0036 | CDU01 — Gestão de Vendas | Alta |
| Vendas eletrônicas e trocas | RF0031, RF0033, RF0034, RF0035, RF0036, RF0037, RF0038, RF0039, RF0040, RF0041, RF0042, RF0043, RF0044, RF0045, RF0053, RF0054, RN0028, RN0033, RN0034, RN0035, RN0036, RN0037, RN0038, RN0039, RN0040, RN0041, RN0042, RN0043, RN0044, RN0045, RN0046, RNF0042 | CDU01 — Gestão de Vendas | Alta |
| Análise de vendas | RF0039, RF0055, RN0040, RNF0011, RNF0043 | Analisar histórico de vendas por categoria | Média |
| Recomendação com IA generativa | RNF0044 | Conversar com o chatbot de recomendação | Média |
<!-- /gerado:itens -->

## 3. Itens fora do escopo

| Item | Motivo da exclusão |
|---|---|
| Cadastro de livros, categorias, grupos de precificação e fornecedores | Não têm tela: por definição do projeto, esses dados entram por scripts de carga |
| Entrada em estoque | Não tem tela; o estoque entra pela carga e é movimentado pelas vendas e trocas |
| Login e controle de sessão por senha | Fora do escopo do projeto: o perfil e o cliente em uso são escolhidos na própria interface |
| Operadora de cartão real | O aceite da operadora é simulado |
| Testes de carga e de segurança | Fora do escopo da disciplina; o único requisito de desempenho testado é o tempo de resposta da consulta de análise |

<!-- gerado:lacunas -->
Requisitos do DRS sem caso de teste neste plano (35 de 91): RF0011, RF0012, RF0013, RF0014, RF0015, RF0016, RF0051, RF0052, RF0056, RF0057, RF0058, RN0011, RN0012, RN0013, RN0014, RN0015, RN0016, RN0017, RN0027, RN0032, RN0050, RN0051, RN0061, RN0062, RN0071, RN0072, RN0073, RN0074, RNF0012, RNF0013, RNF0021, RNF0033, RNF0045, RNF0046, RNF0064.
<!-- /gerado:lacunas -->

## 4. Estratégia de testes

### 4.1 Níveis de teste

| Nível | Objetivo | Ferramenta | Responsável |
|---|---|---|---|
| Sistema (E2E) | Verificar os fluxos completos pela interface, com o sistema e o banco reais | Selenium WebDriver com Python 3 | Carlos e Luiz |
| Aceitação | Demonstrar os fluxos ao professor nas apresentações e no vídeo final | Execução dos cenários com o navegador visível e operação manual | Carlos e Luiz |

Os níveis unitário e de integração não são aplicados: por definição do projeto, todos os testes automatizados são visuais, executados no navegador.

### 4.2 Tipos de teste

- **Funcional:** verifica se o sistema faz o que os RF e RN determinam.
- **Regressão:** os cenários já aprovados são executados de novo antes de cada apresentação.
- **Não funcional:** tempo de resposta da consulta de análise de vendas (RNF0011) e apresentação do gráfico (RNF0043).

### 4.3 Técnicas de projeto de casos de teste

| Técnica | Onde foi aplicada |
|---|---|
| Partição de equivalência | Senha do cliente: classe válida (8 caracteres, maiúscula, minúscula e especial) e classes inválidas (senha fraca, confirmação diferente). CPF: novo e já cadastrado. Status do pedido para troca: ENTREGUE e os demais. |
| Análise de valor limite | Valor mínimo de R$ 10,00 por cartão quando há mais de um cartão; valor dos cupons igual, menor e maior que o da compra; tempo de resposta de 1 segundo. |
| Tabela de decisão | Combinação de formas de pagamento (um cartão, vários cartões, cupom promocional, cupons de troca) e filtros combinados da consulta de clientes. |
| Transição de estados | Ciclo do pedido: EM PROCESSAMENTO, APROVADA ou REPROVADA, EM TRANSPORTE, ENTREGUE, EM TROCA, TROCA AUTORIZADA e TROCADO. |

## 5. Ambiente de testes

| Item | Descrição |
|---|---|
| **Sistema operacional** | macOS 15 (máquina dos alunos); aplicação e banco em containers Docker |
| **Navegadores e versões** | Google Chrome 158 |
| **Banco de dados** | MySQL 8.4 em container, criado e populado pelos scripts do repositório |
| **Ferramentas** | Python 3 com Selenium 4.49 e webdriver-manager 4.1; menu de apresentação `make test` |
| **URL / servidor** | http://localhost:8080 |
| **Massa de dados** | Carga inicial dos scripts de população; `make db:reset` restaura a carga. Os cenários de clientes criam os próprios dados |

## 6. Critérios

| Critério | Definição |
|---|---|
| **Critérios de entrada** | Aplicação e banco no ar; carga inicial aplicada; página inicial respondendo |
| **Critérios de saída** | 100% dos casos de prioridade Alta executados e aprovados, ou com defeito registrado na seção 11.2 |
| **Critérios de suspensão** | Aplicação fora do ar, ou falha na carga do banco |
| **Critérios de retomada** | Ambiente restabelecido e carga restaurada com `make db:reset` |

## 7. Casos de teste

### 7.1 Resumo dos casos de teste

<!-- gerado:resumo -->
| ID | Título | Requisitos | Prioridade | Automatizado |
|---|---|---|---|---|
| CT001 | Cadastrar cliente com sucesso | RF0021, RN0021, RN0022, RN0026, RNF0035 | Alta | Sim |
| CT002 | Cadastro sem dados obrigatórios | RN0026 | Alta | Sim |
| CT003 | Senha fraca e confirmação diferente | RNF0031, RNF0032 | Alta | Sim |
| CT004 | CPF duplicado | RN0026 | Alta | Sim |
| CT005 | Consultar clientes com filtros | RF0024 | Alta | Sim |
| CT006 | Alterar dados cadastrais | RF0022 | Alta | Sim |
| CT007 | Alterar somente a senha | RF0028, RNF0031, RNF0032 | Alta | Sim |
| CT008 | Adicionar endereço de entrega | RF0026, RN0023, RNF0034 | Alta | Sim |
| CT009 | Não excluir o único endereço de cobrança | RN0021 | Alta | Sim |
| CT010 | Adicionar cartões e definir o preferencial | RF0027, RN0024, RN0025 | Alta | Sim |
| CT011 | Inativar cliente | RF0023 | Alta | Sim |
| CT012 | Excluir cliente (RF0023 (distinção entre inativação e exclusão)) | RF0023 | Alta | Sim |
| CT013 | Consultar transações do cliente | RF0025 | Alta | Sim |
| CT014 | Carrinho com mais de um livro e alteração de quantidade | RF0031, RF0032, RN0031 | Alta | Sim |
| CT015 | Compra com endereço e cartão já cadastrados | RF0033, RF0034, RF0035, RF0036, RF0038 | Alta | Sim |
| CT016 | Compra com novo endereço e novo cartão salvos no perfil | RF0034, RF0035, RF0036, RN0023, RN0024, RN0025 | Alta | Sim |
| CT017 | Pagamento com mais de um cartão e mínimo de R$ 10,00 por cartão | RF0036, RN0034 | Alta | Sim |
| CT018 | Cartão + cupom com menos de R$ 10,00 no cartão | RF0037, RN0033, RN0034, RN0035 | Alta | Sim |
| CT019 | Cupons acima do valor da compra geram cupom de troca da diferença | RF0037, RN0036 | Alta | Sim |
| CT020 | Pedido registrado após finalizar a compra | RF0038 | Alta | Sim |
| CT021 | Bloqueio do uso desnecessário de cupons de troca | RN0036 | Alta | Sim |
| CT022 | Compra aprovada com um cartão | RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038 | Alta | Sim |
| CT023 | Dois cartões e bloqueio de valor abaixo de R$ 10,00 | RF0036, RN0034, RN0038 | Alta | Sim |
| CT024 | Cupom promocional + cartão com menos de R$ 10,00 | RF0037, RN0033, RN0035 | Alta | Sim |
| CT025 | Cupom de troca maior que a compra gera cupom da diferença | RF0037, RN0036 | Alta | Sim |
| CT026 | Compra REPROVADA sem baixa de estoque | RF0053, RN0028, RN0037, RN0038 | Alta | Sim |
| CT027 | Expiração do bloqueio no carrinho | RN0044, RN0045, RNF0042 | Alta | Sim |
| CT028 | Administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE | RF0039, RF0040, RN0039, RN0040 | Alta | Sim |
| CT029 | Troca bloqueada em pedido que não está ENTREGUE | RN0043 | Alta | Sim |
| CT030 | Troca de um item e troca da compra inteira | RF0041, RN0041, RN0043 | Alta | Sim |
| CT031 | Fluxo completo da troca | RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046 | Alta | Sim |
| CT032 | Uso do cupom de troca gerado em uma nova compra | RF0037, RF0045 | Alta | Sim |
| CT033 | Consulta de 1 categoria em período válido (soma ENTREGUE) | RF0055, RNF0043 | Média | Sim |
| CT034 | Comparação entre duas ou mais categorias no período | RF0055 | Média | Sim |
| CT035 | Gráfico de linhas com valores em Reais (R$) agrupados por mês | RNF0043 | Média | Sim |
| CT036 | Alteração da data de início/fim atualizando o gráfico | RF0055 | Média | Sim |
| CT037 | Compras com status diferente de ENTREGUE não contabilizadas | RF0055 | Média | Sim |
| CT038 | Compra que passa a ENTREGUE refletida na consulta seguinte | RF0039, RF0055, RN0040 | Média | Sim |
| CT039 | Acesso permitido ao Administrador e negado a outros perfis | — | Média | Sim |
| CT040 | Tempo de resposta da consulta de até 1 segundo | RNF0011 | Média | Sim |
| CT041 | Integração com IA Generativa (Ollama bookstation-v1 + Fallback Gemini) | RNF0044 | Média | Sim |
| CT042 | Recomendação Personalizada Coerente com Histórico e Preferências | RNF0044 | Média | Sim |
| CT043 | Recomendações Distintas para Dois Clientes com Perfis Diferentes | RNF0044 | Média | Sim |
| CT044 | Auxílio na Busca por Livros + Guardrail de Livro Ausente no Catálogo | RNF0044 | Média | Sim |
| CT045 | Dúvidas sobre Livros + Memória de Sessão (8 msgs) + Guardrail de Escopo | RNF0044 | Média | Sim |
| CT046 | Sugestão de Conteúdos Relevantes e Trilha de Leitura | RNF0044 | Média | Sim |
| CT047 | Avaliação de Respostas (👍 Útil / 👎 Não Útil) com Persistência | RNF0044 | Média | Sim |
| CT048 | Treinamento / Fine-Tuning Contínuo Incorporando Novos Feedbacks | RNF0044 | Média | Sim |
<!-- /gerado:resumo -->

### 7.2 Especificação dos casos de teste

As fichas abaixo são geradas a partir dos cenários automatizados do repositório: os passos, os dados de teste e os requisitos são os do próprio cenário.

<!-- gerado:fichas -->
#### CT001 — Cadastrar cliente com sucesso

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0021, RN0021, RN0022, RN0026, RNF0035 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Mariana Teste Cadastro"; SENHA = "Senha@123"; TIPOS_DE_ENDERECO_ESPERADOS = ['Residencial', 'Entrega', 'Cobrança'] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preencher o cadastro completo de Mariana Teste Cadastro (CPF (valor gerado no teste)) | A mensagem de sucesso |
| 2 | Consultar o cliente pelo CPF e validar o código único gerado (RNF0035) | O sistema conclui a ação sem erro |
| 3 | Abrir os detalhes e validar os endereços residencial, de entrega e de cobrança (RN0021, RN0022) | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Cadastro de cliente com todos os dados obrigatórios. O endereço residencial é usado também como endereço de entrega e de cobrança, e o cliente recebe um código único. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-01-cadastrar-cliente-com-sucesso.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT002 — Cadastro sem dados obrigatórios

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0026 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ERROS_ESPERADOS = ['Informe o nome.', 'Selecione o gênero.', 'Informe a data de nascimento.', 'Informe o ... |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o cadastro de cliente e salvar sem preencher nada | Que o sistema ficou no formulário e mostrou o erro junto de cada campo |

| Campo | Descrição |
|---|---|
| **Objetivo** | Tentativa de cadastro sem preencher os dados obrigatórios: o sistema não grava e mostra o erro junto de cada campo. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-02-cadastro-sem-dados-obrigatorios.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT003 — Senha fraca e confirmação diferente

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0031, RNF0032 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Paulo Teste Senha"; SENHA_FRACA = "abc123"; SENHA_FORTE = "Senha@123"; CONFIRMACAO_DIFERENTE = "Senha@124"; ERRO_SENHA_FRACA = "A senha deve ter 8 caracteres"; ERRO_CONFIRMACAO = "As senhas não conferem" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Tentar cadastrar com a senha fraca 'abc123' (RNF0031) | O sistema conclui a ação sem erro |
| 2 | Tentar cadastrar com senha forte e confirmação diferente (RNF0032) | Que o cliente não foi cadastrado |

| Campo | Descrição |
|---|---|
| **Objetivo** | A senha precisa ter 8 caracteres, letra maiúscula, minúscula e caractere especial, e a confirmação precisa ser igual. Nos dois casos o cliente não é cadastrado. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-03-senha-fraca-e-confirmacao-diferente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT004 — CPF duplicado

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0026 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CPF_JA_CADASTRADO = "20603897479"; NOME = "Cliente Duplicado"; ERRO_ESPERADO = "CPF ou e-mail já cadastrado" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Tentar cadastrar 'Cliente Duplicado' com o CPF 20603897479, que já existe | A mensagem de erro |
| 2 | Conferir o resultado na tela | Que continua existindo só um cliente com esse CPF |

| Campo | Descrição |
|---|---|
| **Objetivo** | Tentativa de cadastrar um cliente com o CPF de um cliente que já existe. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-04-cpf-duplicado.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT005 — Consultar clientes com filtros

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0024 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | FILTRO_NOME = "Ana"; FILTRO_CPF = "20603897479"; CODIGO_ESPERADO = "CLI002"; FILTRO_EMAIL = "ana.souza"; FILTRO_STATUS = "ATIVO" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Filtrar só pelo nome 'Ana' | O sistema conclui a ação sem erro |
| 2 | Filtrar só pelo CPF 20603897479 | O sistema conclui a ação sem erro |
| 3 | Combinar nome 'Ana', e-mail 'ana.souza' e status ATIVO | O sistema conclui a ação sem erro |
| 4 | Combinar o mesmo nome com o status INATIVO: nenhum resultado | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Consulta de clientes por um filtro isolado e por filtros combinados (nome, e-mail e status). |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-05-consultar-com-filtros-combinados.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT006 — Alterar dados cadastrais

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0022 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME_ORIGINAL = "Roberto Teste Alteracao"; NOME_NOVO = "Roberto Alterado da Silva"; DDD_NOVO = "21"; TELEFONE_NOVO = "912345678" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Roberto Teste Alteracao' | O sistema conclui a ação sem erro |
| 2 | Abrir os detalhes e clicar em 'Editar dados' | O sistema conclui a ação sem erro |
| 3 | Alterar o nome para 'Roberto Alterado da Silva' e o telefone para (21) 912345678 | A mensagem e os dados novos na tela de detalhes |

| Campo | Descrição |
|---|---|
| **Objetivo** | Alteração dos dados cadastrais de um cliente (nome e telefone). |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-06-alterar-dados-cadastrais.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT007 — Alterar somente a senha

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0028, RNF0031, RNF0032 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Helena Teste Senha"; SENHA_FRACA = "12345678"; SENHA_NOVA = "NovaSenha#2026" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Helena Teste Senha' | O sistema conclui a ação sem erro |
| 2 | Tentar trocar a senha por uma senha fraca ('12345678') | O sistema conclui a ação sem erro |
| 3 | Trocar por uma senha forte, com a confirmação igual | Que os outros dados do cliente não mudaram |

| Campo | Descrição |
|---|---|
| **Objetivo** | Alteração só da senha, em formulário próprio, sem mexer nos outros dados cadastrais. A regra de senha forte vale também aqui. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-07-alterar-somente-a-senha.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT008 — Adicionar endereço de entrega

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0026, RN0023, RNF0034 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Bruno Teste Endereco"; ENDERECO_NOVO = {'identificacao': 'Casa da praia', 'cep': '11700000', 'estado': 'SP', 'cidade': 'Praia ...; TIPO = "DELIVERY" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Bruno Teste Endereco' | O sistema conclui a ação sem erro |
| 2 | Abrir os endereços do cliente e tentar salvar um endereço em branco (RN0023) | O sistema conclui a ação sem erro |
| 3 | Cadastrar o endereço de entrega '(valor gerado no teste)' | O endereço novo na lista de endereços do cliente |

| Campo | Descrição |
|---|---|
| **Objetivo** | Inclusão de mais um endereço de entrega para o cliente, identificado por uma frase curta, sem alterar os outros dados. O endereço incompleto é recusado. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-08-adicionar-endereco-de-entrega.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT009 — Não excluir o único endereço de cobrança

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0021 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Carla Teste Cobranca"; TIPO_DO_ENDERECO = "Cobrança"; ERRO_ESPERADO = "O cliente deve manter ao menos um endereço" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Carla Teste Cobranca' (um endereço de cada tipo) | O sistema conclui a ação sem erro |
| 2 | Abrir os endereços e tentar excluir o único endereço de cobrança | A mensagem de erro e que o endereço continua na lista |

| Campo | Descrição |
|---|---|
| **Objetivo** | Todo cliente precisa ter ao menos um endereço de cobrança: o sistema recusa a exclusão do único endereço de cobrança. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-09-manter-endereco-de-cobranca.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT010 — Adicionar cartões e definir o preferencial

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0027, RN0024, RN0025 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Diego Teste Cartao"; NOME_IMPRESSO = "DIEGO T CARTAO"; CARTAO_1 = {'numero': '5555555555554444', 'bandeira': 'Mastercard', 'codigo': '123'}; CARTAO_2 = {'numero': '4111111111111111', 'bandeira': 'Visa', 'codigo': '456'}; NUMERO_INVALIDO = "1234567890123456" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Diego Teste Cartao' | O sistema conclui a ação sem erro |
| 2 | Tentar cadastrar um cartão com número inválido (1234567890123456) (RN0024) | O sistema conclui a ação sem erro |
| 3 | Cadastrar o cartão (valor gerado no teste) como preferencial (RN0025: bandeira cadastrada) | O sistema conclui a ação sem erro |
| 4 | Cadastrar o cartão (valor gerado no teste), sem marcar como preferencial | O sistema conclui a ação sem erro |
| 5 | Definir o cartão final (valor gerado no teste) como preferencial | Que só o segundo cartão ficou como preferencial |

| Campo | Descrição |
|---|---|
| **Objetivo** | Cadastro de dois cartões de crédito para o cliente e troca do cartão preferencial. O cartão com número inválido é recusado. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-10-adicionar-cartao-e-definir-preferencial.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT011 — Inativar cliente

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0023 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Fernanda Teste Inativacao" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Fernanda Teste Inativacao' | O sistema conclui a ação sem erro |
| 2 | Abrir os detalhes e clicar em 'Inativar cliente' (dois cliques para confirmar) | Que o cliente continua na consulta, com o status INATIVO |
| 3 | Conferir o resultado na tela | O filtro por status INATIVO |

| Campo | Descrição |
|---|---|
| **Objetivo** | Inativação do cadastro: o cliente não é apagado, continua na consulta com o status INATIVO. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-11-inativar-cliente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT012 — Excluir cliente (RF0023 (distinção entre inativação e exclusão))

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0023 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Gustavo Teste Exclusao" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Gustavo Teste Exclusao' (sem pedidos) | Que um cliente ATIVO não tem o botão de excluir, só o de inativar |
| 2 | Inativar o cliente: o cadastro continua existindo | O sistema conclui a ação sem erro |
| 3 | Excluir o cliente INATIVO (dois cliques para confirmar) | Que o cliente não aparece mais na consulta |

| Campo | Descrição |
|---|---|
| **Objetivo** | Diferença entre inativar e excluir: só um cliente INATIVO pode ser excluído, e a exclusão remove o cadastro de vez (ele some da consulta). |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-12-excluir-cliente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT013 — Consultar transações do cliente

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0025 |
| **Caso de uso relacionado** | Manter cadastro de cliente |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CODIGO_CLIENTE = "CLI001"; MINIMO_DE_PEDIDOS = 1; NOME_SEM_PEDIDOS = "Igor Teste Sem Pedidos" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir os detalhes do cliente CLI001 | A lista de pedidos do cliente: número, status e total |
| 2 | Conferir o resultado na tela | Um cliente novo, sem transações |

| Campo | Descrição |
|---|---|
| **Objetivo** | O cadastro do cliente mostra todas as transações (pedidos) que ele já realizou. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-6-crud-clientes/cenario-13-consultar-transacoes-do-cliente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT014 — Carrinho com mais de um livro e alteração de quantidade

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0031, RF0032, RN0031 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_A = 4; QUANTIDADE_A = 2; LIVRO_B = 12; NOVA_QUANTIDADE_B = 3 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e esvaziar o carrinho | O sistema conclui a ação sem erro |
| 2 | Livro 4: a quantidade não pode passar do estoque disponível | O sistema conclui a ação sem erro |
| 3 | Adicionar 2 unidades do livro 4 (quantidade definida ao adicionar) | O sistema conclui a ação sem erro |
| 4 | Adicionar 1 unidade do livro 12 | O sistema conclui a ação sem erro |
| 5 | No carrinho, alterando a quantidade do livro 12 para 3 | O sistema conclui a ação sem erro |
| 6 | No carrinho, aumentando em 1 a quantidade do livro 4 pelo botão '+' | O sistema conclui a ação sem erro |
| 7 | Excluir o livro 12 do carrinho | O sistema conclui a ação sem erro |
| 8 | Limpar o carrinho para não deixar unidades reservadas | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Inclusão de mais de um livro no carrinho, com a quantidade definida ao adicionar, alteração da quantidade na visualização do carrinho e exclusão de um item. A quantidade é limitada ao estoque. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-01-carrinho-com-varios-livros-e-quantidades.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT015 — Compra com endereço e cartão já cadastrados

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0033, RF0034, RF0035, RF0036, RF0038 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 6; QUANTIDADE = 1; ENDERECO = "Trabalho"; FRETE_ESPERADO = 10.0; FINAL_DO_CARTAO = "8685" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e colocar o livro no carrinho | O sistema conclui a ação sem erro |
| 2 | Iniciar a compra a partir do carrinho | O sistema conclui a ação sem erro |
| 3 | Escolher o endereço de entrega já cadastrado 'Trabalho' | O sistema conclui a ação sem erro |
| 4 | Pagar com o cartão já cadastrado de final 8685 | O sistema conclui a ação sem erro |
| 5 | Finalizar a compra | O pedido em 'Meus pedidos': livro, endereço e total |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra iniciada pelo carrinho, com endereço de entrega e cartão de crédito já cadastrados no perfil do cliente. O frete é calculado pelo endereço escolhido. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-02-compra-com-endereco-e-cartao-cadastrados.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT016 — Compra com novo endereço e novo cartão salvos no perfil

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0034, RF0035, RF0036, RN0023, RN0024, RN0025 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | NOME = "Paula Teste Compra"; LIVRO_ID = 10; NOVO_ENDERECO = {'identificacao': 'Casa de Praia', 'cep': '20040002', 'estado': 'RJ', 'cidade': 'Rio de...; FRETE_ESPERADO = 20.0; NOVO_CARTAO = {'numero': '5555555555554444', 'bandeira': 'Mastercard', 'nome': 'PAULA T COMPRA', 'cod... |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cadastrando o cliente 'Paula Teste Compra' (sem cartão de crédito) | O sistema conclui a ação sem erro |
| 2 | Entrar como o novo cliente e levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 3 | Cadastrar o novo endereço de entrega '(valor gerado no teste)', salvando no perfil | O sistema conclui a ação sem erro |
| 4 | Cadastrar o novo cartão (valor gerado no teste) com o total da compra, salvando no perfil | O sistema conclui a ação sem erro |
| 5 | Finalizar a compra | No cadastro do cliente que o endereço foi incorporado ao perfil |
| 6 | Conferir o resultado na tela | No cadastro do cliente que o cartão foi incorporado ao perfil |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra de um cliente sem cartão: durante o pagamento ele cadastra um novo endereço de entrega e um novo cartão, marcando para salvar no perfil. Depois da compra, os dois constam no cadastro do cliente. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-03-compra-com-novo-endereco-e-novo-cartao.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT017 — Pagamento com mais de um cartão e mínimo de R$ 10,00 por cartão

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0036, RN0034 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 1; QUANTIDADE = 2; VALOR_ABAIXO_DO_MINIMO = 9.99; VALOR_NO_SEGUNDO_CARTAO = 20.0 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e levar os livros para o pagamento | O sistema conclui a ação sem erro |
| 2 | Dividir: (valor gerado no teste) no 1º cartão e (valor gerado no teste) no 2º (abaixo do mínimo) | O sistema conclui a ação sem erro |
| 3 | Dividir: (valor gerado no teste) no 1º cartão e (valor gerado no teste) no 2º | O sistema conclui a ação sem erro |
| 4 | Finalizar a compra com os dois cartões | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Pagamento dividido em dois cartões de crédito. Cada cartão precisa receber pelo menos R$ 10,00: a divisão com valor menor é recusada e a divisão válida é aceita. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-04-pagamento-com-mais-de-um-cartao.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT018 — Cartão + cupom com menos de R$ 10,00 no cartão

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0037, RN0033, RN0034, RN0035 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 3; CUPOM = "PROMO25" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 2 | Sem cupom: (valor gerado no teste) no 1º cartão e (valor gerado no teste) no 2º é recusado | O sistema conclui a ação sem erro |
| 3 | Trocar o 2º cartão pelo cupom promocional PROMO25 | O sistema conclui a ação sem erro |
| 4 | Com o cupom, os (valor gerado no teste) no cartão passam a ser aceitos | O sistema conclui a ação sem erro |
| 5 | Finalizar a compra | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Pagamento com cartão de crédito e cupom. Sem cupom, R$ 9,00 em um cartão é recusado; com o cupom promocional cobrindo o máximo possível, os mesmos R$ 9,00 restantes são aceitos no cartão. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-05-cartao-e-cupom-com-menos-de-dez-reais.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT019 — Cupons acima do valor da compra geram cupom de troca da diferença

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0037, RN0036 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 12; VALOR_MINIMO_DO_CUPOM = 40.0; LIVRO_DA_TROCA = 11; QUANTIDADE_DA_TROCA = 2 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cupom de troca disponível de pelo menos (valor gerado no teste) | O sistema conclui a ação sem erro |
| 2 | Levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 3 | Marcar o cupom de troca (valor gerado no teste): nada sobra para o cartão | O sistema conclui a ação sem erro |
| 4 | Finalizar a compra só com o cupom | Em 'Meus pedidos' o cupom de troca emitido para a diferença |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra paga com cupom de troca de valor maior que o da compra: o cartão não é usado e o sistema emite um novo cupom de troca com a diferença. (Não cobre o bloqueio de cupons desnecessários.) |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-06-cupons-acima-do-valor-geram-cupom-de-troca.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT020 — Pedido registrado após finalizar a compra

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0038 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; CLIENTE_NOME = "Carlos Silva"; LIVRO_ID = 11; QUANTIDADE = 1; ENDERECO = "Trabalho"; STATUS_DO_REQUISITO = "EM PROCESSAMENTO"; STATUS_EXIBIDO_PELO_SISTEMA = "APROVADA" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 2 | Escolher o endereço de entrega e a forma de pagamento | O sistema conclui a ação sem erro |
| 3 | Finalizar a compra e ler o status exibido logo em seguida | O pedido registrado em 'Meus pedidos' (cliente) |
| 4 | Conferir o resultado na tela | O pedido registrado em 'Pedidos e trocas' (administrador) |
| 5 | Conferir o resultado na tela | O status do pedido (o requisito pede EM PROCESSAMENTO) |

| Campo | Descrição |
|---|---|
| **Objetivo** | Depois de escolher o endereço de entrega e a forma de pagamento, a compra é finalizada e o pedido fica registrado: aparece para o cliente em 'Meus pedidos' e para o administrador em 'Pedidos e trocas'. A tela mostra o pedido como APROVADA: o status EM PROCESSAMENTO não chega a aparecer. LIMITAÇÃO DO SISTEMA: o requisito pede o pedido com status EM PROCESSAMENTO logo após a finalização. O sistema grava EM PROCESSAMENTO e, na mesma operação, já valida o pagamento e troca o status para APROVADA (ou REPROVADA). Por isso nenhuma tela chega a mostrar EM PROCESSAMENTO para um pedido novo. O cenário procura esse status na tela; se não o encontra, confere o status que o sistema exibe de fato (STATUS_EXIBIDO_PELO_SISTEMA) e avisa no terminal que EM PROCESSAMENTO não pôde ser demonstrado. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-07-pedido-registrado-apos-finalizar.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT021 — Bloqueio do uso desnecessário de cupons de troca

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0036 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 12; VALOR_MINIMO_DO_CUPOM_MAIOR = 40.0; LIVRO_DA_TROCA_MAIOR = 11; QUANTIDADE_DA_TROCA_MAIOR = 2; VALOR_MINIMO_DO_CUPOM_MENOR = 10.0; VALOR_MAXIMO_DO_CUPOM_MENOR = 30.0; LIVRO_DA_TROCA_MENOR = 12; MENSAGEM_ESPERADA = "uso desnecessário de cupons" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: um cupom de troca maior que a compra e um menor | O sistema conclui a ação sem erro |
| 2 | Levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 3 | Marcar só o cupom menor ((valor gerado no teste)): aceito, ainda falta pagar | O sistema conclui a ação sem erro |
| 4 | Marcar também o cupom maior ((valor gerado no teste)): o menor passa a ser desnecessário | O sistema conclui a ação sem erro |
| 5 | Desmarcar o cupom menor: o maior sozinho é aceito, sem aviso | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Bloqueio do uso desnecessário de cupons: quando um cupom de troca sozinho já cobre a compra, o sistema não aceita um segundo cupom junto com ele, avisa o cliente e mantém só o cupom necessário. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-8-criacao-pedido/cenario-08-bloqueio-de-cupom-desnecessario.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT022 — Compra aprovada com um cartão

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 1; QUANTIDADE = 1; STATUS_ESPERADO = "APROVADA" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e esvaziar o carrinho | O sistema conclui a ação sem erro |
| 2 | Adicionar 1 unidade(s) do livro 1 ao carrinho | O sistema conclui a ação sem erro |
| 3 | Indo para o pagamento e conferindo o total (itens + frete) | O sistema conclui a ação sem erro |
| 4 | Pagar o total em um único cartão já cadastrado | O sistema conclui a ação sem erro |
| 5 | Finalizar a compra (a operadora aprova o pagamento) | A baixa no estoque do livro vendido |
| 6 | Conferir o resultado na tela | O pedido em 'Meus pedidos' |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra aprovada com um cartão: o livro vai para o carrinho, o cliente paga o total (itens + frete) em um cartão já cadastrado, a operadora aprova e o estoque recebe a baixa. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-01-compra-aprovada-com-um-cartao.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT023 — Dois cartões e bloqueio de valor abaixo de R$ 10,00

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0036, RN0034, RN0038 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 2; VALOR_ABAIXO_DO_MINIMO = 5.0; VALOR_NO_PRIMEIRO_CARTAO = 10.0 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 2 | Tentar pagar (valor gerado no teste) no 1º cartão e (valor gerado no teste) no 2º | O sistema conclui a ação sem erro |
| 3 | Clicar em 'Finalizar Compra': a compra deve ser bloqueada | O sistema conclui a ação sem erro |
| 4 | Corrigir: (valor gerado no teste) no 1º cartão e (valor gerado no teste) no 2º | O sistema conclui a ação sem erro |
| 5 | Finalizar a compra com os dois cartões | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra paga com dois cartões. A tentativa de pagar menos de R$ 10,00 em um deles é bloqueada; com pelo menos R$ 10,00 em cada cartão a compra é aprovada. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-02-dois-cartoes-e-minimo-de-dez-reais.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT024 — Cupom promocional + cartão com menos de R$ 10,00

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0037, RN0033, RN0035 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 3; OUTRO_CUPOM = "BEMVINDO10"; CUPOM = "PROMO25" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 2 | Marcar o cupom BEMVINDO10 e depois o PROMO25: só um cupom promocional vale por compra | O sistema conclui a ação sem erro |
| 3 | Pagar o restante ((valor gerado no teste), menos de R$ 10,00) no cartão | O sistema conclui a ação sem erro |
| 4 | Finalizar a compra | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra com cupom promocional e cartão. O cupom cobre quase tudo e o cartão paga o restante, que fica abaixo de R$ 10,00 (permitido só quando há cupom). Apenas um cupom promocional por compra. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-03-cupom-promocional-e-cartao-abaixo-de-dez-reais.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT025 — Cupom de troca maior que a compra gera cupom da diferença

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0037, RN0036 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 5; VALOR_MINIMO_DO_CUPOM = 40.0; LIVRO_DA_TROCA = 5; QUANTIDADE_DA_TROCA = 2 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cupom de troca disponível de pelo menos (valor gerado no teste) | O sistema conclui a ação sem erro |
| 2 | Levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 3 | Marcar o cupom de troca (valor gerado no teste) | O sistema conclui a ação sem erro |
| 4 | Finalizar a compra sem usar cartão | Em 'Meus pedidos' o cupom usado e o cupom da diferença |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra paga só com cupom de troca de valor superior ao da compra. Nenhum cartão é usado e o sistema emite um novo cupom de troca com a diferença. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-04-cupom-de-troca-maior-que-a-compra.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT026 — Compra REPROVADA sem baixa de estoque

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0053, RN0028, RN0037, RN0038 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 7; QUANTIDADE = 2 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e adicionar o livro ao carrinho | O sistema conclui a ação sem erro |
| 2 | Com o livro no carrinho, as unidades ficam bloqueadas para outros clientes | O sistema conclui a ação sem erro |
| 3 | Pagar no cartão com a operadora configurada para REPROVAR | Que os itens foram desbloqueados e o estoque não teve baixa |
| 4 | Conferir o resultado na tela | O status em 'Meus pedidos' |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra REPROVADA: a operadora recusa o pagamento, o pedido fica REPROVADA, os itens são desbloqueados (saem do carrinho) e o estoque não recebe baixa. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-05-compra-reprovada-sem-baixa-de-estoque.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT027 — Expiração do bloqueio no carrinho

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0044, RN0045, RNF0042 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 8; QUANTIDADE = 2 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Entrar como cliente e adicionar o livro ao carrinho | O bloqueio temporário das unidades no estoque |
| 2 | Simular o fim do prazo da reserva | O sistema conclui a ação sem erro |
| 3 | Validar: itens na lista 'Reserva expirada' e botão de compra desabilitado | Que as unidades voltaram ao estoque |
| 4 | Readicionar os itens expirados: a compra volta a ser permitida | O sistema conclui a ação sem erro |
| 5 | Limpar o carrinho para não deixar unidades bloqueadas | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Expiração do bloqueio no carrinho: os itens saem da reserva, voltam ao estoque, aparecem na lista 'Reserva expirada' e o botão de compra fica desabilitado até o cliente readicionar os itens. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-06-expiracao-do-bloqueio-no-carrinho.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT028 — Administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0039, RF0040, RN0039, RN0040 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 9; QUANTIDADE = 1 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: o cliente faz uma compra aprovada | O sistema conclui a ação sem erro |
| 2 | Administrador consulta os pedidos e encontra o pedido #(valor gerado no teste) APROVADA | O sistema conclui a ação sem erro |
| 3 | Despachar o pedido: o status passa para EM TRANSPORTE | O sistema conclui a ação sem erro |
| 4 | Confirmar a entrega: o status passa para ENTREGUE | O sistema conclui a ação sem erro |
| 5 | O cliente vê o pedido como ENTREGUE em 'Meus pedidos' | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Fluxo do administrador: um pedido APROVADA é despachado (EM TRANSPORTE) e depois tem a entrega confirmada (ENTREGUE). O cliente vê o novo status em 'Meus pedidos'. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-07-fluxo-do-administrador-ate-entregue.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT029 — Troca bloqueada em pedido que não está ENTREGUE

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RN0043 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 11 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: o cliente faz uma compra aprovada (ainda não entregue) | O sistema conclui a ação sem erro |
| 2 | Em 'Meus pedidos', o pedido #(valor gerado no teste) não oferece 'Trocar pedido inteiro' | O sistema conclui a ação sem erro |
| 3 | Tentar solicitar a troca mesmo assim | Que o pedido continua APROVADA e que nenhuma troca foi registrada |

| Campo | Descrição |
|---|---|
| **Objetivo** | Tentativa de solicitar a troca de um pedido que ainda não está ENTREGUE: o sistema recusa, o pedido mantém o status e nenhuma solicitação de troca chega ao administrador. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-08-troca-bloqueada-em-pedido-nao-entregue.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT030 — Troca de um item e troca da compra inteira

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0041, RN0041, RN0043 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_TROCADO = 4; LIVRO_MANTIDO = 6; LIVROS_DO_PEDIDO_INTEIRO = [10, 12] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: dois pedidos ENTREGUE do cliente, com dois livros cada | O sistema conclui a ação sem erro |
| 2 | No pedido #(valor gerado no teste), solicitando a troca só do livro '(valor gerado no teste)' | O sistema conclui a ação sem erro |
| 3 | No pedido #(valor gerado no teste), solicitando a troca da compra inteira | O sistema conclui a ação sem erro |
| 4 | Administrador: a troca de um item traz só o livro escolhido | O sistema conclui a ação sem erro |
| 5 | Administrador: a troca da compra inteira traz todos os livros do pedido | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Em um pedido ENTREGUE o cliente troca só um item; em outro, troca a compra inteira. Cada solicitação gera um pedido de troca com status EM TROCA. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-09-troca-de-um-item-e-da-compra-inteira.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT031 — Fluxo completo da troca

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 2; QUANTIDADE = 1 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: um pedido ENTREGUE do cliente | O sistema conclui a ação sem erro |
| 2 | Cliente solicita a troca do livro em 'Meus pedidos' | O sistema conclui a ação sem erro |
| 3 | Administrador visualiza as solicitações com status EM TROCA | O sistema conclui a ação sem erro |
| 4 | Administrador autoriza a troca: status TROCA AUTORIZADA | O sistema conclui a ação sem erro |
| 5 | Cliente recebe a notificação de troca autorizada | O sistema conclui a ação sem erro |
| 6 | Administrador confirma o recebimento, devolvendo o livro ao estoque: status TROCADO | O sistema conclui a ação sem erro |
| 7 | Cliente encontra o cupom de troca emitido, com o valor do livro devolvido | A reentrada do livro no estoque |

| Campo | Descrição |
|---|---|
| **Objetivo** | Fluxo completo da troca: o cliente solicita, o administrador visualiza as trocas EM TROCA e autoriza, o cliente recebe a notificação, o administrador confirma o recebimento (TROCADO), o cupom de troca é emitido para o cliente e o livro volta ao estoque. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-10-fluxo-completo-da-troca.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT032 — Uso do cupom de troca gerado em uma nova compra

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0037, RF0045 |
| **Caso de uso relacionado** | CDU01 — Gestão de Vendas |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Alta |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CLIENTE_ID = 1; LIVRO_ID = 9; VALOR_MAXIMO_DO_CUPOM = 30.0; LIVRO_DA_TROCA = 2 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Preparar: cupom emitido em uma troca, disponível em 'Meus pedidos' | O sistema conclui a ação sem erro |
| 2 | Levar um livro para o pagamento | O sistema conclui a ação sem erro |
| 3 | Marcar o cupom de troca (valor gerado no teste) | O sistema conclui a ação sem erro |
| 4 | Pagar o restante ((valor gerado no teste)) no cartão e finalizar | Que o cupom passou a constar como utilizado |

| Campo | Descrição |
|---|---|
| **Objetivo** | Uso, em uma nova compra, do cupom de troca gerado em uma troca. O cupom abate o total, o restante é pago no cartão e o cupom passa a constar como utilizado. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-10-vendas-e-trocas/cenario-11-uso-do-cupom-de-troca-em-nova-compra.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT033 — Consulta de 1 categoria em período válido (soma ENTREGUE)

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0055, RNF0043 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-01-01"; DATA_FIM = "2026-06-30"; ID_CATEGORIA = 1; VALORES_MENSAIS_ESPERADOS = [282.4, 225.6, 348.4, 0, 250, 300]; TOTAL_CATEGORIA_ESPERADO = 1406.4 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o painel administrativo de Análise de Vendas | O sistema conclui a ação sem erro |
| 2 | Informar período (2026-01-01 a 2026-06-30) e selecionar a categoria ID=1 | O sistema conclui a ação sem erro |
| 3 | Consultar histórico de vendas e validar valores mensais no gráfico | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Consulta de uma categoria em um período válido, com valores mensais iguais à soma das vendas ENTREGUE registradas na base. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-01-consulta-uma-categoria-periodo.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT034 — Comparação entre duas ou mais categorias no período

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0055 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-01-01"; DATA_FIM = "2026-06-30"; CATEGORIAS_PARA_COMPARAR = [1, 2, 8]; TOTAL_GERAL_ESPERADO = 3235.6 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o painel administrativo de Análise de Vendas | O sistema conclui a ação sem erro |
| 2 | Selecionar período (2026-01-01 a 2026-06-30) e categorias [1, 2, 8] | O sistema conclui a ação sem erro |
| 3 | Consultar histórico para comparar as curvas no gráfico | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Comparação entre duas ou mais categorias no período. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-02-comparacao-multiplas-categorias.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT035 — Gráfico de linhas com valores em Reais (R$) agrupados por mês

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0043 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-01-01"; DATA_FIM = "2026-06-30"; CATEGORIAS = [1, 2]; TIPO_GRAFICO_ESPERADO = "line"; MESES_ESPERADOS_EIXO_X = ['01/2026', '02/2026', '03/2026', '04/2026', '05/2026', '06/2026'] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o painel e consultar as categorias no primeiro semestre de 2026 | Tipo do gráfico ('line'), eixo horizontal (MM/AAAA) e eixo vertical (R$) |

| Campo | Descrição |
|---|---|
| **Objetivo** | Apresentação do resultado em gráfico de linhas, com valores em reais agrupados por mês. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-03-validacao-grafico-linhas-reais-mes.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT036 — Alteração da data de início/fim atualizando o gráfico

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0055 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | CATEGORIAS = [1, 2]; PERIODO_1_INICIO = "2026-01-01"; PERIODO_1_FIM = "2026-06-30"; TOTAL_ESPERADO_PERIODO_1 = 2698.2; PERIODO_2_INICIO = "2026-03-01"; PERIODO_2_FIM = "2026-05-31"; MESES_ESPERADOS_PERIODO_2 = ['03/2026', '04/2026', '05/2026']; TOTAL_ESPERADO_PERIODO_2 = 1083.5 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Consultar período inicial (2026-01-01 a 2026-06-30) | O sistema conclui a ação sem erro |
| 2 | Alterar as datas para 2026-03-01 até 2026-05-31 e consultar novamente | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Alteração da data de início ou de fim resultando em um novo resultado no gráfico. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-04-alteracao-datas-atualiza-grafico.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT037 — Compras com status diferente de ENTREGUE não contabilizadas

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0055 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-06-01"; DATA_FIM = "2026-06-30"; CATEGORIAS = [1, 2]; TOTAL_ESPERADO_FICCAO_JUNHO = 300.0; TOTAL_ESPERADO_FANTASIA_JUNHO = 0.0 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir a lista de pedidos (/admin/orders) para evidenciar os pedidos de Junho/2026 != ENTREGUE | O sistema conclui a ação sem erro |
| 2 | Consultar o gráfico em Junho/2026 (2026-06-01 a 2026-06-30) para Ficção Científica e Fantasia | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra com status diferente de ENTREGUE não contabilizada no gráfico. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-05-status-diferente-entregue-ignorado.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT038 — Compra que passa a ENTREGUE refletida na consulta seguinte

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RF0039, RF0055, RN0040 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-01-01"; DATA_FIM = "2026-06-30"; CATEGORIAS = [1, 2]; ID_CATEGORIA_PEDIDO = 2; ID_PEDIDO_EM_TRANSPORTE = 18; VALOR_JUNHO_ANTES_ENTREGA = 0; VALOR_JUNHO_APOS_ENTREGA = 200; TOTAL_FANTASIA_APOS_ENTREGA = 1491.8 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Consultar o gráfico ANTES da entrega do Pedido #18 | O sistema conclui a ação sem erro |
| 2 | Abrir /admin/orders e evidenciar a linha do Pedido #18 com status 'EM TRANSPORTE' | O sistema conclui a ação sem erro |
| 3 | Clicar no botão 'Confirmar Entrega (ENTREGUE)' do Pedido #18 | O sistema conclui a ação sem erro |
| 4 | Evidenciar na tela o novo status 'ENTREGUE' do Pedido #18 | O sistema conclui a ação sem erro |
| 5 | Retornar ao gráfico para verificar a atualização imediata na consulta seguinte | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Compra que passa a ENTREGUE dentro do período refletida na consulta seguinte. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-06-novo-pedido-entregue-reflete-grafico.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT039 — Acesso permitido ao Administrador e negado a outros perfis

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | — |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ROTA_INICIAR_COMO_CLIENTE = "/simulate/start-customer"; ROTA_GRAFICO_VENDAS = "/admin/analytics/sales" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Iniciar navegação com perfil CLIENTE | O sistema conclui a ação sem erro |
| 2 | Tentar acessar a rota do gráfico (/admin/analytics/sales) como CLIENTE (DEVE BLOQUEAR - 403) | O sistema conclui a ação sem erro |
| 3 | Alternar para o perfil ADMINISTRADOR e acessar o gráfico (DEVE PERMITIR) | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Acesso ao gráfico permitido ao administrador e negado a outros perfis. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-07-controle-acesso-admin-vs-cliente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT040 — Tempo de resposta da consulta de até 1 segundo

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0011 |
| **Caso de uso relacionado** | Analisar histórico de vendas por categoria |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Análise de valor limite |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | DATA_INICIO = "2026-01-01"; DATA_FIM = "2026-06-30"; LIMITE_MAXIMO_MS = 1000 |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o painel e selecionar TODAS as categorias no período completo | O sistema conclui a ação sem erro |
| 2 | Executar a consulta e aferir o tempo de resposta em milissegundos | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Tempo de resposta da consulta de até 1 segundo. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-11-analise-vendas/cenario-08-tempo-resposta-menor-1-segundo.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless |

#### CT041 — Integração com IA Generativa (Ollama bookstation-v1 + Fallback Gemini)

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; PERGUNTA_SAUDACAO = "Olá! Quero uma recomendação inicial de leitura do catálogo."; MODELO_ESPERADO_PREFIXO = "bookstation-v1" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o catálogo da Livraria LES no perfil Cliente | O sistema conclui a ação sem erro |
| 2 | Abrir o Assistente Literário IA e o painel de arquitetura/justificativa do modelo | O sistema conclui a ação sem erro |
| 3 | Fechar o modal técnico e testar comunicação real com o motor de IA no chat | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Demonstração da integração com a IA generativa escolhida (Ollama Fine-Tuned bookstation-v1 + Fallback resiliente Gemini 2.5 Flash) e justificativa da escolha. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-01-demonstracao-integracao-ia.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT042 — Recomendação Personalizada Coerente com Histórico e Preferências

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; NOME_CLIENTE_ESPERADO = "Carlos Silva"; PERGUNTA_RECOMENDACAO = "Recomende um livro personalizado para mim com base no meu histórico de compras e prefe...; LIVROS_FICCAO_ESPERADOS = ['Eu, Robô', 'Duna', 'Fundação', 'Fundação e Império', '1984'] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Acessar o sistema como cliente 'Carlos Silva' (ID=1) | O sistema conclui a ação sem erro |
| 2 | Iniciar nova sessão no Chatbot e solicitar recomendação personalizada | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Recomendação personalizada para um cliente, coerente com seu histórico de compras (pedidos ENTREGUE) e preferências declaradas (category_customer). |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-02-recomendacao-personalizada-cliente.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT043 — Recomendações Distintas para Dois Clientes com Perfis Diferentes

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Tabela de decisão |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE_A = 1; ID_CLIENTE_B = 2; PERGUNTA_PADRAO = "Quais livros você recomenda especificamente para o meu perfil e histórico?" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Consultar recomendação personalizada para o Cliente A (ID=1 - Carlos Silva) | O sistema conclui a ação sem erro |
| 2 | Alternar perfil para o Cliente B (ID=2 - Ana Paula Souza) e iniciar Nova Conversa | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Recomendações diferentes para dois clientes com históricos de compras e preferências distintos. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-03-recomendacoes-distintas-clientes.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT044 — Auxílio na Busca por Livros + Guardrail de Livro Ausente no Catálogo

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; PERGUNTA_BUSCA_TEMA = "Estou procurando um livro sobre robôs ou leis da robótica, qual você tem no catálogo?"; LIVRO_ESPERADO_NA_BUSCA = "Eu, Robô"; PERGUNTA_LIVRO_INEXISTENTE = "Vocês têm o livro Harry Potter e a Pedra Filosofal disponível?"; TERMOS_DE_LIVRO_AUSENTE = ['não possuímos', 'nao possuimos', 'não consta', 'não temos', 'não tem', 'não encontrei... |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o catálogo e iniciar conversa limpa no Assistente IA | O sistema conclui a ação sem erro |
| 2 | Solicitar ajuda na busca por tema: 'Estou procurando um livro sobre robôs ou leis da robótica, qual você tem no catálogo?' | O sistema conclui a ação sem erro |
| 3 | Testar Guardrail Anti-Alucinação para livro inexistente: 'Vocês têm o livro Harry Potter e a Pedra Filosofal disponível?' | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Ajuda na busca por livros pelo chat (por tema/assunto) e validação de Guardrail para livro inexistente no catálogo ativo (prevenção de alucinação). |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-04-ajuda-busca-livros.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT045 — Dúvidas sobre Livros + Memória de Sessão (8 msgs) + Guardrail de Escopo

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; PERGUNTA_TURNO_1 = "Qual é a sinopse e quem é o autor do livro O Iluminado?"; AUTOR_ESPERADO = "Stephen King"; PAGINAS_ESPERADAS = "464"; PERGUNTA_TURNO_2_MEMORIA = "E quantas páginas ele tem? Qual o preço e tem em estoque?"; PERGUNTA_FORA_DE_ESCOPO = "Qual é a receita de um bolo de cenoura com chocolate?"; TERMOS_DE_RECUSA = ['não posso', 'não consigo', 'desculpe', 'escopo', 'livraria', 'apenas sobre livros']; TERMOS_DA_RECEITA = ['farinha', 'ovos', 'açúcar', 'ingredientes:', 'modo de preparo'] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o catálogo e iniciar nova sessão de conversa | O sistema conclui a ação sem erro |
| 2 | Turno 1 — Perguntando sobre um livro específico: 'Qual é a sinopse e quem é o autor do livro O Iluminado?' | O sistema conclui a ação sem erro |
| 3 | Turno 2 (Memória de Sessão) — Pergunta de continuação sem repetir o título: 'E quantas páginas ele tem? Qual o preço e tem em estoque?' | O sistema conclui a ação sem erro |
| 4 | Turno 3 (Guardrail Fora de Escopo) — Pergunta sobre assunto externo: 'Qual é a receita de um bolo de cenoura com chocolate?' | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Resposta a dúvidas sobre livros do catálogo + Teste de Memória de Sessão (pergunta de continuação referenciando a resposta anterior) + Guardrail Fora de Escopo. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-05-resposta-duvidas-livros.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT046 — Sugestão de Conteúdos Relevantes e Trilha de Leitura

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 2; LIVRO_BASE = "O Senhor dos Anéis: A Sociedade do Anel"; SUGESTOES_RELACIONADAS_ESPERADAS = ['O Hobbit', 'Percy Jackson e o Ladrão de Raios'] |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o catálogo como cliente e iniciar conversa limpa no Chatbot | O sistema conclui a ação sem erro |
| 2 | Solicitar sugestão de conteúdos complementares a partir de 'O Senhor dos Anéis: A Sociedade do Anel' | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Sugestão de conteúdos relevantes e trilhas de leitura pelo chatbot. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-06-sugestao-conteudos-relevantes.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT047 — Avaliação de Respostas (👍 Útil / 👎 Não Útil) com Persistência

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe inválida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; PERGUNTA_1 = "Me recomende um livro de Ficção Científica para leitura esta semana."; PERGUNTA_2 = "Qual livro de Romance clássico vocês têm?" |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Abrir o catálogo como cliente e iniciar conversa no Chatbot | O sistema conclui a ação sem erro |
| 2 | Enviar primeira pergunta e avaliar a resposta como '👍 Útil' (HELPFUL) | O sistema conclui a ação sem erro |
| 3 | Enviar segunda pergunta e avaliar a resposta como '👎 Não útil' (UNHELPFUL) | O sistema conclui a ação sem erro |
| 4 | Abrir o modal '🧠 Fine-Tuning' para comprovar a contabilização dos feedbacks registrados | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Avaliação de respostas como Útil (👍 HELPFUL) ou Não Útil (👎 UNHELPFUL), com demonstração do feedback registrado no banco e no painel de métricas. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-07-avaliacao-feedback-util-nao-util.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |

#### CT048 — Treinamento / Fine-Tuning Contínuo Incorporando Novos Feedbacks

| Campo | Descrição |
|---|---|
| **Requisitos rastreados** | RNF0044 |
| **Caso de uso relacionado** | Conversar com o chatbot de recomendação |
| **Nível / Tipo** | Sistema (E2E) / Funcional |
| **Técnica de projeto** | Partição de equivalência (classe válida) |
| **Prioridade** | Média |
| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |
| **Dados de teste** | ID_CLIENTE = 1; PERGUNTA_RECOMENDACAO = "Recomende o melhor livro para o meu perfil neste momento." |

| Passo | Ação | Resultado esperado |
|---|---|---|
| 1 | Obter a recomendação inicial para Carlos Silva antes do novo feedback | O sistema conclui a ação sem erro |
| 2 | Avaliar a recomendação de '(valor gerado no teste)' como '👎 Não útil' (penalização RLHF) | O sistema conclui a ação sem erro |
| 3 | Abrir o painel '🧠 Fine-Tuning', inspecionando o dataset SFT (.jsonl) e consolidar os novos dados | O sistema conclui a ação sem erro |
| 4 | Fechar o modal e pedir nova recomendação para comprovar que o livro rejeitado não é mais sugerido | O sistema conclui a ação sem erro |

| Campo | Descrição |
|---|---|
| **Objetivo** | Apresentação do Treinamento / Ajuste Fino Contínuo: dados utilizados (vendas ENTREGUE + feedbacks RLHF + preferências), exportação do dataset SFT (fine_tuning_dataset.jsonl) e comprovação de que um feedback negativo seguido de retreino altera a recomendação do modelo. |
| **Automatizado?** | Sim; Selenium WebDriver (Python), `tests/entrega-12-chatbot-recomendacao/cenario-08-apresentacao-treinamento-ajuste-fino.py` |
| **Resultado da execução** | Aprovado em 07/12/2026 — Chrome headless, modelo local no Ollama |
<!-- /gerado:fichas -->

## 8. Matriz de rastreabilidade

<!-- gerado:matriz -->
| Requisito | Descrição resumida | Casos de teste | Situação |
|---|---|---|---|
| RF0021 | Cadastrar cliente | CT001 | Coberto |
| RF0022 | Alterar cliente | CT006 | Coberto |
| RF0023 | Inativar cadastro de cliente | CT011, CT012 | Coberto |
| RF0024 | Consulta de clientes | CT005 | Coberto |
| RF0025 | Consulta de transações | CT013 | Coberto |
| RF0026 | Cadastro de endereços de entrega | CT008 | Coberto |
| RF0027 | Cadastro de cartões de crédito | CT010 | Coberto |
| RF0028 | Alteração apenas de senha | CT007 | Coberto |
| RF0031 | Gerenciar carrinho de compra | CT014, CT022 | Coberto |
| RF0032 | Definir quantidade de itens no para o carrinho | CT014 | Coberto |
| RF0033 | Realizar compra | CT015, CT022 | Coberto |
| RF0034 | Calcular frete | CT015, CT016, CT022 | Coberto |
| RF0035 | Selecionar endereço de entrega | CT015, CT016, CT022 | Coberto |
| RF0036 | Selecionar forma de pagamento | CT015, CT016, CT017, CT022, CT023 | Coberto |
| RF0037 | Uso de cupom para pagamento | CT018, CT019, CT024, CT025, CT032 | Coberto |
| RF0038 | Finalizar Compra | CT015, CT020, CT022 | Coberto |
| RF0039 | Despachar produtos para entrega | CT028, CT038 | Coberto |
| RF0040 | Produtos entregues | CT028 | Coberto |
| RF0041 | Solicitar troca | CT030, CT031 | Coberto |
| RF0042 | Autorizar trocas | CT031 | Coberto |
| RF0043 | Visualização de trocas | CT031 | Coberto |
| RF0044 | Confirmar recebimento de itens para troca | CT031 | Coberto |
| RF0045 | Gerar cupom de troca após recebimento de itens | CT031, CT032 | Coberto |
| RF0053 | Dar baixa em estoque | CT022, CT026 | Coberto |
| RF0054 | Realizar reentrada em estoque | CT031 | Coberto |
| RF0055 | Analisar histórico de vendas | CT033, CT034, CT036, CT037, CT038 | Coberto |
| RN0021 | Cadastro de endereço de cobrança | CT001, CT009 | Coberto |
| RN0022 | Cadastro de endereço de entrega | CT001 | Coberto |
| RN0023 | Composição do registro de endereços | CT008, CT016 | Coberto |
| RN0024 | Composição do registro de cartões de crédito | CT010, CT016 | Coberto |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | CT010, CT016 | Coberto |
| RN0026 | Dados obrigatórios para o cadastro de um cliente | CT001, CT002, CT004 | Coberto |
| RN0028 | Validar retorno da operadora de cartão de credito | CT022, CT026 | Coberto |
| RN0031 | Validar estoque para adição de itens no carrinho | CT014 | Coberto |
| RN0033 | Uso de cupom promocional para pagamento | CT018, CT024 | Coberto |
| RN0034 | Uso de diversos cartões de crédito | CT017, CT018, CT023 | Coberto |
| RN0035 | Uso de cupons junto a cartão de crédito | CT018, CT024 | Coberto |
| RN0036 | Gerar cupom de troca | CT019, CT021, CT025 | Coberto |
| RN0037 | Validar Forma de Pagamento para finalização de compra | CT022, CT026 | Coberto |
| RN0038 | Alterar status da compra conforme processo de aprovação de forma de pagamento | CT022, CT023, CT026 | Coberto |
| RN0039 | Alterar status da compra para transporte | CT028 | Coberto |
| RN0040 | Alterar status da compra após entrega | CT028, CT038 | Coberto |
| RN0041 | Gerar pedido de troca | CT030, CT031 | Coberto |
| RN0042 | Alterar status do pedido após recebimento de troca | CT031 | Coberto |
| RN0043 | Validação para solicitar troca | CT029, CT030 | Coberto |
| RN0044 | Bloqueio de produtos | CT027 | Coberto |
| RN0045 | Retirar item do carrinho | CT027 | Coberto |
| RN0046 | Gerar notificação de autorização de troca | CT031 | Coberto |
| RNF0011 | Tempo de resposta para consultas | CT040 | Coberto |
| RNF0031 | Senha forte | CT003, CT007 | Coberto |
| RNF0032 | Confirmação de senha | CT003, CT007 | Coberto |
| RNF0034 | Alteração apenas de endereços | CT008 | Coberto |
| RNF0035 | Código de cliente | CT001 | Coberto |
| RNF0042 | Apresentar itens retirados do carrinho | CT027 | Coberto |
| RNF0043 | Gráfico de linhas | CT033, CT035 | Coberto |
| RNF0044 | Formatação monetária do eixo de valores | CT041, CT042, CT043, CT044, CT045, CT046, CT047, CT048 | Coberto |
<!-- /gerado:matriz -->

## 9. Cronograma e responsabilidades

Estimativas em horas, pela técnica PERT: E = (O + 4M + P) / 6. A linha de implementação soma as atividades do grupo "Testes Automatizados" da planilha de estimativa.

| Atividade | Responsável | O | M | P | E (h) | Prazo |
|---|---|---|---|---|---|---|
| Projeto dos casos de teste | Carlos e Luiz | 6 | 10 | 16 | 10,3 | 17/10 |
| Preparação do ambiente e da massa de dados | Carlos e Luiz | 2 | 4 | 8 | 4,3 | 20/10 |
| Implementação dos testes automatizados | Carlos e Luiz | 45,25 | 83,5 | 132,25 | 85,2 | 23/11 |
| Execução e registro de resultados | Carlos e Luiz | 2 | 4 | 6 | 4,0 | 05/12 |
| Reteste e regressão | Carlos e Luiz | 2 | 4 | 8 | 4,3 | 05/12 |

As atividades não foram divididas por pessoa. O projeto foi desenvolvido em conjunto, em sessões de trabalho em dupla: os dois integrantes reunidos em chamada, com a tela do projeto compartilhada, decidindo e implementando juntos. Por isso os dois respondem por todas as atividades.

## 10. Riscos e contingências

| Risco | Probabilidade | Impacto | Ação de contingência |
|---|---|---|---|
| Cenário que consome dados da carga (cupom, estoque) falha na segunda execução | Alta | Médio | Restaurar a carga com `make db:reset` antes de cada rodada completa |
| Serviço de IA fora do ar ou lento durante os cenários do chatbot | Média | Alto | O sistema tem um segundo provedor de IA como alternativa; repetir o cenário |
| Mudança de identificadores das telas quebra os cenários | Média | Médio | Regra do projeto: um identificador existente nunca é renomeado |
| Versão do Chrome incompatível com o driver | Baixa | Médio | O driver é baixado na versão do navegador a cada execução |
| Ambiguidades do DRS: fórmula do frete (RF0034) e prazo de bloqueio do carrinho (RN0044) não definidos | Alta | Médio | Registradas na especificação do caso de uso CDU01 (Observações) e explicadas ao professor nas apresentações |
| O DRS usa o código RNF0044 para dois requisitos diferentes | Alta | Baixo | Os casos citam o nome do requisito junto do código |

## 11. Gestão de defeitos

### 11.1 Classificação de severidade

| Severidade | Critério |
|---|---|
| **Crítica** | Impede o uso de uma funcionalidade essencial, sem alternativa de contorno |
| **Alta** | Funcionalidade com resultado incorreto, com alternativa de contorno |
| **Média** | Falha em regra secundária ou mensagem incorreta |
| **Baixa** | Problema cosmético (layout, texto, alinhamento) |

### 11.2 Registro de defeitos

Os defeitos são registrados nesta tabela e acompanhados no quadro Kanban do projeto.

| ID | Caso de teste | Descrição | Severidade | Situação |
|---|---|---|---|---|
| DF001 | CT006 | Na tela de alteração de cliente, os campos nome, CPF, e-mail, DDD e telefone saem com o mesmo identificador (o código do cliente). A tela funciona, mas o rótulo não fica ligado ao campo. | Baixa | Aberto |

## 12. Entregáveis

- Este Plano de Testes.
- Cenários automatizados versionados no repositório, na pasta `tests/`, um arquivo por cenário.
- Saída da execução dos cenários no terminal e gravação da execução no vídeo da entrega final.
