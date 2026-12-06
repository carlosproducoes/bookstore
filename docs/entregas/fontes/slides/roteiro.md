---
titulo: Livraria LES
subtitulo: E-commerce de livros com recomendação por inteligência artificial
autores: Carlos Gonçalves da Silva Neto · Luiz Felipe Pierre de Carvalho
data: 2º semestre de 2026
---

# Entrega 1 — Apresentação do projeto

18 de agosto de 2026 · Tema e escopo, tecnologias a serem utilizadas

## Tema e escopo

**Tema:** loja virtual que vende livros físicos, com entrega no endereço do cliente.

**Quem usa:** o cliente, que compra e acompanha os pedidos, e o administrador, que gerencia vendas, trocas e estoque.

**O que o sistema faz**

- Cadastro de clientes, com endereços de entrega e de cobrança e cartões de crédito
- Carrinho e compra com um ou mais cartões, cupons promocionais e cupons de troca
- Acompanhamento do pedido, da aprovação do pagamento até a entrega
- Solicitação de troca, com geração de cupom e retorno do item ao estoque
- Análise do histórico de vendas por categoria, em gráfico de linhas
- Recomendação de livros por um chatbot com IA generativa

Notas: O escopo segue os grupos do documento de requisitos: cadastro de clientes, vendas eletrônicas, controle de estoque, análise e recomendação com IA. O cadastro de livros não tem tela; os dados entram por scripts de banco.

## Tecnologias a serem utilizadas

<!-- fonte: 18 -->
| Item | Tecnologia planejada |
|---|---|
| Front-end | HTML, CSS e JavaScript · Thymeleaf · jQuery · Tailwind CSS |
| Back-end | Java · Spring |
| IA para recomendação de produtos | Gemini |
| Ferramenta de IA para o desenvolvimento | Gemini (Antigravity) |
| Automação de testes funcionais | Selenium |
| SGBD | MySQL |

Notas: Esta tabela é o planejamento de agosto e é a origem da coluna "Planejado" na comparação da entrega final. Não atualizar com o que foi usado de fato.

# Entrega 3 — Protótipo funcional

25 de agosto de 2026 · Objetivo, Kanban atualizado e telas do protótipo apresentado

## Objetivo da entrega

Apresentar o **protótipo navegável** do e-commerce, antes de qualquer código de back-end, para validar as telas e os fluxos com o professor.

- **Cliente:** cadastro e alteração de dados, carrinho, compra com cupons e mais de um cartão, endereço de entrega, pedidos, troca, cupons e chatbot
- **Administrador:** consulta de clientes e pedidos, alteração de status de pedidos e trocas, gráfico de análise de vendas
- **Como foi feito:** HTML, Tailwind CSS e jQuery, sem back-end; os dados são simulados e ficam guardados no navegador

Notas: O protótipo está na pasta prototipo/ do repositório. O chatbot devolve uma resposta fixa; a IA só entra na Entrega 12.

## Kanban

<!-- kanban: 3 -->

Notas: O quadro é desenhado a partir do retrato "Entrega 3" de docs/kanban.md. Done: tema, escopo e tecnologias (9 cards), slides das duas apresentações (2) e o protótipo (27).

## Protótipo: entrada e catálogo

![Seleção de perfil: cliente ou administrador](img/entrega-02-01-selecao-de-perfil.png)
![Catálogo com filtros de busca](img/entrega-02-02-catalogo.png)

## Protótipo: chatbot e carrinho

![Assistente de livros com recomendação simulada](img/entrega-02-03-chatbot.png)
![Carrinho com reserva temporária dos itens](img/entrega-02-04-carrinho.png)

## Protótipo: checkout e pedido

![Checkout: endereço, cupons e cartões](img/entrega-02-05-checkout.png)
![Pedido do cliente: linha do tempo, cancelamento e troca](img/entrega-02-06-pedido-do-cliente.png)

## Protótipo: troca e cupons

![Solicitação de troca e fluxo de status](img/entrega-02-07-troca.png)
![Cupons de troca e promocionais do cliente](img/entrega-02-08-cupons.png)

## Protótipo: clientes (administrador)

![Cadastro de cliente](img/entrega-02-09-cadastro-de-cliente.png)
![Consulta de clientes com filtros](img/entrega-02-10-clientes.png)

## Protótipo: cliente e pedido (administrador)

![Detalhes do cliente, com a ação de inativar](img/entrega-02-11-detalhes-do-cliente.png)
![Pedido: alteração de status](img/entrega-02-12-pedido-adm.png)

## Protótipo: trocas e análise (administrador)

![Trocas: autorizar, negar e confirmar recebimento](img/entrega-02-13-trocas-adm.png)
![Histórico de vendas por categoria](img/entrega-02-14-dashboard.png)

# Entrega 6 — CRUD de clientes

22 de setembro de 2026 · Cadastrar, consultar, alterar, inativar e excluir, demonstrados por testes automatizados

## Objetivo da entrega

Apresentar o **CRUD completo de clientes** funcionando, demonstrado por testes automatizados.

- **Operações:** cadastrar, consultar, alterar, inativar e excluir
- **Cobertura:** todos os requisitos funcionais de manutenção de dados do cliente, com o fluxo principal e as principais validações de cada operação
- **Também nesta entrega:** endereços de entrega e de cobrança, cartões de crédito com um preferencial e alteração só da senha
- **Parciais:** o ranking do cliente é exibido, mas não é calculado; o cadastro de clientes não grava log de transação

## Kanban

<!-- kanban: 6 -->

## CRUD de clientes: requisitos por operação

<!-- fonte: 14 -->
| Operação | Requisitos funcionais | Regras de negócio | Requisitos não funcionais |
|---|---|---|---|
| Cadastrar | RF0021 | RN0021, RN0022, RN0023, RN0026 | RNF0031, RNF0032, RNF0033, RNF0035 |
| Consultar | RF0024, RF0025 | — | — |
| Alterar | RF0022, RF0028 | RN0026 | RNF0031, RNF0032, RNF0034 |
| Endereços e cartões | RF0026, RF0027 | RN0021 a RN0025 | RNF0034 |
| Inativar e excluir | RF0023 | — | — |

**Inativar** mantém o cadastro, com o status INATIVO. **Excluir** remove o cadastro e só é oferecido para um cliente já inativo.

Notas: Parciais nesta entrega: RN0027 (o ranking é exibido, mas não é calculado) e RNF0012 (o cadastro de clientes não grava log de transação).

## Regras de negócio da entrega

<!-- gerado:regras-6 -->
<!-- fonte: 10 -->
| Regra do DRS | Nome | Como o sistema aplica | Situação no sistema | Cenários |
|---|---|---|---|---|
| RN0021 | Cadastro de endereço de cobrança | O cadastro sempre cria um endereço de cobrança e o servidor impede excluir o último. | Implementado | 01, 09 |
| RN0022 | Cadastro de endereço de entrega | Mesma garantia, para o tipo entrega. | Implementado | 01 |
| RN0023 | Composição do registro de endereços | Campos obrigatórios validados no servidor; País é fixo em "Brasil". | Implementado | 08 |
| RN0024 | Composição do registro de cartões de crédito | Número, nome impresso, bandeira e código de segurança exigidos no servidor. | Implementado | 10 |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | A bandeira precisa existir em card_brands. | Implementado | 10 |
| RN0026 | Dados obrigatórios para o cadastro de um cliente | Todos os dados obrigatórios validados no servidor; o dígito verificador do CPF não é conferido. | Implementado | 01, 02, 04 |

**Requisitos funcionais e não funcionais verificados:** RF0021, RF0022, RF0023, RF0024, RF0025, RF0026, RF0027, RF0028, RNF0031, RNF0032, RNF0034, RNF0035.
<!-- /gerado:regras-6 -->

## Estrutura dos testes

