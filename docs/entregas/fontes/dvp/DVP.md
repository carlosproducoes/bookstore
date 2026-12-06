---
titulo: Documento de Visão de Projeto
subtitulo: Livraria LES · E-commerce de livros com recomendação por inteligência artificial
autores: Carlos Gonçalves da Silva Neto · Luiz Felipe Pierre de Carvalho
versao: 1.1
data: 05/12/2026
---

# Documento de Visão de Projeto

## Histórico de Versões

| Data | Versão | Descrição | Autor | Revisor | Aprovado por |
|---|---|---|---|---|---|
| 12/09/2026 | 1.0 | Primeira versão do documento | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Luiz Felipe Pierre de Carvalho | Rodrigo Rocha Silva |
| 05/12/2026 | 1.1 | Revisão para a entrega final: documento conferido com o sistema construído | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Luiz Felipe Pierre de Carvalho | — |

## Página de Assinaturas

| Nome | Papel | Assinatura |
|---|---|---|
| Carlos Gonçalves da Silva Neto | Responsável (aluno) | |
| Luiz Felipe Pierre de Carvalho | Responsável (aluno) | |
| Rodrigo Rocha Silva | Aprovador (professor da disciplina) | |

## Índice

<!-- sumario -->

<!-- quebra -->

## Objetivo

Este documento apresenta a visão do projeto **Livraria LES**: o problema que o sistema resolve, o escopo, os requisitos de alto nível e a arquitetura adotada, descrita pelas visões de casos de uso, lógica, implantação, implementação e dados. Ele serve de referência comum para a equipe e para o professor durante o desenvolvimento.

### Escopo

O documento cobre o sistema de comércio eletrônico de livros desenvolvido na disciplina Laboratório de Engenharia de Software, da FATEC Mogi das Cruzes, no 2º semestre de 2026. Ele descreve o que será construído e como o sistema é organizado. O detalhamento de cada requisito fica no documento de requisitos, e o detalhamento do caso de uso de vendas fica na especificação de caso de uso.

### Referências

| Documento | Versão e data | Autor |
|---|---|---|
| Documento de Requisitos — E-commerce de Livros, LES 2º semestre de 2026 | 0.7, de 10/08/2026 | Rodrigo Rocha Silva |
| Lista de entregas da disciplina, 2º semestre de 2026 | — | Rodrigo Rocha Silva |
| Modelo de dados da Livraria LES | — | Equipe do projeto |
| Padrão de interface da Livraria LES | — | Equipe do projeto |
| Planilha de estimativa de esforço da Livraria LES | 05/09/2026 | Equipe do projeto |

## Necessidades de Negócio

Uma livraria que vende só no balcão atende apenas quem está perto da loja e no horário em que ela está aberta. Para vender livros físicos pela internet, a livraria precisa de:

- um cadastro de clientes com endereços de entrega e de cobrança e cartões de crédito;
- um processo de compra que aceite mais de um cartão e cupons no mesmo pedido;
- controle do estoque, para não vender um livro que não existe;
- acompanhamento do pedido, do pagamento até a entrega, e um processo de troca;
- informação gerencial sobre as vendas, para decidir o que comprar e promover;
- ajuda ao cliente para escolher um livro entre muitos títulos.

## Objetivo do Projeto

Construir uma aplicação web em que:

1. o cliente se cadastra, mantém seus endereços e cartões, monta um carrinho, finaliza a compra e acompanha os pedidos;
2. o cliente solicita a troca de um item e recebe um cupom de troca quando a livraria recebe o item de volta;
3. o administrador consulta clientes, despacha pedidos, confirma entregas e conduz as trocas;
4. o estoque é reservado no carrinho, baixado na venda e reposto na troca;
5. o administrador analisa o histórico de vendas por categoria em um gráfico de linhas, por período;
6. o cliente recebe recomendações de livros de um chatbot com IA generativa.

O projeto termina na entrega final da disciplina, em 05/12/2026.

## Declaração Preliminar de Escopo

### Descrição

A Livraria LES é uma loja virtual de livros físicos, com dois perfis de uso: **cliente** e **administrador**. O sistema atende os grupos do documento de requisitos: cadastro de clientes, gerenciamento de vendas eletrônicas, controle de estoque, análise de vendas e recomendação com IA.

Limites do escopo, definidos com o professor:

- o sistema não tem tela de login; o perfil e o cliente em uso são escolhidos na própria interface;
- só o cadastro de clientes tem telas de inclusão, alteração, consulta e inativação;
- livros, categorias, grupos de precificação, estoque, cupons e demais dados entram por scripts de banco;
- o pagamento com cartão é simulado: não há integração com operadora de cartão;
- o frete é calculado pelo próprio sistema, sem integração com transportadora.

### Produtos a serem entregues

| Produto | Descrição |
|---|---|
| Apresentação do projeto | Slides com tema, escopo e tecnologias, atualizados a cada entrega |
| Protótipo navegável | Telas em HTML, sem back-end, para validar os fluxos |
| Estimativa de esforço | Planilha de estimativa em três pontos |
| Documento de Visão de Projeto | Este documento |
| Especificação de caso de uso | Caso de uso de gestão de vendas |
| Plano de testes | Casos de teste dos fluxos de venda |
| Aplicação web | Código-fonte, scripts de criação e de população do banco |
| Cenários de teste automatizados | Roteiros em Python com Selenium, executados no navegador |
| Entrega final | Apresentação, vídeo de demonstração e instruções de ambiente |

### Requisitos

Os requisitos abaixo são os do Documento de Requisitos, que traz a descrição completa de cada um. Aqui eles aparecem pelo código e pelo nome.

#### Requisitos Funcionais

| Código | Nome | Grupo |
|---|---|---|
| RF0011 | Cadastrar livro | Cadastro de Livros |
| RF0012 | Inativar cadastro de livro | Cadastro de Livros |
| RF0013 | Inativar livro de forma automática | Cadastro de Livros |
| RF0014 | Alterar cadastro de livro | Cadastro de Livros |
| RF0015 | Consulta de livros | Cadastro de Livros |
| RF0016 | Ativar cadastro de livros | Cadastro de Livros |
| RF0021 | Cadastrar cliente | Cadastro de Clientes |
| RF0022 | Alterar cliente | Cadastro de Clientes |
| RF0023 | Inativar cadastro de cliente | Cadastro de Clientes |
| RF0024 | Consulta de clientes | Cadastro de Clientes |
| RF0025 | Consulta de transações | Cadastro de Clientes |
| RF0026 | Cadastro de endereços de entrega | Cadastro de Clientes |
| RF0027 | Cadastro de cartões de crédito | Cadastro de Clientes |
| RF0028 | Alteração apenas de senha | Cadastro de Clientes |
| RF0031 | Gerenciar carrinho de compra | Gerenciar Vendas Eletrônicas |
| RF0032 | Definir quantidade de itens no para o carrinho | Gerenciar Vendas Eletrônicas |
| RF0033 | Realizar compra | Gerenciar Vendas Eletrônicas |
| RF0034 | Calcular frete | Gerenciar Vendas Eletrônicas |
| RF0035 | Selecionar endereço de entrega | Gerenciar Vendas Eletrônicas |
| RF0036 | Selecionar forma de pagamento | Gerenciar Vendas Eletrônicas |
| RF0037 | Uso de cupom para pagamento | Gerenciar Vendas Eletrônicas |
| RF0038 | Finalizar Compra | Gerenciar Vendas Eletrônicas |
| RF0039 | Despachar produtos para entrega | Gerenciar Vendas Eletrônicas |
| RF0040 | Produtos entregues | Gerenciar Vendas Eletrônicas |
| RF0041 | Solicitar troca | Gerenciar Vendas Eletrônicas |
| RF0042 | Autorizar trocas | Gerenciar Vendas Eletrônicas |
| RF0043 | Visualização de trocas | Gerenciar Vendas Eletrônicas |
| RF0044 | Confirmar recebimento de itens para troca | Gerenciar Vendas Eletrônicas |
| RF0045 | Gerar cupom de troca após recebimento de itens | Gerenciar Vendas Eletrônicas |
| RF0051 | Realizar entrada em estoque | Controle de estoque |
| RF0052 | Calcular valor de venda | Controle de estoque |
| RF0053 | Dar baixa em estoque | Controle de estoque |
| RF0054 | Realizar reentrada em estoque | Controle de estoque |
| RF0055 | Analisar histórico de vendas | Análise |
| RF0056 | Filtrar período de análise de vendas | Análise |
| RF0057 | Selecionar categorias para comparação | Análise |
| RF0058 | Exportar dados do gráfico de vendas | O sistema deve possibilitar que o administrador exporte os dados apresentados no gráfico gerencial (período, categoria e valor de venda) em formato de planilha. <br> • |