<!-- gerado:estrutura-6 -->
Pasta **tests/entrega-6-crud-clientes/**, um arquivo por cenário (13 arquivos). Cada arquivo tem as configurações no topo, a função rodar com os passos em português e a execução direta. Para rodar todos: **make clientes-all**; um por vez: **make test**, tecla E até a Entrega 6.

<!-- fonte: 10 -->
| Arquivo | O que o cenário executa |
|---|---|
| cenario-01-cadastrar-cliente-com-sucesso.py | Cadastrar cliente com sucesso |
| cenario-02-cadastro-sem-dados-obrigatorios.py | Cadastro sem dados obrigatórios |
| cenario-03-senha-fraca-e-confirmacao-diferente.py | Senha fraca e confirmação diferente |
| cenario-04-cpf-duplicado.py | CPF duplicado |
| cenario-05-consultar-com-filtros-combinados.py | Consultar clientes com filtros |
| cenario-06-alterar-dados-cadastrais.py | Alterar dados cadastrais |
| cenario-07-alterar-somente-a-senha.py | Alterar somente a senha |
| cenario-08-adicionar-endereco-de-entrega.py | Adicionar endereço de entrega |
| cenario-09-manter-endereco-de-cobranca.py | Não excluir o único endereço de cobrança |
| cenario-10-adicionar-cartao-e-definir-preferencial.py | Adicionar cartões e definir o preferencial |
| cenario-11-inativar-cliente.py | Inativar cliente |
| cenario-12-excluir-cliente.py | Excluir cliente (RF0023 (distinção entre inativação e exclusão)) |
| cenario-13-consultar-transacoes-do-cliente.py | Consultar transações do cliente |
<!-- /gerado:estrutura-6 -->

## Comprovação dos testes

<!-- gerado:comprovacao-6 -->
**13 de 13 cenários aprovados** na execução de 05/12/2026, no Google Chrome, pelo Selenium. O resultado de cada cenário fica registrado no Plano de Testes.

<!-- fonte: 10 -->
| Cenário | Requisitos verificados | Resultado | Observação |
|---|---|---|---|
| 01 | RF0021, RN0021, RN0022, RN0026, RNF0035 | Aprovado | — |
| 02 | RN0026 | Aprovado | — |
| 03 | RNF0031, RNF0032 | Aprovado | — |
| 04 | RN0026 | Aprovado | — |
| 05 | RF0024 | Aprovado | — |
| 06 | RF0022 | Aprovado | — |
| 07 | RF0028, RNF0031, RNF0032 | Aprovado | — |
| 08 | RF0026, RN0023, RNF0034 | Aprovado | — |
| 09 | RN0021 | Aprovado | — |
| 10 | RF0027, RN0024, RN0025 | Aprovado | — |
| 11 | RF0023 | Aprovado | — |
| 12 | RF0023 | Aprovado | — |
| 13 | RF0025 | Aprovado | — |
<!-- /gerado:comprovacao-6 -->

## Clientes: consulta e cadastro

![Consulta de clientes com filtros](img/entrega-06-01-consulta-de-clientes.png)
![Cadastro de cliente](img/entrega-06-02-cadastro-de-cliente.png)

## Clientes: detalhes e alteração

![Detalhes: dados, endereços, cartões, pedidos e senha](img/entrega-06-03-detalhes-do-cliente.png)
![Alteração dos dados cadastrais](img/entrega-06-04-edicao-de-cliente.png)

## Clientes: endereços e cartões

![Endereços do cliente](img/entrega-06-05-enderecos.png)
![Cartões de crédito, com o preferencial](img/entrega-06-06-cartoes.png)

# Entrega 8 — Criação de pedido

6 de outubro de 2026 · Do carrinho à finalização da compra, demonstrado por testes automatizados

## Objetivo da entrega

Apresentar a **criação de pedido**: o caminho completo da inclusão de itens no carrinho até a finalização da compra.

- **Carrinho:** adicionar, alterar a quantidade e excluir itens, sem passar do estoque
- **Compra:** endereço de entrega já cadastrado ou novo, frete e pagamento com cartões e cupons
- **Critério do frete (definido pelo grupo):** R$ 10,00 para São Paulo e R$ 20,00 para os outros estados
- **Regras de pagamento:** um cupom promocional por compra, mínimo de R$ 10,00 por cartão e cupom de troca para a diferença
- **Limitação:** o pedido é gravado como EM PROCESSAMENTO e, na mesma operação, passa a APROVADA ou REPROVADA; a tela não mostra EM PROCESSAMENTO

## Kanban

<!-- kanban: 8 -->

## Regras de negócio da entrega

<!-- gerado:regras-8 -->
<!-- fonte: 10 -->
| Regra do DRS | Nome | Como o sistema aplica | Situação no sistema | Cenários |
|---|---|---|---|---|
| RN0023 | Composição do registro de endereços | Campos obrigatórios validados no servidor; País é fixo em "Brasil". | Implementado | 03 |
| RN0024 | Composição do registro de cartões de crédito | Número, nome impresso, bandeira e código de segurança exigidos no servidor. | Implementado | 03 |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | A bandeira precisa existir em card_brands. | Implementado | 03 |
| RN0031 | Validar estoque para adição de itens no carrinho | Servidor rejeita quantidade acima do disponível. | Implementado | 01 |
| RN0033 | Uso de cupom promocional para pagamento | Só cabe um cupom promocional por compra. | Implementado | 05 |
| RN0034 | Uso de diversos cartões de crédito | Cartão abaixo de R$ 10,00 é recusado no caso de uso. | Implementado | 04, 05 |
| RN0035 | Uso de cupons junto a cartão de crédito | Valor menor que R$ 10,00 no cartão só quando os cupons deixam restante menor que isso. | Implementado | 05 |
| RN0036 | Gerar cupom de troca | O troco é gerado e o cupom desnecessário é recusado em qualquer ordem de seleção (o de menor valor é retirado). | Implementado | 06, 08 |

**Requisitos funcionais e não funcionais verificados:** RF0031, RF0032, RF0033, RF0034, RF0035, RF0036, RF0037, RF0038.
<!-- /gerado:regras-8 -->

## Estrutura dos testes

<!-- gerado:estrutura-8 -->
Pasta **tests/entrega-8-criacao-pedido/**, um arquivo por cenário (8 arquivos). Cada arquivo tem as configurações no topo, a função rodar com os passos em português e a execução direta. Para rodar todos: **make pedido-all**; um por vez: **make test**, tecla E até a Entrega 8.

<!-- fonte: 10 -->
| Arquivo | O que o cenário executa |
|---|---|
| cenario-01-carrinho-com-varios-livros-e-quantidades.py | Carrinho com mais de um livro e alteração de quantidade |
| cenario-02-compra-com-endereco-e-cartao-cadastrados.py | Compra com endereço e cartão já cadastrados |
| cenario-03-compra-com-novo-endereco-e-novo-cartao.py | Compra com novo endereço e novo cartão salvos no perfil |
| cenario-04-pagamento-com-mais-de-um-cartao.py | Pagamento com mais de um cartão e mínimo de R$ 10,00 por cartão |
| cenario-05-cartao-e-cupom-com-menos-de-dez-reais.py | Cartão + cupom com menos de R$ 10,00 no cartão |
| cenario-06-cupons-acima-do-valor-geram-cupom-de-troca.py | Cupons acima do valor da compra geram cupom de troca da diferença |
| cenario-07-pedido-registrado-apos-finalizar.py | Pedido registrado após finalizar a compra |
| cenario-08-bloqueio-de-cupom-desnecessario.py | Bloqueio do uso desnecessário de cupons de troca |
<!-- /gerado:estrutura-8 -->

## Comprovação dos testes

<!-- gerado:comprovacao-8 -->
**8 de 8 cenários aprovados** na execução de 05/12/2026, no Google Chrome, pelo Selenium. O resultado de cada cenário fica registrado no Plano de Testes.

<!-- fonte: 10 -->
| Cenário | Requisitos verificados | Resultado | Observação |
|---|---|---|---|
| 01 | RF0031, RF0032, RN0031 | Aprovado | — |
| 02 | RF0033, RF0034, RF0035, RF0036, RF0038 | Aprovado | — |
| 03 | RF0034, RF0035, RF0036, RN0023, RN0024, RN0025 | Aprovado | — |
| 04 | RF0036, RN0034 | Aprovado | — |
| 05 | RF0037, RN0033, RN0034, RN0035 | Aprovado | — |
| 06 | RF0037, RN0036 | Aprovado | — |
| 07 | RF0038 | Aprovado | — |
| 08 | RN0036 | Aprovado | — |
<!-- /gerado:comprovacao-8 -->

## Tela do sistema: pedidos do cliente

![Meus pedidos e cupons, com o status de cada pedido](img/entrega-08-01-pedidos-do-cliente.png)

# Entrega 10 — Vendas eletrônicas e trocas

20 de outubro de 2026 · Do carrinho ao fim do ciclo de troca, demonstrado por testes automatizados

## Objetivo da entrega

Apresentar o caso de uso de **venda de ponta a ponta**, do carrinho ao fechamento da troca.

- **Cliente:** compra, consulta de pedidos, pedido de troca de um item ou da compra inteira e uso do cupom de troca
- **Administrador:** despacho (EM TRANSPORTE), confirmação de entrega (ENTREGUE), autorização da troca e recebimento dos itens (TROCADO)
- **Sistema:** aprovação ou reprovação do pagamento, baixa e reentrada no estoque, bloqueio dos itens do carrinho com prazo e emissão de cupons
- **Numeração:** o enunciado desta entrega usa códigos de requisito deslocados; os slides usam os códigos do DRS
- **Fora do escopo:** recusa de troca pelo administrador e estorno no cartão

## Kanban

<!-- kanban: 10 -->

## Regras de negócio da entrega

<!-- gerado:regras-10 -->
<!-- fonte: 10 -->
| Regra do DRS | Nome | Como o sistema aplica | Situação no sistema | Cenários |
|---|---|---|---|---|
| RN0028 | Validar retorno da operadora de cartão de credito | Baixa de estoque só na compra APROVADA; a operadora é simulada. | Implementado | 01, 05 |
| RN0033 | Uso de cupom promocional para pagamento | Só cabe um cupom promocional por compra. | Implementado | 03 |
| RN0034 | Uso de diversos cartões de crédito | Cartão abaixo de R$ 10,00 é recusado no caso de uso. | Implementado | 02 |
| RN0035 | Uso de cupons junto a cartão de crédito | Valor menor que R$ 10,00 no cartão só quando os cupons deixam restante menor que isso. | Implementado | 03 |
| RN0036 | Gerar cupom de troca | O troco é gerado e o cupom desnecessário é recusado em qualquer ordem de seleção (o de menor valor é retirado). | Implementado | 04 |
| RN0037 | Validar Forma de Pagamento para finalização de compra | Valida validade e uso dos cupons; não confere se cupom, cartão e endereço pertencem ao cliente. | Parcial | 01, 05 |
| RN0038 | Alterar status da compra conforme processo de aprovação de forma de pagamento | APROVADA ou REPROVADA gravadas no pedido e nos itens. | Implementado | 01, 02, 05 |
| RN0039 | Alterar status da compra para transporte | Status exato EM TRANSPORTE. | Implementado | 07 |
| RN0040 | Alterar status da compra após entrega | Status exato ENTREGUE. | Implementado | 07 |
| RN0041 | Gerar pedido de troca | Cria a troca com status EM TROCA; na troca parcial o pedido inteiro também muda. | Implementado | 09, 10 |
| RN0042 | Alterar status do pedido após recebimento de troca | Troca, pedido e itens passam a TROCADO. | Implementado | 10 |
| RN0043 | Validação para solicitar troca | Recusado no servidor quando o pedido não está ENTREGUE. | Implementado | 08, 09 |
| RN0044 | Bloqueio de produtos | Bloqueio e prazo parametrizado existem, mas a expiração só ocorre quando o dono abre o carrinho ou o checkout (não há rotina agendada). | Parcial | 06 |
| RN0045 | Retirar item do carrinho | Ao desbloquear, o item vai para "Reserva expirada". | Implementado | 06 |
| RN0046 | Gerar notificação de autorização de troca | Não há notificação gravada: é um aviso derivado do status, visível só em "Meus pedidos". | Parcial | 10 |

**Requisitos funcionais e não funcionais verificados:** RF0031, RF0033, RF0034, RF0035, RF0036, RF0037, RF0038, RF0039, RF0040, RF0041, RF0042, RF0043, RF0044, RF0045, RF0053, RF0054, RNF0042.
<!-- /gerado:regras-10 -->

## Estrutura dos testes

<!-- gerado:estrutura-10 -->
Pasta **tests/entrega-10-vendas-e-trocas/**, um arquivo por cenário (11 arquivos). Cada arquivo tem as configurações no topo, a função rodar com os passos em português e a execução direta. Para rodar todos: **make vendas-all**; um por vez: **make test**, tecla E até a Entrega 10.

<!-- fonte: 10 -->
| Arquivo | O que o cenário executa |
|---|---|
| cenario-01-compra-aprovada-com-um-cartao.py | Compra aprovada com um cartão |
| cenario-02-dois-cartoes-e-minimo-de-dez-reais.py | Dois cartões e bloqueio de valor abaixo de R$ 10,00 |
| cenario-03-cupom-promocional-e-cartao-abaixo-de-dez-reais.py | Cupom promocional + cartão com menos de R$ 10,00 |
| cenario-04-cupom-de-troca-maior-que-a-compra.py | Cupom de troca maior que a compra gera cupom da diferença |
| cenario-05-compra-reprovada-sem-baixa-de-estoque.py | Compra REPROVADA sem baixa de estoque |
| cenario-06-expiracao-do-bloqueio-no-carrinho.py | Expiração do bloqueio no carrinho |
| cenario-07-fluxo-do-administrador-ate-entregue.py | APROVADA -> EM TRANSPORTE -> ENTREGUE |
| cenario-08-troca-bloqueada-em-pedido-nao-entregue.py | Troca bloqueada em pedido que não está ENTREGUE |
| cenario-09-troca-de-um-item-e-da-compra-inteira.py | Troca de um item e troca da compra inteira |
| cenario-10-fluxo-completo-da-troca.py | Fluxo completo da troca |
| cenario-11-uso-do-cupom-de-troca-em-nova-compra.py | Uso do cupom de troca gerado em uma nova compra |
<!-- /gerado:estrutura-10 -->

## Comprovação dos testes

<!-- gerado:comprovacao-10 -->
**11 de 11 cenários aprovados** na execução de 05/12/2026, no Google Chrome, pelo Selenium. O resultado de cada cenário fica registrado no Plano de Testes.

<!-- fonte: 10 -->
| Cenário | Requisitos verificados | Resultado | Observação |
|---|---|---|---|
| 01 | RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038 | Aprovado | — |
| 02 | RF0036, RN0034, RN0038 | Aprovado | — |
| 03 | RF0037, RN0033, RN0035 | Aprovado | — |
| 04 | RF0037, RN0036 | Aprovado | — |
| 05 | RF0053, RN0028, RN0037, RN0038 | Aprovado | — |
| 06 | RN0044, RN0045, RNF0042 | Aprovado | — |
| 07 | RF0039, RF0040, RN0039, RN0040 | Aprovado | — |
| 08 | RN0043 | Aprovado | — |
| 09 | RF0041, RN0041, RN0043 | Aprovado | — |
| 10 | RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046 | Aprovado | — |
| 11 | RF0037, RF0045 | Aprovado | — |
<!-- /gerado:comprovacao-10 -->

## Tela do sistema: pedidos e trocas

![Pedidos e trocas, na visão do administrador](img/entrega-10-01-pedidos-e-trocas.png)

# Entrega 11 — Análise de vendas

10 de novembro de 2026 · Gráfico de linhas por categoria, demonstrado por testes automatizados

## Objetivo da entrega

Apresentar a **análise do histórico de vendas** em um gráfico de linhas por categoria.

- **Consulta:** por período e por uma ou mais categorias, comparadas no mesmo gráfico
- **Gráfico:** uma linha por categoria, valor vendido em reais, agrupado por mês
- **Acesso:** só o perfil administrador
- **Regra da entrega:** só compras com status ENTREGUE entram no cálculo
- **Desempenho:** resposta da consulta em até 1 segundo
- **Não implementado:** exportação dos dados do gráfico, que o enunciado deixou fora do escopo

## Kanban

<!-- kanban: 11 -->

## Regras de negócio da entrega

<!-- gerado:regras-11 -->
<!-- fonte: 10 -->
| Regra do DRS | Nome | Como o sistema aplica | Situação no sistema | Cenários |
|---|---|---|---|---|
| RN0040 | Alterar status da compra após entrega | Status exato ENTREGUE. | Implementado | 06 |

**Requisitos funcionais e não funcionais verificados:** RF0039, RF0055, RNF0011, RNF0043.
<!-- /gerado:regras-11 -->

## Estrutura dos testes

<!-- gerado:estrutura-11 -->
Pasta **tests/entrega-11-analise-vendas/**, um arquivo por cenário (8 arquivos). Cada arquivo tem as configurações no topo, a função rodar com os passos em português e a execução direta. Para rodar todos: **make analise-all**; um por vez: **make test**, tecla E até a Entrega 11.

<!-- fonte: 10 -->
| Arquivo | O que o cenário executa |
|---|---|
| cenario-01-consulta-uma-categoria-periodo.py | Consulta de 1 categoria em período válido (soma ENTREGUE) |
| cenario-02-comparacao-multiplas-categorias.py | Comparação entre duas ou mais categorias no período |
| cenario-03-validacao-grafico-linhas-reais-mes.py | Gráfico de linhas com valores em Reais (R$) agrupados por mês |
| cenario-04-alteracao-datas-atualiza-grafico.py | Alteração da data de início/fim atualizando o gráfico |
| cenario-05-status-diferente-entregue-ignorado.py | Compras com status diferente de ENTREGUE não contabilizadas |
| cenario-06-novo-pedido-entregue-reflete-grafico.py | Compra que passa a ENTREGUE refletida na consulta seguinte |
| cenario-07-controle-acesso-admin-vs-cliente.py | Acesso permitido ao Administrador e negado a outros perfis |
| cenario-08-tempo-resposta-menor-1-segundo.py | Tempo de resposta da consulta de até 1 segundo |
<!-- /gerado:estrutura-11 -->

## Comprovação dos testes

<!-- gerado:comprovacao-11 -->
**8 de 8 cenários aprovados** na execução de 05/12/2026, no Google Chrome, pelo Selenium. O resultado de cada cenário fica registrado no Plano de Testes.

<!-- fonte: 10 -->
| Cenário | Requisitos verificados | Resultado | Observação |
|---|---|---|---|
| 01 | RF0055, RNF0043 | Aprovado | — |
| 02 | RF0055 | Aprovado | — |
| 03 | RNF0043 | Aprovado | — |
| 04 | RF0055 | Aprovado | — |
| 05 | RF0055 | Aprovado | — |
| 06 | RF0039, RF0055, RN0040 | Aprovado | — |
| 07 | — | Aprovado | — |
| 08 | RNF0011 | Aprovado | — |
<!-- /gerado:comprovacao-11 -->

## Tela do sistema: análise de vendas

![Análise de vendas de 10/11/2025 a 15/03/2026, categorias Ficção Científica e Fantasia](img/entrega-11-01-analise-de-vendas.png)

# Entrega 12 — Chatbot de recomendação

23 de novembro de 2026 · Recomendação de livros com IA generativa, demonstrada por testes automatizados

## Objetivo da entrega

Apresentar o **chatbot de recomendação** com IA generativa integrado ao catálogo.

- **Recomendação personalizada:** usa o histórico de compras entregues e as categorias preferidas do cliente
- **Chat:** busca de livros, dúvidas e sugestão de leituras; cada resposta pode ser avaliada como útil ou não útil
- **Modelo:** modelo local com ajuste fino (Qwen2.5 1.5B, no Ollama) e Gemini 2.5 Flash como alternativa
- **Treinamento:** o sistema gera o conjunto de dados com vendas e avaliações; o ajuste fino é feito fora do sistema
- **Limitação:** 3 dos 8 cenários são reprovados; o modelo local é pequeno e não segue bem as preferências, a busca por tema e a lista de livros rejeitados

## Kanban

<!-- kanban: 12 -->

## Requisitos da entrega

<!-- gerado:regras-12 -->
Os cenários desta entrega não citam regras de negócio (RN) do DRS: a entrega é definida por requisitos funcionais e não funcionais.

**Requisitos funcionais e não funcionais verificados:** RNF0044.
<!-- /gerado:regras-12 -->

## Estrutura dos testes

<!-- gerado:estrutura-12 -->
Pasta **tests/entrega-12-chatbot-recomendacao/**, um arquivo por cenário (8 arquivos). Cada arquivo tem as configurações no topo, a função rodar com os passos em português e a execução direta. Para rodar todos: **make chat-all**; um por vez: **make test**, tecla E até a Entrega 12.

<!-- fonte: 10 -->
| Arquivo | O que o cenário executa |
|---|---|
| cenario-01-demonstracao-integracao-ia.py | Integração com IA Generativa (Ollama bookstation-v1 + Fallback Gemini) |
| cenario-02-recomendacao-personalizada-cliente.py | Recomendação Personalizada Coerente com Histórico e Preferências |
| cenario-03-recomendacoes-distintas-clientes.py | Recomendações Distintas para Dois Clientes com Perfis Diferentes |
| cenario-04-ajuda-busca-livros.py | Auxílio na Busca por Livros + Guardrail de Livro Ausente no Catálogo |
| cenario-05-resposta-duvidas-livros.py | Dúvidas sobre Livros + Memória de Sessão (8 msgs) + Guardrail de Escopo |
| cenario-06-sugestao-conteudos-relevantes.py | Sugestão de Conteúdos Relevantes e Trilha de Leitura |
| cenario-07-avaliacao-feedback-util-nao-util.py | Avaliação de Respostas (👍 Útil / 👎 Não Útil) com Persistência |
| cenario-08-apresentacao-treinamento-ajuste-fino.py | Treinamento / Fine-Tuning Contínuo Incorporando Novos Feedbacks |
<!-- /gerado:estrutura-12 -->

## Comprovação dos testes

<!-- gerado:comprovacao-12 -->
**5 de 8 cenários aprovados** na execução de 05/12/2026, no Google Chrome, pelo Selenium. O resultado de cada cenário fica registrado no Plano de Testes.

<!-- fonte: 10 -->
| Cenário | Requisitos verificados | Resultado | Observação |
|---|---|---|---|
| 01 | RNF0044 | Aprovado | — |
| 02 | RNF0044 | Reprovado | O modelo local recomendou 'O Hobbit' em vez de ficção científica (limite do modelo) |
| 03 | RNF0044 | Aprovado | — |
| 04 | RNF0044 | Reprovado | O modelo local não encontrou 'Eu, Robô' na busca por robôs (limite do modelo) |
| 05 | RNF0044 | Aprovado | — |
| 06 | RNF0044 | Aprovado | — |
| 07 | RNF0044 | Aprovado | — |
| 08 | RNF0044 | Reprovado | O modelo local repetiu '1984' depois da avaliação negativa (limite do modelo) |
<!-- /gerado:comprovacao-12 -->

## Tela do sistema: assistente de livros

![Assistente de livros aberto no catálogo](img/entrega-12-01-chat.png)

# Entrega 13 — Entrega final

5 de dezembro de 2026 · O e-commerce, tecnologias planejadas e utilizadas, checklist de requisitos, testes automatizados e demais entregas

## O e-commerce

**O que a loja vende:** livros físicos, com entrega no endereço do cliente.

- **Cliente:** consulta o catálogo, monta o carrinho, compra com cartões e cupons, acompanha os pedidos, pede troca e conversa com o chatbot
- **Administrador:** consulta clientes, despacha e entrega pedidos, autoriza e recebe trocas e analisa as vendas por categoria

![Catálogo de livros, na visão do cliente](img/entrega-13-01-catalogo.png)

Notas: O sistema não tem login. O perfil e o cliente em uso são escolhidos no cabeçalho.

## Tecnologias planejadas e utilizadas

<!-- fonte: 12 -->
| Camada | Planejado no início | Utilizado de fato | Motivo da mudança |
|---|---|---|---|
| Frontend | HTML, CSS e JavaScript · Thymeleaf · jQuery · Tailwind CSS | HTML, CSS e JavaScript · Thymeleaf · Tailwind CSS 3.4 | O jQuery ficou só no protótipo; no sistema, o JavaScript puro foi suficiente |
| Backend | Java · Spring | Java 17 · Spring Boot 4.1 (WebMVC, Data JPA, Validation) | Sem mudança |
| Banco de dados | MySQL | MySQL 8.4, em Docker | Sem mudança |
| Gráfico de análise | Não definido na apresentação inicial (o protótipo usou Chart.js) | Chart.js 4.6 | Mantida a opção do protótipo |
| IA de recomendação | Gemini | Modelo local com ajuste fino (Qwen2.5 1.5B, no Ollama) e Gemini 2.5 Flash como alternativa | O modelo local funciona sem internet e é mais fácil de treinar com os dados da loja |
| Testes | Selenium | Selenium WebDriver 4 com Python 3 | Sem mudança |
| Deploy | Não definido na apresentação inicial | Docker Compose (aplicação e banco em containers) | Mesmo ambiente na máquina dos alunos e na do professor |

Notas: A coluna "Planejado" é a do slide de tecnologias da Entrega 1.

## Checklist de requisitos: resumo

<!-- gerado:checklist-resumo -->
| Tipo | Implementado | Parcial | Não implementado | Total |
|---|---|---|---|---|
| Requisitos funcionais (RF) | 25 | 7 | 5 | 37 |
| Requisitos não funcionais (RNF) | 11 | 5 | 0 | 16 |
| Regras de negócio (RN) | 23 | 13 | 3 | 39 |
| **Total** | **59** | **25** | **8** | **92** |
<!-- /gerado:checklist-resumo -->

A situação de cada requisito foi apurada no código. **Parcial** e **Não implementado** têm o motivo na coluna Observação dos próximos slides.

Notas: O DRS usa o código RNF0044 para dois requisitos diferentes; por isso são 92 linhas para 91 códigos.

## Checklist: requisitos funcionais (RF)

<!-- gerado:checklist-RF -->
<!-- fonte: 10 -->
| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF0011 | Cadastrar livro | Parcial | Só tabela, entidade e carga de 30 livros por script; não há tela nem caso de uso de cadastro. |
| RF0012 | Inativar cadastro de livro | Não implementado | Não há ação de inativar; o livro inativo (LIV015) vem da carga. |
| RF0013 | Inativar livro de forma automática | Não implementado | Não há rotina nem parâmetro de valor mínimo de venda. |
| RF0014 | Alterar cadastro de livro | Não implementado | Não há tela nem caso de uso de alteração. |
| RF0015 | Consulta de livros | Parcial | A vitrine filtra por título, ISBN, autor e categoria, só livros ativos; faltam código, editora, ano, edição e código de barras. |
| RF0016 | Ativar cadastro de livros | Não implementado | Não há ação de ativar. |
| RF0021 | Cadastrar cliente | Implementado | Dados pessoais, telefone, senha e três endereços em uma transação, validados no servidor. |
| RF0022 | Alterar cliente | Implementado | Altera os dados cadastrais com checagem de CPF e e-mail duplicados. |
| RF0023 | Inativar cadastro de cliente | Implementado | Grava is_active = false; não há reativação. |
| RF0024 | Consulta de clientes | Implementado | Filtros por código, nome, CPF, e-mail e status, combinados ou isolados. |
| RF0025 | Consulta de transações | Implementado | O detalhe do cliente lista todos os pedidos; trocas e cupons não aparecem ali. |
| RF0026 | Cadastro de endereços de entrega | Implementado | Vários endereços por cliente, cada um com apelido obrigatório. |
| RF0027 | Cadastro de cartões de crédito | Implementado | Vários cartões; sempre há um preferencial. |
| RF0028 | Alteração apenas de senha | Implementado | Formulário próprio de senha, separado da edição de dados. |
| RF0031 | Gerenciar carrinho de compra | Implementado | Adicionar, alterar, excluir e visualizar persistem em carts/cart_items. |
| RF0032 | Definir quantidade de itens no para o carrinho | Implementado | Quantidade editável no detalhe do livro e no carrinho. |
| RF0033 | Realizar compra | Implementado | Pedido criado a partir dos itens ativos do carrinho. |
| RF0034 | Calcular frete | Parcial | Frete fixo por UF (SP R$ 10, demais R$ 20); não considera os itens. O carrinho mostra R$ 15 estimado. |
| RF0035 | Selecionar endereço de entrega | Parcial | Seleção e cadastro funcionam, mas o endereço novo é sempre gravado no perfil, mesmo sem marcar "salvar". |
| RF0036 | Selecionar forma de pagamento | Implementado | Cartões do perfil, cartão novo com opção de salvar e cupons. |
| RF0037 | Uso de cupom para pagamento | Implementado | Combina cupom promocional, cupons de troca e cartões. |
| RF0038 | Finalizar Compra | Parcial | EM PROCESSAMENTO só existe dentro da transação: a tela já mostra APROVADA ou REPROVADA. |
| RF0039 | Despachar produtos para entrega | Implementado | Só APROVADA → EM TRANSPORTE. |
| RF0040 | Produtos entregues | Implementado | Só EM TRANSPORTE → ENTREGUE. |
| RF0041 | Solicitar troca | Implementado | Troca de um item (com quantidade) ou do pedido inteiro. |
| RF0042 | Autorizar trocas | Implementado | Só EM TROCA → TROCA AUTORIZADA. |
| RF0043 | Visualização de trocas | Implementado | Lista todas as trocas e filtra por situação. |
| RF0044 | Confirmar recebimento de itens para troca | Parcial | Defeito: desmarcar "retornar ao estoque" não tem efeito, o item sempre volta (defaultValue = "true"). |
| RF0045 | Gerar cupom de troca após recebimento de itens | Implementado | Cupom no valor dos itens trocados, disponível ao cliente. |
| RF0051 | Realizar entrada em estoque | Parcial | Só tabela, entidade e carga; não há tela de entrada. |
| RF0052 | Calcular valor de venda | Implementado | Custo + margem do grupo de precificação, calculado no servidor e usado no pedido. |
| RF0053 | Dar baixa em estoque | Implementado | Compra aprovada desconta das entradas mais antigas; o cenário 01 da Entrega 10 confere o estoque antes e depois. |
| RF0054 | Realizar reentrada em estoque | Implementado | A quantidade trocada é somada à entrada mais antiga do livro. |
| RF0055 | Analisar histórico de vendas | Implementado | Consulta por período e categoria, restrita ao perfil administrador. |
| RF0056 | Filtrar período de análise de vendas | Implementado | Data de fim anterior à de início é recusada no servidor; não há cenário para essa recusa. |
| RF0057 | Selecionar categorias para comparação | Implementado | Uma ou mais categorias viram séries simultâneas. |
| RF0058 | Exportar dados do gráfico de vendas | Não implementado | Não há exportação em planilha; a Entrega 11 a deixou fora do escopo. |
<!-- /gerado:checklist-RF -->

## Checklist: requisitos não funcionais (RNF)

<!-- gerado:checklist-RNF -->
<!-- fonte: 10 -->
| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RNF0021 | Código de livro | Parcial | Unicidade garantida pelo banco; os códigos LIV001–LIV030 vêm da carga, não há geração. |
| RNF0013 | Cadastro de domínios | Implementado | make setup cria e popula todas as tabelas de domínio. |
| RNF0031 | Senha forte | Implementado | Servidor exige 8+ caracteres, maiúscula, minúscula e caractere especial. |
| RNF0032 | Confirmação de senha | Implementado | Igualdade entre senha e confirmação checada no servidor. |
| RNF0033 | Senha criptografada | Implementado | Senha gravada como hash BCrypt, inclusive na carga. |
| RNF0034 | Alteração apenas de endereços | Implementado | Endereços têm CRUD próprio, sem tocar nos demais dados. |
| RNF0035 | Código de cliente | Implementado | Código gerado no servidor e único no banco. |
| RNF0042 | Apresentar itens retirados do carrinho | Implementado | Itens expirados listados, compra desabilitada e readição disponível. |
| RNF0064 | Data de entrada | Parcial | Obrigatoriedade só no banco. |
| RNF0043 | Gráfico de linhas | Implementado | Chart.js, X = mês/ano, Y = valor em R$, uma cor por categoria. |
| RNF0044 | Formatação monetária do eixo de valores | Implementado | Eixo em formato monetário brasileiro com escala automática. |
| RNF0045 | Legenda do gráfico | Implementado | Legenda inferior com nome e cor de cada categoria. |
| RNF0046 | Interatividade do gráfico | Implementado | Dica de valor ao passar o cursor; mostra todas as categorias do mês. |
| RNF0044 | Recomendação com IA Generativa | Parcial | Recomendação, chat e avaliação das respostas existem; o ajuste fino do modelo é feito fora do sistema (ai-training/), o botão de treino só consolida o conjunto de dados. |
| RNF0011 | Tempo de resposta para consultas | Parcial | Só a consulta de análise de vendas é medida e testada. |
| RNF0012 | Log de transação | Parcial | Só pedidos e trocas gravam log, com usuário fixo; o cadastro de clientes não gera log. |
<!-- /gerado:checklist-RNF -->

## Checklist: regras de negócio (RN)

<!-- gerado:checklist-RN -->
<!-- fonte: 10 -->
| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RN0011 | Dados obrigatórios para o cadastro de um livro | Parcial | Maioria dos campos é NOT NULL, mas autor, editora e grupo de precificação aceitam NULL e categoria não é obrigatória. |
| RN0012 | Associação com categorias | Implementado | Livros com mais de uma categoria na carga, exibidas e filtráveis; a associação é feita por script. |
| RN0013 | Definindo valor de venda | Parcial | Preço é sempre custo + margem do grupo, mas o grupo não é obrigatório no banco. |
| RN0014 | Validar margem de lucro | Não implementado | Não há alteração manual de valor nem autorização de gerente. |
| RN0015 | Associar motivo de inativação | Parcial | Só colunas e categorias na carga; o livro inativo está sem justificativa. |
| RN0016 | Associar motivo de inativação automática | Não implementado | Não há inativação automática; a categoria FORA DE MERCADO não está na carga. |
| RN0017 | Associar motivo de ativação | Parcial | Só colunas e categorias na carga; não há ação de ativar. |
| RN0021 | Cadastro de endereço de cobrança | Implementado | O cadastro sempre cria um endereço de cobrança e o servidor impede excluir o último. |
| RN0022 | Cadastro de endereço de entrega | Implementado | Mesma garantia, para o tipo entrega. |
| RN0023 | Composição do registro de endereços | Implementado | Campos obrigatórios validados no servidor; País é fixo em "Brasil". |
| RN0024 | Composição do registro de cartões de crédito | Implementado | Número, nome impresso, bandeira e código de segurança exigidos no servidor. |
| RN0025 | Bandeiras permitidas para registro de cartões de crédito | Implementado | A bandeira precisa existir em card_brands. |
| RN0026 | Dados obrigatórios para o cadastro de um cliente | Implementado | Todos os dados obrigatórios validados no servidor; o dígito verificador do CPF não é conferido. |
| RN0027 | Ranking de cliente | Parcial | A coluna existe e é exibida, mas nenhum código calcula o ranking: fica 0 para todos. |
| RN0028 | Validar retorno da operadora de cartão de credito | Implementado | Baixa de estoque só na compra APROVADA; a operadora é simulada. |
| RN0031 | Validar estoque para adição de itens no carrinho | Implementado | Servidor rejeita quantidade acima do disponível. |
| RN0032 | Validar estoque para compra | Implementado | Ajusta a quantidade ou remove o item e avisa o usuário. |
| RN0033 | Uso de cupom promocional para pagamento | Implementado | Só cabe um cupom promocional por compra. |
| RN0034 | Uso de diversos cartões de crédito | Implementado | Cartão abaixo de R$ 10,00 é recusado no caso de uso. |
| RN0035 | Uso de cupons junto a cartão de crédito | Implementado | Valor menor que R$ 10,00 no cartão só quando os cupons deixam restante menor que isso. |
| RN0036 | Gerar cupom de troca | Implementado | O troco é gerado e o cupom desnecessário é recusado em qualquer ordem de seleção (o de menor valor é retirado). |
| RN0037 | Validar Forma de Pagamento para finalização de compra | Parcial | Valida validade e uso dos cupons; não confere se cupom, cartão e endereço pertencem ao cliente. |
| RN0038 | Alterar status da compra conforme processo de aprovação de forma de pagamento | Implementado | APROVADA ou REPROVADA gravadas no pedido e nos itens. |
| RN0039 | Alterar status da compra para transporte | Implementado | Status exato EM TRANSPORTE. |
| RN0040 | Alterar status da compra após entrega | Implementado | Status exato ENTREGUE. |
| RN0041 | Gerar pedido de troca | Implementado | Cria a troca com status EM TROCA; na troca parcial o pedido inteiro também muda. |
| RN0042 | Alterar status do pedido após recebimento de troca | Implementado | Troca, pedido e itens passam a TROCADO. |
| RN0043 | Validação para solicitar troca | Implementado | Recusado no servidor quando o pedido não está ENTREGUE. |
| RN0044 | Bloqueio de produtos | Parcial | Bloqueio e prazo parametrizado existem, mas a expiração só ocorre quando o dono abre o carrinho ou o checkout (não há rotina agendada). |
| RN0045 | Retirar item do carrinho | Implementado | Ao desbloquear, o item vai para "Reserva expirada". |
| RN0046 | Gerar notificação de autorização de troca | Parcial | Não há notificação gravada: é um aviso derivado do status, visível só em "Meus pedidos". |
| RN0050 | Validar dados de estoque | Parcial | Quantidade, custo e data são NOT NULL; livro e fornecedor aceitam NULL e não há entrada pela aplicação. |
| RN0051 | Definir valor de item com diferentes custos | Parcial | Usa o maior custo entre as entradas, mas a carga tem uma única entrada por livro. |
| RN0061 | Quantidade de itens | Não implementado | Não há validação nem restrição no banco contra quantidade zero. |
| RN0062 | Valor de custo | Parcial | Obrigatoriedade só no banco. |
| RN0071 | Granularidade do período | Implementado | Soma mensal por categoria (quantidade × preço unitário). |
| RN0072 | Período mínimo e máximo de análise | Parcial | O máximo de 24 meses é barrado; o mínimo de 1 mês não. |
| RN0073 | Categorias sem vendas no período | Implementado | Mês sem venda vira ponto R$ 0,00 e a linha fica contínua. |
| RN0074 | Consideração de status para o cálculo | Parcial | O código conta só ENTREGUE, como definiu o enunciado da Entrega 11; o DRS inclui APROVADA e EM TRANSPORTE. |
<!-- /gerado:checklist-RN -->

## Cenários de testes automatizados

<!-- gerado:cenarios-total -->
São **48 cenários automatizados** com Selenium, em 5 grupos. Todos são executados no vídeo, nesta ordem.
<!-- /gerado:cenarios-total -->

- **Ferramenta:** Selenium WebDriver com Python 3, no Google Chrome
- **Onde ficam:** pasta `tests/`, uma pasta por entrega e um arquivo por cenário
- **Como rodam:** `make test` abre o menu; o navegador fica visível durante a execução

<!-- gerado:cenarios -->
## Testes automatizados: cadastro de clientes (1/4)

- **Cenário 01:** Cadastrar cliente com sucesso. **Objetivo:** Cadastro de cliente com todos os dados obrigatórios. O endereço residencial é usado também como endereço de entrega e de cobrança, e o cliente recebe um código único (RF0021, RN0021, RN0022, RN0026, RNF0035).
- **Cenário 02:** Cadastro sem dados obrigatórios. **Objetivo:** Tentativa de cadastro sem preencher os dados obrigatórios: o sistema não grava e mostra o erro junto de cada campo (RN0026).
- **Cenário 03:** Senha fraca e confirmação diferente. **Objetivo:** A senha precisa ter 8 caracteres, letra maiúscula, minúscula e caractere especial, e a confirmação precisa ser igual. Nos dois casos o cliente não é cadastrado (RNF0031, RNF0032).
- **Cenário 04:** CPF duplicado. **Objetivo:** Tentativa de cadastrar um cliente com o CPF de um cliente que já existe (RN0026).

## Testes automatizados: cadastro de clientes (2/4)

- **Cenário 05:** Consultar clientes com filtros. **Objetivo:** Consulta de clientes por um filtro isolado e por filtros combinados (nome, e-mail e status) (RF0024).
- **Cenário 06:** Alterar dados cadastrais. **Objetivo:** Alteração dos dados cadastrais de um cliente (nome e telefone) (RF0022).
- **Cenário 07:** Alterar somente a senha. **Objetivo:** Alteração só da senha, em formulário próprio, sem mexer nos outros dados cadastrais. A regra de senha forte vale também aqui (RF0028, RNF0031, RNF0032).
- **Cenário 08:** Adicionar endereço de entrega. **Objetivo:** Inclusão de mais um endereço de entrega para o cliente, identificado por uma frase curta, sem alterar os outros dados. O endereço incompleto é recusado (RF0026, RN0023, RNF0034).

## Testes automatizados: cadastro de clientes (3/4)

- **Cenário 09:** Não excluir o único endereço de cobrança. **Objetivo:** Todo cliente precisa ter ao menos um endereço de cobrança: o sistema recusa a exclusão do único endereço de cobrança (RN0021).
- **Cenário 10:** Adicionar cartões e definir o preferencial. **Objetivo:** Cadastro de dois cartões de crédito para o cliente e troca do cartão preferencial. O cartão com número inválido é recusado (RF0027, RN0024, RN0025).
- **Cenário 11:** Inativar cliente. **Objetivo:** Inativação do cadastro: o cliente não é apagado, continua na consulta com o status INATIVO (RF0023).
- **Cenário 12:** Excluir cliente (RF0023 (distinção entre inativação e exclusão)). **Objetivo:** Diferença entre inativar e excluir: só um cliente INATIVO pode ser excluído, e a exclusão remove o cadastro de vez (ele some da consulta) (RF0023).

## Testes automatizados: cadastro de clientes (4/4)

- **Cenário 13:** Consultar transações do cliente. **Objetivo:** O cadastro do cliente mostra todas as transações (pedidos) que ele já realizou (RF0025).

## Testes automatizados: criação de pedido (1/2)

- **Cenário 01:** Carrinho com mais de um livro e alteração de quantidade. **Objetivo:** Inclusão de mais de um livro no carrinho, com a quantidade definida ao adicionar, alteração da quantidade na visualização do carrinho e exclusão de um item. A quantidade é limitada ao estoque (RF0031, RF0032, RN0031).
- **Cenário 02:** Compra com endereço e cartão já cadastrados. **Objetivo:** Compra iniciada pelo carrinho, com endereço de entrega e cartão de crédito já cadastrados no perfil do cliente. O frete é calculado pelo endereço escolhido (RF0033, RF0034, RF0035, RF0036, RF0038).
- **Cenário 03:** Compra com novo endereço e novo cartão salvos no perfil. **Objetivo:** Compra de um cliente sem cartão: durante o pagamento ele cadastra um novo endereço de entrega e um novo cartão, marcando para salvar no perfil. Depois da compra, os dois constam no cadastro do cliente (RF0034, RF0035, RF0036, RN0023, RN0024, RN0025).
- **Cenário 04:** Pagamento com mais de um cartão e mínimo de R$ 10,00 por cartão. **Objetivo:** Pagamento dividido em dois cartões de crédito. Cada cartão precisa receber pelo menos R$ 10,00: a divisão com valor menor é recusada e a divisão válida é aceita (RF0036, RN0034).

## Testes automatizados: criação de pedido (2/2)

- **Cenário 05:** Cartão + cupom com menos de R$ 10,00 no cartão. **Objetivo:** Pagamento com cartão de crédito e cupom. Sem cupom, R$ 9,00 em um cartão é recusado; com o cupom promocional cobrindo o máximo possível, os mesmos R$ 9,00 restantes são aceitos no cartão (RF0037, RN0033, RN0034, RN0035).
- **Cenário 06:** Cupons acima do valor da compra geram cupom de troca da diferença. **Objetivo:** Compra paga com cupom de troca de valor maior que o da compra: o cartão não é usado e o sistema emite um novo cupom de troca com a diferença. (Não cobre o bloqueio de cupons desnecessários.) (RF0037, RN0036).
- **Cenário 07:** Pedido registrado após finalizar a compra. **Objetivo:** Depois de escolher o endereço de entrega e a forma de pagamento, a compra é finalizada e o pedido fica registrado: aparece para o cliente em 'Meus pedidos' e para o administrador em 'Pedidos e trocas'. A tela mostra o pedido como APROVADA: o status EM PROCESSAMENTO não chega a aparecer (RF0038).
- **Cenário 08:** Bloqueio do uso desnecessário de cupons de troca. **Objetivo:** Bloqueio do uso desnecessário de cupons: quando um cupom de troca sozinho já cobre a compra, o sistema não aceita um segundo cupom junto com ele, avisa o cliente e mantém só o cupom necessário (RN0036).

## Testes automatizados: vendas eletrônicas e trocas (1/3)

- **Cenário 01:** Compra aprovada com um cartão. **Objetivo:** Compra aprovada com um cartão: o livro vai para o carrinho, o cliente paga o total (itens + frete) em um cartão já cadastrado, a operadora aprova e o estoque recebe a baixa (RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038).
- **Cenário 02:** Dois cartões e bloqueio de valor abaixo de R$ 10,00. **Objetivo:** Compra paga com dois cartões. A tentativa de pagar menos de R$ 10,00 em um deles é bloqueada; com pelo menos R$ 10,00 em cada cartão a compra é aprovada (RF0036, RN0034, RN0038).
- **Cenário 03:** Cupom promocional + cartão com menos de R$ 10,00. **Objetivo:** Compra com cupom promocional e cartão. O cupom cobre quase tudo e o cartão paga o restante, que fica abaixo de R$ 10,00 (permitido só quando há cupom). Apenas um cupom promocional por compra (RF0037, RN0033, RN0035).
- **Cenário 04:** Cupom de troca maior que a compra gera cupom da diferença. **Objetivo:** Compra paga só com cupom de troca de valor superior ao da compra. Nenhum cartão é usado e o sistema emite um novo cupom de troca com a diferença (RF0037, RN0036).

## Testes automatizados: vendas eletrônicas e trocas (2/3)

- **Cenário 05:** Compra REPROVADA sem baixa de estoque. **Objetivo:** Compra REPROVADA: a operadora recusa o pagamento, o pedido fica REPROVADA, os itens são desbloqueados (saem do carrinho) e o estoque não recebe baixa (RF0053, RN0028, RN0037, RN0038).
- **Cenário 06:** Expiração do bloqueio no carrinho. **Objetivo:** Expiração do bloqueio no carrinho: os itens saem da reserva, voltam ao estoque, aparecem na lista 'Reserva expirada' e o botão de compra fica desabilitado até o cliente readicionar os itens (RN0044, RN0045, RNF0042).
- **Cenário 07:** Administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE. **Objetivo:** Fluxo do administrador: um pedido APROVADA é despachado (EM TRANSPORTE) e depois tem a entrega confirmada (ENTREGUE). O cliente vê o novo status em 'Meus pedidos' (RF0039, RF0040, RN0039, RN0040).
- **Cenário 08:** Troca bloqueada em pedido que não está ENTREGUE. **Objetivo:** Tentativa de solicitar a troca de um pedido que ainda não está ENTREGUE: o sistema recusa, o pedido mantém o status e nenhuma solicitação de troca chega ao administrador (RN0043).

## Testes automatizados: vendas eletrônicas e trocas (3/3)

- **Cenário 09:** Troca de um item e troca da compra inteira. **Objetivo:** Em um pedido ENTREGUE o cliente troca só um item; em outro, troca a compra inteira. Cada solicitação gera um pedido de troca com status EM TROCA (RF0041, RN0041, RN0043).
- **Cenário 10:** Fluxo completo da troca. **Objetivo:** Fluxo completo da troca: o cliente solicita, o administrador visualiza as trocas EM TROCA e autoriza, o cliente recebe a notificação, o administrador confirma o recebimento (TROCADO), o cupom de troca é emitido para o cliente e o livro volta ao estoque (RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046).
- **Cenário 11:** Uso do cupom de troca gerado em uma nova compra. **Objetivo:** Uso, em uma nova compra, do cupom de troca gerado em uma troca. O cupom abate o total, o restante é pago no cartão e o cupom passa a constar como utilizado (RF0037, RF0045).

## Testes automatizados: análise de vendas (1/2)

- **Cenário 01:** Consulta de 1 categoria em período válido (soma ENTREGUE). **Objetivo:** Consulta de uma categoria em um período válido, com valores mensais iguais à soma das vendas ENTREGUE registradas na base (RF0055, RNF0043).
- **Cenário 02:** Comparação entre duas ou mais categorias no período. **Objetivo:** Comparação entre duas ou mais categorias no período (RF0055).
- **Cenário 03:** Gráfico de linhas com valores em Reais (R$) agrupados por mês. **Objetivo:** Apresentação do resultado em gráfico de linhas, com valores em reais agrupados por mês (RNF0043).
- **Cenário 04:** Alteração da data de início/fim atualizando o gráfico. **Objetivo:** Alteração da data de início ou de fim resultando em um novo resultado no gráfico (RF0055).

## Testes automatizados: análise de vendas (2/2)

- **Cenário 05:** Compras com status diferente de ENTREGUE não contabilizadas. **Objetivo:** Compra com status diferente de ENTREGUE não contabilizada no gráfico (RF0055).
- **Cenário 06:** Compra que passa a ENTREGUE refletida na consulta seguinte. **Objetivo:** Compra que passa a ENTREGUE dentro do período refletida na consulta seguinte (RF0039, RF0055, RN0040).
- **Cenário 07:** Acesso permitido ao Administrador e negado a outros perfis. **Objetivo:** Acesso ao gráfico permitido ao administrador e negado a outros perfis.
- **Cenário 08:** Tempo de resposta da consulta de até 1 segundo. **Objetivo:** Tempo de resposta da consulta de até 1 segundo (RNF0011).

## Testes automatizados: recomendação com ia generativa (1/2)

- **Cenário 01:** Integração com IA Generativa (Ollama bookstation-v1 + Fallback Gemini). **Objetivo:** Demonstração da integração com a IA generativa escolhida (Ollama Fine-Tuned bookstation-v1 + Fallback resiliente Gemini 2.5 Flash) e justificativa da escolha (RNF0044).
- **Cenário 02:** Recomendação Personalizada Coerente com Histórico e Preferências. **Objetivo:** Recomendação personalizada para um cliente, coerente com seu histórico de compras (pedidos ENTREGUE) e preferências declaradas (category_customer) (RNF0044).
- **Cenário 03:** Recomendações Distintas para Dois Clientes com Perfis Diferentes. **Objetivo:** Recomendações diferentes para dois clientes com históricos de compras e preferências distintos (RNF0044).
- **Cenário 04:** Auxílio na Busca por Livros + Guardrail de Livro Ausente no Catálogo. **Objetivo:** Ajuda na busca por livros pelo chat (por tema/assunto) e validação de Guardrail para livro inexistente no catálogo ativo (prevenção de alucinação) (RNF0044).

## Testes automatizados: recomendação com ia generativa (2/2)

- **Cenário 05:** Dúvidas sobre Livros + Memória de Sessão (8 msgs) + Guardrail de Escopo. **Objetivo:** Resposta a dúvidas sobre livros do catálogo + Teste de Memória de Sessão (pergunta de continuação referenciando a resposta anterior) + Guardrail Fora de Escopo (RNF0044).
- **Cenário 06:** Sugestão de Conteúdos Relevantes e Trilha de Leitura. **Objetivo:** Sugestão de conteúdos relevantes e trilhas de leitura pelo chatbot (RNF0044).
- **Cenário 07:** Avaliação de Respostas (👍 Útil / 👎 Não Útil) com Persistência. **Objetivo:** Avaliação de respostas como Útil (👍 HELPFUL) ou Não Útil (👎 UNHELPFUL), com demonstração do feedback registrado no banco e no painel de métricas (RNF0044).
- **Cenário 08:** Treinamento / Fine-Tuning Contínuo Incorporando Novos Feedbacks. **Objetivo:** Apresentação do Treinamento / Ajuste Fino Contínuo: dados utilizados (vendas ENTREGUE + feedbacks RLHF + preferências), exportação do dataset SFT (fine_tuning_dataset.jsonl) e comprovação de que um feedback negativo seguido de retreino altera a recomendação do modelo (RNF0044).
<!-- /gerado:cenarios -->

## Demais entregas do semestre

<!-- fonte: 12 -->
| Entrega | Documento | Conteúdo |
|---|---|---|
| Estimativa | Planilha de estimativa em três pontos | 379 atividades em 6 grupos; estimativa PERT de 607,5 horas |
| DVP | Documento de Visão de Projeto | Escopo, 91 requisitos, arquitetura em camadas por funcionalidade e 9 diagramas |
| Caso de uso | CDU01 — Gestão de Vendas | 11 passos principais, 6 fluxos alternativos, 7 de exceção e os 8 estados do pedido |
| Casos de teste | Plano de Testes | Casos de teste com passos, dados e requisitos, e a matriz de rastreabilidade |

Notas: Os quatro documentos estão em docs/entregas/out e são gerados por make docs.