#### Requisitos Não Funcionais

| Código | Nome | Grupo |
|---|---|---|
| RNF0011 | Tempo de resposta para consultas | Geral |
| RNF0012 | Log de transação | Geral |
| RNF0021 | Código de livro | Cadastro de Livros |
| RNF0013 | Cadastro de domínios | Cadastro de Livros |
| RNF0031 | Senha forte | Cadastro de Clientes |
| RNF0032 | Confirmação de senha | Cadastro de Clientes |
| RNF0033 | Senha criptografada | Cadastro de Clientes |
| RNF0034 | Alteração apenas de endereços | Cadastro de Clientes |
| RNF0035 | Código de cliente | Cadastro de Clientes |
| RNF0042 | Apresentar itens retirados do carrinho | Gerenciar Vendas Eletrônicas |
| RNF0043 | Gráfico de linhas | Análise |
| RNF0044 | Formatação monetária do eixo de valores | Análise |
| RNF0045 | Legenda do gráfico | Análise |
| RNF0046 | Interatividade do gráfico | Análise |
| RNF0044 | Recomendação com IA Generativa | Recomendação pesonalizada |
| RNF0064 | Data de entrada | Controle de estoque |

#### Regras de Negócio

| Código | Nome | Grupo |
|---|---|---|
| RN0011 | Dados obrigatórios para o cadastro de um livro | Cadastro de Livros |
| RN0012 | Associação com categorias | Cadastro de Livros |
| RN0013 | Definindo valor de venda | Cadastro de Livros |
| RN0014 | Validar margem de lucro | Cadastro de Livros |
| RN0015 | Associar motivo de inativação | Cadastro de Livros |
| RN0016 | Associar motivo de inativação automática | Cadastro de Livros |
| RN0017 | Associar motivo de ativação | Cadastro de Livros |
| RN0021 | Cadastro de endereço de cobrança | Cadastro de Clientes |
| RN0022 | Cadastro de endereço de entrega | Cadastro de Clientes |
| RN0023 | Composição do registro de endereços | Cadastro de Clientes |
| RN0024 | Composição do registro de cartões de crédito | Cadastro de Clientes |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | Cadastro de Clientes |
| RN0026 | Dados obrigatórios para o cadastro de um cliente | Cadastro de Clientes |
| RN0027 | Ranking de cliente | Cadastro de Clientes |
| RN0028 | Validar retorno da operadora de cartão de credito | Cadastro de Clientes |
| RN0031 | Validar estoque para adição de itens no carrinho | Gerenciar Vendas Eletrônicas |
| RN0032 | Validar estoque para compra | Gerenciar Vendas Eletrônicas |
| RN0033 | Uso de cupom promocional para pagamento | Gerenciar Vendas Eletrônicas |
| RN0034 | Uso de diversos cartões de crédito | Gerenciar Vendas Eletrônicas |
| RN0035 | Uso de cupons junto a cartão de crédito | Gerenciar Vendas Eletrônicas |
| RN0036 | Gerar cupom de troca | Gerenciar Vendas Eletrônicas |
| RN0037 | Validar Forma de Pagamento para finalização de compra | Gerenciar Vendas Eletrônicas |
| RN0038 | Alterar status da compra conforme processo de aprovação de forma de pagamento | Gerenciar Vendas Eletrônicas |
| RN0039 | Alterar status da compra para transporte | Gerenciar Vendas Eletrônicas |
| RN0040 | Alterar status da compra após entrega | Gerenciar Vendas Eletrônicas |
| RN0041 | Gerar pedido de troca | Gerenciar Vendas Eletrônicas |
| RN0042 | Alterar status do pedido após recebimento de troca | Gerenciar Vendas Eletrônicas |
| RN0043 | Validação para solicitar troca | Gerenciar Vendas Eletrônicas |
| RN0044 | Bloqueio de produtos | Gerenciar Vendas Eletrônicas |
| RN0045 | Retirar item do carrinho | Gerenciar Vendas Eletrônicas |
| RN0046 | Gerar notificação de autorização de troca | Gerenciar Vendas Eletrônicas |
| RN0050 | Validar dados de estoque | Controle de estoque |
| RN0051 | Definir valor de item com diferentes custos | Controle de estoque |
| RN0061 | Quantidade de itens | Controle de estoque |
| RN0062 | Valor de custo | Controle de estoque |
| RN0071 | Granularidade do período | ANÁLISE |
| RN0072 | Período mínimo e máximo de análise | ANÁLISE |
| RN0073 | Categorias sem vendas no período | ANÁLISE |
| RN0074 | Consideração de status para o cálculo | ANÁLISE |

## Premissas

1. O sistema não tem login. A autenticação está fora do escopo da disciplina.
2. Só o cadastro de clientes tem telas de manutenção. Os demais cadastros são carregados por scripts.
3. Toda tabela do banco tem um script de criação e um script de população, mesmo quando não há tela para ela.
4. O banco de dados é a fonte da verdade: as classes de entidade seguem as tabelas, e a aplicação não altera a estrutura do banco ao iniciar.
5. O ambiente de execução é montado com Docker, para que o sistema rode da mesma forma na máquina dos alunos e na do professor.
6. O chatbot depende de um serviço de IA generativa. Se o serviço estiver fora do ar, o restante do sistema continua funcionando.
7. As demonstrações são feitas em um navegador Chrome em computador de mesa.
8. A equipe tem dois integrantes, e os prazos são os da lista de entregas da disciplina.

## Influência das Partes Interessadas

| Parte interessada | Papel | Interesse | Influência |
|---|---|---|---|
| Rodrigo Rocha Silva | Professor da disciplina; faz o papel de cliente contratante | Define os requisitos, os prazos e os critérios de aceite; avalia cada entrega | Alta |
| Carlos Gonçalves da Silva Neto | Aluno; análise, desenvolvimento e testes | Entregar o sistema no prazo e com os requisitos atendidos | Alta |
| Luiz Felipe Pierre de Carvalho | Aluno; análise, desenvolvimento e testes | Entregar o sistema no prazo e com os requisitos atendidos | Alta |
| Cliente da livraria (papel simulado) | Usuário final que compra livros | Comprar com facilidade, acompanhar o pedido e trocar um item | Média: orienta as telas e os fluxos |
| Administrador da livraria (papel simulado) | Usuário final que opera a loja | Controlar vendas, trocas e estoque e analisar as vendas | Média: orienta as telas administrativas |

O cliente e o administrador são papéis simulados no contexto da disciplina: não há uma livraria real contratando o projeto.

## Representação Arquitetural

A Livraria LES é uma aplicação web em uma única unidade de implantação, feita com Spring Boot. O navegador faz as requisições; os controladores do Spring MVC recebem cada requisição e chamam um caso de uso; o caso de uso aplica as regras de negócio e usa os repositórios do Spring Data JPA para ler e gravar no MySQL. As páginas são montadas no servidor com Thymeleaf. O chatbot chama um serviço de IA generativa por HTTP.

![Figura 1 — Representação arquitetural](../../out/diagramas/arquitetura.png)

O código é organizado por funcionalidade (*Package by Feature*): cada pacote de negócio reúne os próprios controladores, casos de uso, repositórios e entidades. O pacote `core` guarda o que é comum a todos: configuração, tratamento de erros, auditoria e formatação para as telas.

![Figura 2 — Pacotes por funcionalidade e dependências](../../out/diagramas/pacotes.png)

### Restrições Arquiteturais

1. Linguagem Java 17.
2. Framework Spring Boot, com Spring WebMVC, Spring Data JPA e Spring Security Crypto (só para a criptografia da senha).
3. Páginas com Thymeleaf, HTML5, CSS e JavaScript, servidas pela própria aplicação; nenhum arquivo de script ou estilo é carregado de outro site.
4. Banco de dados MySQL 8.4, executado em Docker.
5. Build com Maven.
6. Testes automatizados em Python 3 com Selenium WebDriver, executados no navegador.
7. A estrutura do banco é criada só pelos scripts de `database/create/`; a aplicação apenas valida a estrutura ao iniciar.

### Objetivos e Restrições Arquiteturais

Requisitos que mais influenciam a arquitetura:

- **RNF0011 — Tempo de resposta para consultas:** toda consulta deve responder em até 1 segundo. Os filtros das consultas são aplicados no banco, e a agregação do gráfico de vendas é feita em SQL.
- **RNF0012 — Log de transação:** toda operação de escrita registra data, hora, responsável e os dados alterados. Um serviço único de auditoria (`core.audit`) é chamado pelos casos de uso.
- **RNF0033 — Senha criptografada:** a senha é gravada com hash, pelo Spring Security Crypto.
- **RNF0013 — Cadastro de domínios:** os dados de domínio entram por scripts de implantação, em `database/populate/`.
- **Recomendação com IA generativa:** a chamada à IA fica isolada no pacote `chat`, com tempo limite e um segundo provedor como alternativa.

Objetivos de projeto:

1. Uma regra de negócio fica em um único lugar: um caso de uso por operação.
2. Controladores não acessam repositórios para aplicar regras; eles chamam casos de uso.
3. Uma funcionalidade nova entra como um pacote novo, sem alterar a estrutura dos outros.
4. Todas as telas usam o mesmo layout e os mesmos componentes de interface.

## Visão de Use Case

Os casos de uso foram agrupados pelos dois atores humanos, cliente e administrador. A IA generativa é um ator de apoio, usado só pelo chatbot.

### Diagrama de Casos de Uso Geral

![Figura 3 — Diagrama de casos de uso geral](../../out/diagramas/casos-de-uso.png)

### Descrição dos Casos de Uso Arquiteturalmente Significativos

| Caso de uso | Ator | Por que é significativo |
|---|---|---|
| Manter cadastro de cliente | Cliente e administrador | Único cadastro com telas completas. Define o padrão de formulário, validação, mensagens e auditoria seguido pelo resto do sistema. |
| Gerenciar carrinho de compras | Cliente | Reserva o estoque por tempo limitado e libera a reserva quando o prazo vence. |
| Realizar compra | Cliente | Reúne o maior número de regras: frete, endereço, cupons, vários cartões, validação do pagamento e baixa do estoque, em uma única transação. |
| Gerenciar vendas | Administrador | Controla a mudança de status do pedido, de aprovado a entregue. |
| Solicitar e gerenciar trocas | Cliente e administrador | Percorre vários status, gera cupom de troca e pode devolver o item ao estoque. |
| Analisar histórico de vendas por categoria | Administrador | Consulta agregada por período, com o limite de 1 segundo de resposta. |
| Conversar com o chatbot de recomendação | Cliente | Única integração com um serviço externo. |

## Visão de Lógica

O sistema tem três camadas lógicas, repetidas dentro de cada pacote de funcionalidade:

| Camada | Subpacotes | Responsabilidade |
|---|---|---|
| Apresentação | `controllers`, `dtos` e os templates Thymeleaf | Receber a requisição, validar o formato dos dados e montar a página |
| Negócio | `usecases` e `entities` | Aplicar as regras de negócio e representar os conceitos do domínio |
| Persistência | `repositories` | Ler e gravar as entidades no banco |

Os diagramas desta seção mostram as classes do fluxo de venda, o mais significativo do sistema.

### Camada de Apresentação

Cada controlador atende um grupo de rotas e devolve um template Thymeleaf ou, nas chamadas feitas por JavaScript, uma resposta em JSON. Todos os templates usam os fragmentos de layout e de componentes (`fragments/layout.html` e `fragments/ui.html`). Os dados da compra em andamento (endereço, cupons e cartões escolhidos) ficam em um objeto de sessão, `CheckoutSession`.

<!-- paisagem -->

![Figura 4 — Camada de apresentação do fluxo de venda](../../out/diagramas/classes-apresentacao.png)

<!-- retrato -->

### Camada de Negócio

A camada de negócio tem dois tipos de classe: os casos de uso, que executam uma operação cada, e as entidades, que representam os conceitos do domínio. Os erros de regra de negócio são sinalizados por exceção e viram mensagem na tela; um recurso inexistente vira a página de erro única do sistema.

![Figura 5 — Camada de negócio do fluxo de venda](../../out/diagramas/classes-negocio.png)

#### Pacote Controller

No lugar de um pacote de controle genérico, o projeto usa os subpacotes `usecases`. Cada classe tem um método público `execute` e o nome da operação: `AddBookToCart`, `CreateOrder`, `UpdateOrderStatus`, `RequestExchange`, `ManageExchange`. O caso de uso coordena os repositórios, aplica as regras de negócio dentro de uma transação e registra a auditoria.

#### Pacote Model

O modelo fica nos subpacotes `entities`: `Customer`, `Book`, `Cart`, `Order`, `OrderItem`, `OrderPayment`, `Exchange`, `PromotionalCoupon`, `ExchangeCoupon`, `InventoryEntry`, entre outras. Cada entidade corresponde a uma tabela, e cada atributo tem o nome da coluna. Os valores de domínio, como tipo de telefone e tipo de residência, são enumerações.

### Camada de Persistência

Cada entidade que precisa ser consultada ou gravada tem uma interface de repositório que estende `JpaRepository`, do Spring Data JPA. As consultas com filtro e as agregações são declaradas nessas interfaces.

<!-- quebra -->

![Figura 6 — Camada de persistência do fluxo de venda](../../out/diagramas/classes-persistencia.png)

### Realização dos Casos de Uso Significativos

A Figura 7 mostra a realização de **Realizar compra**, a partir do momento em que o cliente confirma o pedido: o controlador recebe a requisição, o caso de uso `CreateOrder` valida endereço, cupons e cartões, grava o pedido com o status EM PROCESSAMENTO, valida o pagamento, dá baixa no estoque e registra a auditoria.

<!-- paisagem -->

![Figura 7 — Realização do caso de uso Realizar compra](../../out/diagramas/sequencia-finalizar-compra.png)

<!-- retrato -->

## Visão de Implantação

O sistema roda em dois containers Docker, definidos em `docker-compose.yml`: `bookstore-app`, com a aplicação Spring Boot na porta 8080, e `bookstore-mysql`, com o MySQL 8.4. Os dados do banco ficam em um volume. O chatbot usa um modelo de IA executado pelo Ollama na máquina hospedeira e, como alternativa, a API do Gemini pela internet. O usuário acessa o sistema pelo navegador.

![Figura 8 — Visão de implantação](../../out/diagramas/implantacao.png)

| Nó | Conteúdo | Porta |
|---|---|---|
| Navegador | Páginas HTML, CSS e JavaScript | — |
| Container `bookstore-app` | Aplicação Spring Boot (Java 17) | 8080 |
| Container `bookstore-mysql` | MySQL 8.4, com volume de dados | 3306 no container, 3308 na máquina |
| Máquina hospedeira | Ollama, com o modelo de recomendação | 11434 |
| Serviço externo | API do Gemini | 443 |

## Visão de Implementação

O repositório é organizado assim:

| Pasta | Conteúdo |
|---|---|
| `src/main/java/br/com/fatecmogidascruzes/bookstore/` | Código Java, um pacote por funcionalidade |
| `src/main/resources/templates/` | Páginas e fragmentos Thymeleaf |
| `src/main/resources/static/` | CSS, JavaScript e dependências de front-end servidas localmente |
| `database/create/` e `database/populate/` | Scripts de criação e de população, um par por tabela |
| `tests/` | Cenários de teste em Python com Selenium, uma pasta por entrega |
| `docs/` | Requisitos, modelo de dados, padrão de interface e documentos das entregas |

Pacotes da aplicação:

| Pacote | Responsabilidade |
|---|---|
| `customer` | Cadastro de clientes, endereços, cartões e senha |
| `catalog` | Livros, categorias, grupos de precificação e estoque |
| `checkout` | Carrinho, cupons, frete e dados da compra em andamento |
| `order` | Pedidos, pagamentos, mudança de status e trocas |
| `analytics` | Histórico de vendas por categoria |
| `chat` | Chatbot de recomendação e integração com a IA |
| `home` | Página inicial e escolha de perfil |
| `styleguide` | Página de referência dos componentes de interface |
| `core` | Configuração, tratamento de erros, auditoria e formatação para as telas |

O build é feito pelo Maven, e os comandos do dia a dia ficam no `Makefile`.

## Visão de Dados

O banco tem 30 tabelas, descritas no modelo de dados do projeto. Os nomes são em inglês, no plural, e seguem a ordem de dependência (`customers`, `customer_addresses`, `customer_cards`). CPF, CEP, telefone e número de cartão são gravados só com dígitos. A Figura 9 mostra as tabelas agrupadas por módulo, com as chaves primárias e estrangeiras; as demais colunas estão no modelo de dados.

<!-- paisagem -->

![Figura 9 — Diagrama entidade-relacionamento](../../out/diagramas/der.png)

<!-- retrato -->

## Tamanho e Performance

O sistema é um projeto acadêmico, usado em demonstrações por poucos usuários ao mesmo tempo. O volume de dados é o dos scripts de população: dezenas de clientes e livros e algumas centenas de pedidos.

O requisito que orienta o desempenho é o **RNF0011**: toda consulta deve responder em até 1 segundo. Para isso:

- os filtros das consultas são aplicados no banco, e não na aplicação;
- o gráfico de vendas recebe os valores já somados por categoria e por mês;
- as chaves primárias e estrangeiras de todas as tabelas são indexadas pelo MySQL.

A chamada à IA generativa não é uma consulta ao banco e tem um tempo limite próprio; quando o limite é atingido, o chatbot avisa o cliente e o restante do sistema não é afetado.

## Qualidade

- **Confiabilidade:** a criação do pedido, com pagamento e baixa de estoque, acontece em uma única transação; se uma etapa falha, nada é gravado.
- **Integridade dos dados:** a aplicação valida a estrutura do banco ao iniciar e não a altera; as regras de domínio são conferidas no caso de uso, e os relacionamentos, por chaves estrangeiras no banco.
- **Rastreabilidade:** toda operação de escrita é registrada na auditoria, com data, hora, responsável e os dados alterados.
- **Segurança:** a senha tem regra de senha forte, confirmação e é gravada com hash. O número do cartão é exibido mascarado.
- **Usabilidade:** todas as telas seguem o mesmo padrão de interface, com rótulo visível e mensagem de erro junto ao campo. O padrão é conferido por um comando de verificação (`make ui-check`).
- **Testabilidade:** os cenários de cada entrega são automatizados com Selenium e executados no navegador, um arquivo por cenário.

## Cronograma Macro

| Resultado | Prazo |
|---|---|
| 1. Apresentação do projeto | 18/08/2026 |
| 2. Apresentação do protótipo funcional | 25/08/2026 |
| 3. Apresentação atualizada | 25/08/2026 |
| 4. Estimativa de esforço | 05/09/2026 |
| 5. Documento de Visão de Projeto | 12/09/2026 |
| 6. Apresentação do CRUD completo de clientes | 22/09/2026 |
| 7. Especificação de caso de uso: gestão de vendas | 29/09/2026 |
| 8. Apresentação da implementação: criação de pedido | 06/10/2026 |
| 9. Plano de testes | 17/10/2026 |
| 10. Implementação do caso de uso Gerenciar Vendas Eletrônicas | 20/10/2026 |
| 11. Análise de vendas: gráfico de linhas por categoria | 10/11/2026 |
| 12. Chatbot de recomendação com IA generativa | 23/11/2026 |
| 13. Entrega final do projeto | 05/12/2026 |

Os prazos são os da lista de entregas da disciplina e podem ser alterados pelo professor.

## Referências (Finais)

1. SILVA, Rodrigo Rocha. Documento de Requisitos — E-commerce de Livros, LES 2º semestre de 2026. Versão 0.7, 10/08/2026.
2. SILVA, Rodrigo Rocha. Lista de entregas da disciplina Laboratório de Engenharia de Software, 2º semestre de 2026.
3. Equipe do projeto. Modelo de dados da Livraria LES.
4. Equipe do projeto. Padrão de interface da Livraria LES.
5. Documentação do Spring Boot: https://docs.spring.io/spring-boot/
6. Documentação do Thymeleaf: https://www.thymeleaf.org/documentation.html
7. Manual de referência do MySQL 8.4: https://dev.mysql.com/doc/refman/8.4/en/
8. Documentação do Selenium: https://www.selenium.dev/documentation/
