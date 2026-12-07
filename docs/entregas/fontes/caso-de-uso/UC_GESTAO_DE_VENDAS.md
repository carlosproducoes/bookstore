---
titulo: Especificação de Caso de Uso
subtitulo: CDU01 — Gestão de Vendas · Livraria LES
autores: Carlos Gonçalves da Silva Neto · Luiz Felipe Pierre de Carvalho
versao: 1.0
data: 29/09/2026
---

# Especificação de Caso de Uso

## Histórico de Versões

| Data | Versão | Descrição | Autor | Revisor |
|---|---|---|---|---|
| 29/09/2026 | 1.0 | Elaboração da especificação do caso de uso de Gestão de Vendas, conforme o template UC_FATEC e o DRS | Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho | Rodrigo Rocha Silva |

## Página de Assinaturas

| Papel | Nome | Assinatura | Data |
|---|---|---|---|
| Autor | Carlos Gonçalves da Silva Neto | | 29/09/2026 |
| Autor | Luiz Felipe Pierre de Carvalho | | 29/09/2026 |
| Revisor (professor) | Rodrigo Rocha Silva | | |

## Índice

<!-- sumario -->

<!-- quebra -->

## 1. Nome do Caso de Uso

**CDU01 – Gestão de Vendas**

## 2. Objetivo

Este caso de uso tem como objetivo prover uma solução computacional completa para gerenciar o ciclo de vendas e pós-venda do e-commerce da livraria, abrangendo a administração do carrinho de compras com bloqueio temporário de estoque e controle de expiração, a realização do checkout com seleção/cadastro de endereços de entrega e cálculo de frete, a aplicação de formas de pagamento multicanais (múltiplos cartões de crédito, cupons promocionais e cupons de troca), a validação transacional com consequente aprovação ou reprovação e impacto em estoque, o despacho e entrega logística pelo administrador, e o fluxo completo de solicitação, autorização, recebimento físico, reentrada opcional em estoque e emissão de cupom para trocas de produtos.

## 3. Descrição

O processo de vendas inicia-se com a interação do Cliente no catálogo da livraria, adicionando livros ao carrinho de compras. O sistema valida imediatamente a disponibilidade em estoque e realiza o bloqueio temporário dos exemplares, assegurando a reserva durante o prazo parametrizado do sistema (contado a partir do último item inserido). O Cliente pode alterar quantidades, visualizar subtotais e calcular prazos, sendo alertado aos 5 minutos restantes antes que a reserva expire e os itens sejam automaticamente desvinculados do carrinho e devolvidos ao estoque geral.

Ao prosseguir para a finalização da compra, o Cliente seleciona ou cadastra um endereço de entrega para o cálculo do frete e define a composição de pagamento. A liquidação pode combinar cupons de troca ilimitados, um único cupom promocional e um ou mais cartões de crédito cadastrados ou novos, respeitando o valor mínimo de R$ 10,00 por cartão (exceto quando complementando saldo de cupons) e prevendo a emissão automática de cupom de troca com a diferença caso os cupons excedam o valor total da compra. Com o pedido submetido no estado EM PROCESSAMENTO, o sistema submete a transação à validação financeira: se autorizada, o status transita para APROVADA e é efetuada a baixa definitiva do estoque; caso recusada, o status é alterado para REPROVADA e a reserva de estoque é desfeita.

Após a aprovação da venda, o Administrador assume o fluxo operacional selecionando compras para despacho, o que altera seu status para EM TRANSPORTE, e registrando posteriormente a conclusão da entrega, com transição para ENTREGUE. Estando a compra entregue, o Cliente pode abrir um pedido de troca de um ou mais itens. Esse pedido ingressa no estado EM TROCA, sendo avaliado pelo Administrador que, ao deferir, atribui o status TROCA AUTORIZADA e notifica o cliente. Por fim, ao receber fisicamente as mercadorias, o Administrador inspeciona e decide se as mesmas devem reentrar no estoque, registrando a conclusão no estado TROCADO e disparando a emissão de um novo cupom de troca disponibilizado na conta do Cliente.

## 4. Requisitos Funcionais

A tabela a seguir relaciona todos os Requisitos Funcionais do DRS realizados neste Caso de Uso, garantindo rastreabilidade integral:

| ID Requisito | Nome do Requisito | Grupo DRS |
| :--- | :--- | :--- |
| **RF0025** | Consulta de transações | Cadastro de Clientes |
| **RF0026** | Cadastro de endereços de entrega | Cadastro de Clientes |
| **RF0027** | Cadastro de cartões de crédito | Cadastro de Clientes |
| **RF0031** | Gerenciar carrinho de compra | Gerenciar Vendas Eletrônicas |
| **RF0032** | Definir quantidade de itens no para o carrinho | Gerenciar Vendas Eletrônicas |
| **RF0033** | Realizar compra | Gerenciar Vendas Eletrônicas |
| **RF0034** | Calcular frete | Gerenciar Vendas Eletrônicas |
| **RF0035** | Selecionar endereço de entrega | Gerenciar Vendas Eletrônicas |
| **RF0036** | Selecionar forma de pagamento | Gerenciar Vendas Eletrônicas |
| **RF0037** | Uso de cupom para pagamento | Gerenciar Vendas Eletrônicas |
| **RF0038** | Finalizar Compra | Gerenciar Vendas Eletrônicas |
| **RF0039** | Despachar produtos para entrega | Gerenciar Vendas Eletrônicas |
| **RF0040** | Produtos entregues | Gerenciar Vendas Eletrônicas |
| **RF0041** | Solicitar troca | Gerenciar Vendas Eletrônicas |
| **RF0042** | Autorizar trocas | Gerenciar Vendas Eletrônicas |
| **RF0043** | Visualização de trocas | Gerenciar Vendas Eletrônicas |
| **RF0044** | Confirmar recebimento de itens para troca | Gerenciar Vendas Eletrônicas |
| **RF0045** | Gerar cupom de troca após recebimento de itens | Gerenciar Vendas Eletrônicas |
| **RF0053** | Dar baixa em estoque | Controle de estoque |
| **RF0054** | Realizar reentrada em estoque | Controle de estoque |

## 5. Tipo de Caso de Uso

**Concreto**: é iniciado diretamente por um ator (o cliente, ao colocar um livro no carrinho).

## 6. Atores

| Nome do Ator | Tipo | Papel no Caso de Uso |
| :--- | :--- | :--- |
| **Cliente** | Primário | Interage na loja virtual montando o carrinho, configurando entrega, escolhendo pagamentos, finalizando a compra e solicitando trocas pós-entrega. |
| **Administrador** | Primário | Atua no módulo administrativo gerenciando o despacho de pedidos aprovados, confirmando a entrega, avaliando/autorizando solicitações de troca e confirmando o recebimento dos itens com decisão de reentrada no estoque. |
| **Sistema (Operadora de Cartão / Gateway)** | Secundário | Ator sistêmico externo invocado para processar, validar a veracidade dos cartões e autorizar as transações financeiras. |

## 7. Pré-condições

### 7.1. Permissão de Usuário
- O **Cliente** deve estar autenticado no sistema para acessar seus endereços de entrega previamente cadastrados, seus cartões de crédito preferenciais, seus cupons e para concluir a finalização da compra ou solicitar troca.
- O **Administrador** deve estar autenticado com credenciais de perfil administrativo para visualizar relatórios operacionais de vendas, alterar status de pedidos para despacho e entrega, e gerenciar autorizações e recebimentos de trocas.

### 7.2. Condições do Sistema
- Devem existir livros cadastrados e ativos no sistema com quantidade em estoque maior que zero para inclusão no carrinho.
- Deve haver parâmetros do sistema configurados para o tempo limite de bloqueio temporário de itens no carrinho (conforme [RN0044]).
- As tabelas de domínio com as bandeiras de cartão de crédito aceitas devem estar previamente populadas (conforme [RN0025], [RNF0013]).

## 8. Fluxo Principal

### P1. Adicionar e Gerenciar Itens no Carrinho de Compra
- **P1.1.** O Cliente navega pelo catálogo de livros, seleciona um título e aciona a opção de adicionar ao carrinho, definindo a quantidade desejada ([RF0031], [RF0032]).
- **P1.2.** O sistema valida a disponibilidade do item em estoque ([RN0031]). Caso a quantidade solicitada seja maior que o saldo em estoque, segue para **E1**.
- **P1.3.** O sistema insere o item no repositório temporário (carrinho de compra), calcula o subtotal e bloqueia temporariamente a quantidade correspondente em estoque para impedir que novas compras concorrentes a solicitem ([RN0044]).
- **P1.4.** O sistema inicia/reinicia a contagem do prazo limite parametrizado para o bloqueio da compra, tomando como marco o momento de inserção deste último item ([RN0044]).
- **P1.5.** O sistema monitora o tempo de permanência do carrinho. Faltando 5 minutos para o término do prazo, exibe notificação de alerta em tela ([RN0044]). Caso o tempo expire sem finalização, segue para **E3**.
- **P1.6.** O Cliente acessa a tela do carrinho de compra ([RF0031]). O sistema exibe a lista dos itens, quantidades, valores unitários, subtotais, tempo restante de reserva e o resumo financeiro preliminar.
- **P1.7.** O Cliente pode editar a quantidade de qualquer item na visualização do carrinho ([RF0032]). O sistema valida novamente a disponibilidade ([RN0031]), atualiza a reserva e recalcula os valores. Caso o Cliente remova um item manualmente, o sistema desbloqueia o estoque e atualiza a lista ([RF0031], [RN0045]).

### P2. Iniciar Procedimento de Compra (Checkout)
- **P2.1.** O Cliente aciona a opção "Finalizar Compra" a partir da tela do carrinho ([RF0033]).
- **P2.2.** O sistema realiza uma verificação de integridade entre os itens do carrinho e o estoque real ([RN0032]). Se houver alteração de disponibilidade, segue para **E2**.

### P3. Selecionar Endereço de Entrega e Calcular Frete
- **P3.1.** O sistema apresenta a lista dos endereços de entrega previamente associados ao cadastro do Cliente, identificados por frase curta ([RF0035], [RF0026], [RN0022], [RN0023]).
  - *Decisão:* Caso o Cliente opte por cadastrar um novo endereço de entrega neste momento, segue para **A1**.
- **P3.2.** O Cliente seleciona um endereço de entrega cadastrado.
- **P3.3.** O sistema calcula o valor do frete e o prazo estimado com base nos itens selecionados e no CEP do endereço apontado ([RF0034]).
- **P3.4.** O sistema atualiza o resumo do pedido somando o frete ao subtotal dos livros.

### P4. Selecionar Forma de Pagamento e Aplicar Cupons
- **P4.1.** O sistema exibe as formas de pagamento disponíveis: cupons de troca vinculados ao Cliente, campo para inclusão de cupom promocional e a lista de cartões de crédito previamente salvos em seu perfil com o cartão preferencial em destaque ([RF0036], [RF0037], [RF0027], [RN0024], [RN0025]).
  - *Decisão 1:* Caso o Cliente deseje cadastrar um novo cartão de crédito para a compra, segue para **A2**.
  - *Decisão 2:* Caso o Cliente utilize cupons cujo valor seja suficiente para cobrir integralmente a compra, segue para **A3**.
  - *Decisão 3:* Caso o Cliente opte por pagar utilizando dois ou mais cartões de crédito, segue para **A4**.
- **P4.2.** O Cliente seleciona cupons de troca disponíveis e/ou informa um cupom promocional válido ([RF0036], [RF0037]).
  - O sistema valida que apenas um cupom promocional seja aplicado ([RN0033]). Se for informado mais de um, segue para **E5**.
- **P4.3.** O Cliente seleciona um cartão de crédito cadastrado para quitar o saldo remanescente da compra ([RF0036]).
- **P4.4.** O sistema valida as regras monetárias de composição de pagamento:
  - Prioriza o valor máximo dos cupons ([RN0035]).
  - Se o pagamento for exclusivamente via cartão, verifica se o valor alocado atinge o piso mínimo de R$ 10,00 ([RN0034]).
  - Caso o cartão esteja apenas complementando o saldo após o abatimento máximo dos cupons, o sistema permite valor inferior a R$ 10,00 no cartão ([RN0035]). Se violado o valor mínimo sem uso de cupons, segue para **E6**.

### P5. Revisar e Finalizar a Compra
- **P5.1.** O sistema exibe o resumo consolidado da compra: relação de livros, quantidades, valores, endereço de entrega selecionado, frete calculado, cupons aplicados, cartão selecionado e valor total a faturar.
- **P5.2.** O Cliente confirma e aciona o botão "Confirmar Compra" ([RF0038]).
- **P5.3.** O sistema persiste o pedido na base de dados com data, hora e associação ao Cliente ([RNF0012]), limpa o carrinho e atribui imediatamente ao pedido o status **EM PROCESSAMENTO** ([RF0038]).
  - **[ESTADO ATRIBUÍDO: EM PROCESSAMENTO | Ator: Cliente | Evento: Finalização da compra]**
- **P5.4.** O sistema exibe mensagem de confirmação com o número do pedido gerado e informa que o pagamento está em análise.

### P6. Processar e Validar Pagamento
- **P6.1.** O sistema submete a forma de pagamento ao processo de validação, conferindo a autenticidade e validade dos cupons utilizados e solicitando autorização transacional à respectiva operadora de cartão de crédito ([RN0037]).
  - *Decisão:* Caso a operadora recuse o pagamento ou haja invalidade nos cupons, segue para **E4**.
- **P6.2.** Com o retorno afirmativo de autorização da operadora e aprovação dos cupons, o sistema altera o status da compra para **APROVADA** ([RN0038]).
  - **[ESTADO ATRIBUÍDO: APROVADA | Ator: Sistema / Processador de Pagamento | Evento: Validação e autorização do pagamento com sucesso]**
- **P6.3.** O sistema efetiva a compra e dá baixa definitiva no estoque para a quantidade de todos os itens vendidos ([RF0053], [RN0028]).
- **P6.4.** Se cupons promocionais ou de troca foram utilizados, o sistema altera seus status para utilizados, impedindo novo uso.

### P7. Despachar Produtos para Entrega (Administrador)
- **P7.1.** O Administrador acessa o módulo de gerenciamento de vendas e consulta a lista de pedidos que possuem status **APROVADA** ([RF0039]).
- **P7.2.** O Administrador seleciona o pedido para remessa e aciona a opção "Despachar para Entrega" ([RF0039]).
- **P7.3.** O sistema altera o status da compra para **EM TRANSPORTE** ([RF0039], [RN0039]).
  - **[ESTADO ATRIBUÍDO: EM TRANSPORTE | Ator: Administrador | Evento: Seleção e despacho do pedido aprovado para remessa logística]**
- **P7.4.** O sistema registra o log da operação ([RNF0012]) e emite mensagem de sucesso.

### P8. Confirmar Entrega do Pedido (Administrador)
- **P8.1.** Após a conclusão do trajeto pela transportadora, o Administrador consulta o pedido com status **EM TRANSPORTE** ([RF0040]).
- **P8.2.** O Administrador confirma a conclusão da entrega acionando a opção "Confirmar Entrega" ([RF0040]).
- **P8.3.** O sistema altera o status da compra para **ENTREGUE** ([RF0040], [RN0040]).
  - **[ESTADO ATRIBUÍDO: ENTREGUE | Ator: Administrador | Evento: Confirmação do recebimento físico pelo cliente]**
- **P8.4.** O sistema registra a data/hora da entrega e atualiza o histórico do pedido ([RNF0012]).

### P9. Solicitar Troca de Itens da Compra (Cliente)
- **P9.1.** O Cliente acessa seu perfil e entra na consulta de transações realizadas ([RF0025], [RF0041]).
- **P9.2.** O Cliente seleciona uma compra e verifica os itens entregues. Caso o status do pedido não seja ENTREGUE, segue para **E7**.
  - *Decisão:* Caso o Cliente solicite a troca de toda a compra (todos os itens), segue para **A5**.
- **P9.3.** O Cliente seleciona o(s) item(ns) específico(s) da compra que deseja trocar, informa o motivo da troca e observações adicionais, acionando o botão "Solicitar Troca" ([RF0041], [RN0043]).
- **P9.4.** O sistema registra a solicitação gerando um pedido de troca com data, itens e motivo, e atribui à solicitação o status **EM TROCA** ([RF0041], [RN0041]).
  - **[ESTADO ATRIBUÍDO: EM TROCA | Ator: Cliente | Evento: Submissão de solicitação de troca de itens de compra entregue]**
- **P9.5.** O sistema emite confirmação de registro e instrui o Cliente a aguardar a avaliação da loja.

### P10. Autorizar Troca (Administrador)
- **P10.1.** O Administrador acessa a tela de visualização de trocas e lista todas as solicitações com status **EM TROCA** ([RF0043]).
- **P10.2.** O Administrador analisa os dados do pedido de troca e aciona a opção "Autorizar Troca" ([RF0042]).
- **P10.3.** O sistema altera o status da troca para **TROCA AUTORIZADA** ([RF0042]).
  - **[ESTADO ATRIBUÍDO: TROCA AUTORIZADA | Ator: Administrador | Evento: Análise e autorização formal da solicitação de troca]**
- **P10.4.** O sistema gera automaticamente uma notificação formal ao Cliente informando que a troca foi autorizada e fornecendo as orientações para o envio dos produtos ([RN0046]).

### P11. Confirmar Recebimento dos Itens e Emissão do Cupom (Administrador)
- **P11.1.** O Administrador, ao receber fisicamente a encomenda com os itens devolvidos pelo Cliente, localiza a solicitação no sistema ([RF0044]).
- **P11.2.** O Administrador aciona "Confirmar Recebimento de Itens" e o sistema apresenta a opção obrigatória: "Os itens recebidos deverão retornar ao estoque?" ([RF0044]).
  - *Decisão:* Caso o Administrador informe que os itens NÃO devem retornar ao estoque (ex.: produto avariado), segue para **A6**.
- **P11.3.** O Administrador confirma que os itens retornarão ao estoque.
- **P11.4.** O sistema dá reentrada em estoque dos respectivos itens e quantidades ([RF0054], [RF0044]).
- **P11.5.** O sistema altera o status da solicitação/compra para **TROCADO** ([RN0042]).
  - **[ESTADO ATRIBUÍDO: TROCADO | Ator: Administrador | Evento: Confirmação de recebimento físico dos itens no centro de distribuição]**
- **P11.6.** O sistema gera automaticamente um novo cupom de troca com valor correspondente ao total dos produtos devolvidos e o disponibiliza na conta do Cliente para ser utilizado em compras futuras ([RF0045]).
- **P11.7.** O sistema encerra o ciclo de vida do pedido de troca, registrando os logs pertinentes ([RNF0012]).

## 9. Fluxos Alternativos

### A1. Inclusão de Novo Endereço de Entrega no Checkout
*Este fluxo é iniciado a partir do passo P3.1 quando o Cliente escolhe a opção "Cadastrar Novo Endereço".*
- **A1.1.** O sistema exibe o formulário de cadastro de endereço com os campos obrigatórios: Tipo de Residência, Tipo de Logradouro, Logradouro, Número, Bairro, CEP, Cidade, Estado, País e o campo opcional Observações ([RN0023], [RNF0034]).
- **A1.2.** O Cliente preenche as informações e solicita a identificação por uma frase curta de identificação ([RF0026]).
- **A1.3.** O sistema oferece uma caixa de seleção permitindo que o novo endereço seja incorporado definitivamente ao perfil do Cliente ([RF0035]).
- **A1.4.** O Cliente confirma a inclusão. O sistema valida os campos obrigatórios e persiste o endereço associado ao Cliente.
- **A1.5.** O novo endereço passa a ser o endereço selecionado para a entrega da compra corrente.
- *O fluxo segue para o passo P3.3.*

### A2. Inclusão de Novo Cartão de Crédito no Checkout
*Este fluxo é iniciado a partir do passo P4.1 quando o Cliente escolhe a opção "Adicionar Novo Cartão".*
- **A2.1.** O sistema exibe o formulário com os campos de cartão de crédito: Número do Cartão, Nome Impresso no Cartão, Bandeira e Código de Segurança ([RN0024]).
- **A2.2.** O Cliente informa os dados cadastrais e seleciona uma bandeira registrada no sistema ([RN0025]).
- **A2.3.** O sistema apresenta a opção de marcar o cartão para incorporação definitiva ao perfil do Cliente e opção de torná-lo preferencial ([RF0036], [RF0027]).
- **A2.4.** O Cliente confirma a inclusão. O sistema valida a conformidade dos dados e adiciona o cartão à compra em andamento (e à carteira do perfil, se solicitado).
- *O fluxo segue para o passo P4.3.*

### A3. Pagamento com Cupons Superando o Valor da Compra (Geração de Troco em Cupom)
*Este fluxo é iniciado a partir do passo P4.1 quando o Cliente seleciona cupons de troca e/ou promocional cujo valor total supera o valor total da compra.*
- **A3.1.** O sistema calcula o saldo total dos cupons informados.
- **A3.2.** O sistema verifica se há cupons desnecessários sendo adicionados que superem a compra sem precisão ([RN0036]). Caso o Cliente tenha selecionado mais cupons do que o suficiente para cobrir a compra, o sistema desabilita e rejeita a inclusão do cupom excedente desnecessário ([RN0036]).
- **A3.3.** O sistema aplica os cupons necessários até cobrir o valor total da compra.
- **A3.4.** O sistema calcula a diferença exata entre o valor dos cupons aplicados e o valor total do pedido e programa a geração de um novo cupom de troca com esse valor de sobra ([RN0036]).
- **A3.5.** O valor cobrado via cartão de crédito é zerado.
- *O fluxo segue para o passo P5.1.*

### A4. Pagamento com Múltiplos Cartões de Crédito
*Este fluxo é iniciado a partir do passo P4.1 quando o Cliente opta por dividir o valor a pagar em dois ou mais cartões de crédito.*
- **A4.1.** O Cliente seleciona dois ou mais cartões (previamente cadastrados ou novos inseridos via A2) e informa o montante que deseja debitar em cada cartão ([RF0036], [RN0034]).
- **A4.2.** O sistema valida se o somatório dos valores atribuídos a cada cartão é igual ao valor restante do pedido após o abatimento dos cupons ([RF0037]).
- **A4.3.** O sistema valida se o montante alocado em cada cartão é igual ou superior a R$ 10,00 ([RN0034]). Se algum cartão tiver valor inferior a R$ 10,00 sem a presença de cupons, segue para **E6**.
- **A4.4.** O sistema registra a divisão dos lançamentos para submissão conjunta à operadora.
- *O fluxo segue para o passo P5.1.*

### A5. Solicitação de Troca de Toda a Compra (Troca Total)
*Este fluxo é iniciado a partir do passo P9.2 quando o Cliente solicita a troca integral de todos os itens do pedido.*
- **A5.1.** O Cliente seleciona a opção "Trocar Compra Completa" ([RF0041], [RN0041]).
- **A5.2.** O sistema marca todos os itens pertencentes ao pedido e atribui o status **EM TROCA** ao pedido global de compra ([RN0041]).
  - **[ESTADO ATRIBUÍDO: EM TROCA | Ator: Cliente | Evento: Solicitação de troca de todos os itens da compra]**
- **A5.3.** O sistema emite mensagem com o número de protocolo de troca total.
- *O fluxo segue para o passo P10.1.*

### A6. Recebimento de Itens de Troca sem Retorno ao Estoque
*Este fluxo é iniciado a partir do passo P11.2 quando o Administrador informa que os itens recebidos NÃO devem retornar ao estoque.*
- **A6.1.** O Administrador seleciona a opção "Não" quanto à reentrada em estoque dos itens recebidos (justificado por produto quebrado, com páginas rasgadas ou sem condições comerciais) ([RF0044]).
- **A6.2.** O sistema não executa a rotina de reentrada em estoque ([RF0054]), mantendo o inventário inalterado.
- **A6.3.** O sistema altera o status da solicitação/compra para **TROCADO** ([RN0042]).
  - **[ESTADO ATRIBUÍDO: TROCADO | Ator: Administrador | Evento: Confirmação de recebimento físico de itens sem aproveitamento em estoque]**
- **A6.4.** O sistema prossegue normalmente com a geração do cupom de troca correspondente ao valor dos produtos para ressarcir o Cliente ([RF0045]).
- *O fluxo segue para o passo P11.7.*

## 10. Fluxos de Exceção

### E1. Estoque Insuficiente ao Adicionar no Carrinho
*Este fluxo ocorre a partir do passo P1.2 quando a quantidade solicitada pelo Cliente supera o saldo disponível em estoque.*
- **E1.1.** O sistema impede a inclusão da quantidade pretendida no carrinho ([RN0031]).
- **E1.2.** O sistema exibe mensagem de alerta informando a quantidade máxima disponível no momento ou a indisponibilidade total do livro ([RN0031]).
- *O fluxo retorna ao passo P1.1 permitindo nova seleção.*

### E2. Alteração de Estoque durante a Permanência no Carrinho
*Este fluxo ocorre a partir dos passos P1.6 ou P2.2 quando há modificação ou esgotamento de estoque antes da finalização da compra.*
- **E2.1.** O sistema exibe imediatamente uma notificação em destaque ao Cliente alertando que houve alteração na disponibilidade de itens de seu carrinho ([RN0032]).
- **E2.2.** Se o saldo do livro diminuiu, o sistema atualiza automaticamente a quantidade do item no carrinho para o limite disponível ([RN0032]).
- **E2.3.** Se o estoque foi totalmente zerado por outra transação efetivada, o sistema remove automaticamente o item do carrinho e emite mensagem de alerta informando a exclusão compulsória ([RN0032]).
- *O fluxo retorna ao passo P1.6 para revisão do carrinho.*

### E3. Expiração do Prazo de Bloqueio Temporário do Carrinho
*Este fluxo ocorre a partir do passo P1.5 quando o prazo limite parametrizado para conclusão da compra expira.*
- **E3.1.** O sistema identifica o esgotamento do tempo limite de bloqueio temporário (contado desde o último item inserido) ([RN0044]).
- **E3.2.** O sistema retira o bloqueio temporário, liberando os itens para que fiquem disponíveis para outros clientes da loja ([RN0044]).
- **E3.3.** O sistema retira do carrinho todos os itens do produto cujo prazo foi expirado ([RN0045]).
- **E3.4.** Na listagem do carrinho, o sistema exibe os produtos removidos por expiração de prazo e desabilita a opção "Finalizar Compra", indicando que os itens deverão ser readicionados manualmente ([RNF0042]).
- *O fluxo retorna ao passo P1.1.*

### E4. Reprovação da Forma de Pagamento
*Este fluxo ocorre a partir do passo P6.1 quando a operadora de cartão de crédito não autoriza a transação ou cupons são invalidados.*
- **E4.1.** O sistema recebe a recusa da operadora ou constata vício/invalidação nos cupons ([RN0037]).
- **E4.2.** O sistema altera imediatamente o status da compra de EM PROCESSAMENTO para **REPROVADA** ([RN0038]).
  - **[ESTADO ATRIBUÍDO: REPROVADA | Ator: Sistema / Processador de Pagamento | Evento: Recusa de autorização bancária ou reprovação dos cupons]**
- **E4.3.** O sistema cancela a reserva dos itens, desbloqueando-os e mantendo-os no estoque sem realizar qualquer baixa ([RN0028]).
- **E4.4.** O sistema envia notificação de reprovação ao Cliente com as instruções de contato ou opção de tentar uma nova compra.
- *O caso de uso é encerrado.*

### E5. Inserção de Múltiplos Cupons Promocionais
*Este fluxo ocorre a partir do passo P4.2 quando o Cliente tenta aplicar mais de um cupom promocional no mesmo pedido.*
- **E5.1.** O sistema identifica que já existe um cupom promocional ativo na composição de pagamento ([RN0033]).
- **E5.2.** O sistema bloqueia a inserção do segundo cupom promocional e exibe mensagem de erro: "Apenas um cupom promocional pode ser utilizado por compra." ([RN0033]).
- *O fluxo retorna ao passo P4.2.*

### E6. Violação do Valor Mínimo de Cartão de Crédito
*Este fluxo ocorre a partir dos passos P4.4 ou A4.3 quando o valor atribuído a qualquer cartão de crédito é inferior a R$ 10,00 sem haver complementação com cupons.*
- **E6.1.** O sistema detecta que o valor preenchido para o cartão é menor que R$ 10,00 e que o pedido não possui cupons abatendo o saldo ([RN0034], [RN0035]).
- **E6.2.** O sistema emite mensagem de impedimento: "O valor mínimo para pagamento em cada cartão de crédito deve ser de R$ 10,00." ([RN0034]).
- *O fluxo retorna ao passo P4.3 permitindo a readequação dos valores.*

### E7. Solicitação de Troca para Compra Não Elegível
*Este fluxo ocorre a partir do passo P9.2 quando o Cliente tenta solicitar troca para uma compra cujo status seja diferente de ENTREGUE.*
- **E7.1.** O sistema verifica o status da compra selecionada e identifica que ainda não está no status ENTREGUE (ex.: EM PROCESSAMENTO, APROVADA ou EM TRANSPORTE) ([RN0043]).
- **E7.2.** O sistema desabilita o botão de troca e exibe mensagem: "A solicitação de troca somente é permitida para pedidos com entrega confirmada (status ENTREGUE)." ([RN0043]).
- *O fluxo retorna à listagem de transações de P9.1.*

## 11. Protótipos de Tela

Abaixo são apresentados os protótipos de tela estruturados e suas respectivas tabelas de especificação de elementos, com mapeamento direto para os passos dos fluxos.

### 11.1. Tela do Carrinho de Compras (`carrinho.html`)

Através da tela do carrinho de compras, o cliente visualiza os livros selecionados para aquisição e gerencia a composição preliminar de seu pedido antes de prosseguir para o checkout.

Nesta interface, cada item é exibido em um card estruturado com capa, título, autor, preço unitário, quantidade editável (com botões de incremento e decremento respeitando a disponibilidade de estoque) e subtotal calculado. A tela destaca o cronômetro regressivo da reserva temporária de estoque associada ao pedido, contabilizada a partir do último produto adicionado. Faltando 5 minutos para a expiração do prazo, o sistema altera a coloração do cronômetro para destaque de alerta e exibe mensagem preventiva alertando que o prazo está terminando.

Caso o tempo limite se esgote sem a finalização da compra, os itens expirados são desabilitados visualmente com uma tarja de alerta indicando a perda da reserva, o botão "Continuar para Pagamento" é bloqueado compulsoriamente e o cliente é instruído a readicionar os produtos para revalidar o estoque, em estrito cumprimento às regras do sistema.

![Protótipo da tela do carrinho de compras](../slides/img/entrega-02-04-carrinho.png)

#### Tabela de Elementos: Tela do Carrinho de Compras

| Elemento | Tipo | Status | Tam | Comportamento | Passo Vinculado |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Lista de Itens do Carrinho** | Container/Grid | Exibição | Variável | Lista os livros reservados, capa, título, autor e valor unitário. | P1.6 |
| **Botão Diminuir Qtd (`-`)** | Botão | Habilitado | Pequeno | Decrementa a quantidade do item em 1 (mínimo 1). Recalcula reserva e subtotal. | P1.7 |
| **Campo Quantidade** | Numérico | Habilitado | 3 dígitos | Exibe e permite editar a quantidade de exemplares do livro. | P1.7, RF0032 |
| **Botão Aumentar Qtd (`+`)** | Botão | Habilitado | Pequeno | Incrementa a quantidade em 1 se houver estoque suficiente. Caso contrário, aciona E1. | P1.7, RN0031 |
| **Subtotal do Item** | Texto Monetário | Exibição | - | Exibe o produto do preço unitário pela quantidade. | P1.6 |
| **Botão Remover** | Link/Botão | Habilitado | - | Remove o item do carrinho e desbloqueia imediatamente o estoque. | P1.7, RN0045 |
| **Cronômetro de Bloqueio** | Label Dinâmico | Exibição | - | Contagem regressiva do tempo parametrizado. Exibe alerta aos 5 min e aciona E3 se zerar. | P1.4, P1.5, RN0044 |
| **Aviso de Expiração** | Alerta (Banner) | Condicional | - | Exibido quando o prazo encerra. Desabilita botão de compra até nova adição. | E3.4, RNF0042 |
| **Resumo Financeiro** | Bloco de Texto | Exibição | - | Apresenta soma dos produtos, frete preliminar e total geral. | P1.6 |
| **Continuar para Pagamento**| Botão Principal | Habilitado | - | Direciona o Cliente para a etapa de checkout. Desabilitado se carrinho expirado. | P2.1, RF0033 |

### 11.2. Tela de Checkout (Endereço, Frete e Pagamento) (`pagamento.html`)

A tela de checkout consolida todas as decisões logísticas e financeiras indispensáveis para a conclusão da venda, dividida em blocos operacionais de fácil navegação: Endereço de Entrega, Cupons de Desconto/Troca, Cartões de Crédito e Resumo do Pedido.

Na seção de entrega, o cliente pode selecionar um de seus endereços previamente cadastrados através de seletores do tipo radio button ou acionar a expansão do formulário de novo endereço, que permite preencher todos os dados logísticos obrigatórios e optar pela sua gravação permanente no perfil. A seleção ou alteração do endereço dispara imediatamente o recálculo do valor de frete exibido no resumo lateral.

Na seção de pagamentos, o cliente tem à disposição a lista de seus cupons de troca disponíveis (podendo selecionar múltiplos cupons) e o campo para inclusão de um cupom promocional único, sendo impedido de aplicar mais de uma promoção na mesma compra. Para o saldo remanescente, são apresentados os cartões de crédito cadastrados (com o preferencial pré-selecionado) e a opção de adicionar novo cartão. O cliente pode distribuir o valor a pagar entre múltiplos cartões, sendo validado pelo sistema o piso mínimo de R$ 10,00 por cartão, exceto quando o cartão estiver complementando saldo após o aproveitamento máximo dos cupons. Caso os cupons superem o total do pedido, a tela exibe o valor do saldo excedente que será revertido em um novo cupom de troca. O botão "Finalizar Compra" valida a integridade do rateio financeiro e submete o pedido para o status EM PROCESSAMENTO.

![Protótipo da tela de checkout: endereço, cupons e cartões](../slides/img/entrega-02-05-checkout.png)

#### Tabela de Elementos: Tela de Checkout

| Elemento | Tipo | Status | Tam | Comportamento | Passo Vinculado |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Radio Endereços de Entrega** | Radio Button | Obrigatório | - | Permite escolher 1 endereço de entrega. Dispara recálculo de frete. | P3.1, P3.2, RF0035 |
| **Botão Novo Endereço** | Botão | Habilitado | - | Abre formulário de novo endereço no checkout. | A1.1, RF0026 |
| **Check Salvar Endereço Perfil** | Checkbox | Opcional | - | Permite incorporar novo endereço ao perfil do cliente. | A1.3, RF0035 |
| **Lista de Cupons de Troca** | Checkbox List | Habilitado | - | Permite marcar cupons de troca disponíveis. Deduz do valor a pagar. | P4.1, P4.2, RF0037 |
| **Campo Cupom Promocional** | Alfanumérico | Habilitado | 20 | Permite digitar código de cupom promocional. Valida unicidade via RN0033. | P4.2, RN0033, E5 |
| **Lista de Cartões Salvos** | Checkbox List | Habilitado | - | Lista cartões do cliente com preferencial destacado. Permite multi-seleção. | P4.1, RF0027, RN0034 |
| **Campo Valor do Cartão** | Moeda | Condicional | 10 | Campo numérico para rateio de valor por cartão (mínimo R$ 10,00 ou resíduo). | P4.4, RN0034, RN0035 |
| **Botão Novo Cartão** | Botão | Habilitado | - | Abre campos para número, titular, bandeira registrada e CVV. | A2.1, RN0024, RN0025 |
| **Check Salvar Cartão Perfil** | Checkbox | Opcional | - | Salva dados do cartão no cadastro de clientes. | A2.3, RF0036 |
| **Resumo de Pagamento** | Bloco de Texto | Exibição | - | Exibe Total, Abatimento de Cupons e Restante a ratear em cartões. | P5.1 |
| **Botão Finalizar Compra** | Botão Principal | Habilitado | - | Valida regras financeiras e cria pedido com status EM PROCESSAMENTO. | P5.2, P5.3, RF0038 |

### 11.3. Tela de Pedidos e Solicitação de Troca (Cliente) (`pedidos.html` e `troca.html`)

Esta interface atende tanto à consulta do histórico de transações do cliente quanto à iniciação do procedimento de pós-venda para troca de produtos.

Na listagem geral de pedidos (`pedidos.html`), o cliente visualiza o histórico de suas compras ordenadas cronologicamente, com identificador do pedido, data da compra, total faturado e um badge estilizado indicando o status corrente (EM PROCESSAMENTO, APROVADA, REPROVADA, EM TRANSPORTE, ENTREGUE ou TROCADO). Ao expandir os detalhes de um pedido, são exibidos os livros adquiridos com seus respectivos valores e quantidades.

O botão "Solicitar Troca" é disponibilizado de forma estritamente condicional: ele permanece ativo apenas para compras cujo status seja ENTREGUE. Caso o cliente tente acionar a troca em pedidos com outros status, o sistema emite mensagem de impedimento. Ao acionar a troca, o cliente é direcionado à tela de solicitação (`troca.html`), onde visualiza os dados do exemplar, seleciona o motivo da devolução através de um combobox obrigatório (produto danificado, produto incorreto ou outro motivo) e insere observações descritivas sobre o problema. Ao confirmar o envio, o sistema registra a requisição com o status EM TROCA e exibe o protocolo ao cliente.

![Protótipo da tela do pedido do cliente](../slides/img/entrega-02-06-pedido-do-cliente.png)

![Protótipo da tela de solicitação de troca](../slides/img/entrega-02-07-troca.png)

#### Tabela de Elementos: Tela de Pedidos e Solicitação de Troca

| Elemento | Tipo | Status | Tam | Comportamento | Passo Vinculado |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Listagem de Pedidos** | Tabela/Cards | Exibição | - | Lista pedidos do cliente com número, data, total e badge de status. | P9.1, RF0025 |
| **Badge de Status** | Label Colorido | Exibição | - | Exibe status da compra (EM PROCESSAMENTO, APROVADA, ENTREGUE, etc.). | P9.2 |
| **Botão Solicitar Troca** | Botão | Condicional | - | Habilitado apenas se status for ENTREGUE. Se não, aciona E7. | P9.2, RN0043, E7 |
| **Combo Motivo da Troca** | Select/Dropdown | Obrigatório | - | Seleção do motivo (Avariado, Incorreto, Outros). | P9.3 |
| **Campo Observações** | Texto Longo | Opcional | 500 | Detalhamento do motivo da troca pelo cliente. | P9.3 |
| **Enviar Solicitação** | Botão Principal | Habilitado | - | Persiste pedido de troca com status EM TROCA e exibe confirmação. | P9.4, RF0041, RN0041 |

### 11.4. Tela de Gerenciamento de Pedidos - Despacho e Entrega (Administrador) (`admin/pedidos.html` e `admin/pedido-detalhes.html`)

O painel administrativo de gestão de pedidos permite à equipe operacional monitorar, filtrar e gerenciar o ciclo logístico de todas as vendas do e-commerce da livraria.

A tela inicial (`admin/pedidos.html`) oferece filtros avançados por número do pedido, nome do cliente, mês/ano de realização, valor mínimo e um seletor de status que possibilita isolar pedidos conforme a fase operacional (EM PROCESSAMENTO, APROVADA, REPROVADA, EM TRANSPORTE ou ENTREGUE). A listagem apresenta os dados essenciais de cada pedido em formato de tabela responsiva, com acesso rápido à tela de detalhes.

Na visualização detalhada do pedido (`admin/pedido-detalhes.html`), o administrador tem acesso aos dados cadastrais do comprador, endereço de entrega, composição de pagamentos efetuados e à lista completa de livros faturados. No painel lateral de ações, os botões de transição de estado são habilitados de acordo com o estado atual da venda e as regras de negócio: compras com status APROVADA exibem o botão de comando "Despachar para Entrega" (que avança o status para EM TRANSPORTE); compras com status EM TRANSPORTE exibem o botão "Confirmar Entrega" (que atualiza o status para ENTREGUE). Qualquer alteração de status é automaticamente registrada no log de auditoria com data, hora e usuário logado.

![Protótipo da tela do pedido para o administrador](../slides/img/entrega-02-12-pedido-adm.png)

#### Tabela de Elementos: Gestão de Pedidos (Administrador)

| Elemento | Tipo | Status | Tam | Comportamento | Passo Vinculado |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Filtro por Status** | Dropdown | Opcional | - | Permite filtrar por APROVADA, EM TRANSPORTE, ENTREGUE, etc. | P7.1, P8.1 |
| **Tabela de Pedidos** | Grid de Dados | Exibição | - | Exibe número, cliente, data, valor e status da venda. | P7.1, P8.1 |
| **Botão Despachar Pedido**| Botão de Ação | Habilitado | - | Visível para compras APROVADA. Altera status para EM TRANSPORTE. | P7.2, P7.3, RF0039 |
| **Confirmar Entrega** | Botão de Ação | Habilitado | - | Visível para compras EM TRANSPORTE. Altera status para ENTREGUE. | P8.2, P8.3, RF0040 |

### 11.5. Tela de Gestão de Trocas - Autorização e Recebimento (Administrador) (`admin/trocas.html`)

A tela de gerenciamento de trocas centraliza o atendimento e o processamento de todas as solicitações de pós-venda submetidas pelos clientes.

Na área principal, as requisições são apresentadas em cards estruturados contendo o número do protocolo, o pedido de origem, o nome do cliente, o livro objeto da troca, a quantidade, a data da solicitação, o motivo apontado e o status corrente da troca.

O comportamento dos botões operacionais é rigorosamente condicionado ao status da solicitação:
- Para solicitações com status EM TROCA, o administrador dispõe dos botões "Autorizar Troca" e "Negar Troca". Ao acionar a autorização, o sistema transita o status para TROCA AUTORIZADA e emite uma notificação automática ao cliente com instruções para envio da encomenda.
- Para solicitações com status TROCA AUTORIZADA, fica habilitado o botão "Confirmar Recebimento". Ao ser acionado após a chegada da mercadoria física no centro de distribuição, o sistema exibe uma janela modal interativa com a pergunta obrigatória: "Os itens recebidos deverão retornar ao estoque comercial?".

Se o administrador selecionar "Sim", o sistema executa a reentrada dos itens no estoque físico; se selecionar "Não" (em casos de mercadoria danificada ou irrecuperável), o estoque permanece inalterado. Em ambos os cenários, o sistema transita o status da troca para TROCADO e gera automaticamente um novo cupom de troca com validade e saldo equivalente ao valor dos livros devolvidos, vinculando-o à conta do cliente para uso imediato em novas compras.

![Protótipo da tela de gestão de trocas](../slides/img/entrega-02-13-trocas-adm.png)

#### Tabela de Elementos: Gestão de Trocas (Administrador)

| Elemento | Tipo | Status | Tam | Comportamento | Passo Vinculado |
| :--- | :--- | :--- | :---: | :--- | :--- |
| **Grid de Solicitações** | Tabela | Exibição | - | Lista trocas com protocolo, pedido, cliente, livro e status. | P10.1, RF0043 |
| **Botão Autorizar Troca**| Botão | Condicional | - | Visível para status EM TROCA. Transita para TROCA AUTORIZADA e notifica. | P10.2, P10.3, RF0042, RN0046 |
| **Confirmar Recebimento**| Botão | Condicional | - | Visível para status TROCA AUTORIZADA. Abre modal de estoque. | P11.1, P11.2, RF0044 |
| **Opção Sim (Retorno)** | Botão Modal | Habilitado | - | Executa reentrada em estoque (RF0054), status TROCADO e gera cupom. | P11.3, P11.4, P11.5, RF0045 |
| **Opção Não (Sem Estoque)**| Botão Modal | Habilitado | - | Não dá reentrada (A6), transita status para TROCADO e gera cupom. | A6.1, A6.2, A6.3, RF0045 |

## 12. Pós-condições

Ao término da execução do caso de uso, o sistema atinge um dos seguintes estados persistidos:
1. **Compra Aprovada:** O pedido é persistido com status **APROVADA**, os cupons são consumidos, a baixa no estoque físico é consolidada ([RF0053]) e o pedido fica aguardando despacho.
2. **Compra Reprovada:** O pedido é registrado com status **REPROVADA**, os livros são desbloqueados e restaurados ao estoque livre ([RN0028]) e nenhuma cobrança é concretizada.
3. **Carrinho Expirado:** A reserva temporária é revogada, os itens são removidos do carrinho e o estoque é totalmente liberado para outros clientes ([RN0044], [RN0045]).
4. **Pedido em Transporte:** O status do pedido é alterado para **EM TRANSPORTE**, iniciando a remessa logística externa ([RF0039]).
5. **Pedido Entregue:** O status do pedido é alterado para **ENTREGUE**, habilitando a abertura de pós-venda e troca ([RF0040]).
6. **Troca em Andamento:** Solicitação registrada com status **EM TROCA** ou **TROCA AUTORIZADA**, com cliente formalmente notificado ([RF0041], [RF0042], [RN0046]).
7. **Troca Finalizada:** Solicitação com status **TROCADO**, itens reingressados ou não no estoque conforme decisão administrativa ([RF0054]), e novo cupom de troca com validade registrado na conta do Cliente ([RF0045]).

## 13. Requisitos Não-Funcionais

| ID RNF | Nome | Descrição e Aplicação no Caso de Uso |
| :--- | :--- | :--- |
| **RNF0011** | Tempo de resposta para consultas | Toda consulta realizada (busca de carrinho, consulta de pedidos e listagem de trocas) deve responder em no máximo 1 segundo. |
| **RNF0012** | Log de transação | Para toda operação de escrita (criação de pedido, alteração de status para Aprovada/Reprovada/Transporte/Entregue, autorização e recebimento de troca) devem ser registrados data, hora, usuário responsável e dados alterados. |
| **RNF0034** | Alteração apenas de endereços | O sistema deve possibilitar que novos endereços de entrega sejam cadastrados ou selecionados no fluxo de checkout sem a necessidade de alteração dos demais dados cadastrais do cliente. |
| **RNF0042** | Apresentar itens retirados do carrinho | Na tela do carrinho, devem ser mantidos visíveis os itens removidos por terem atingido o prazo limite de expiração, com a opção "Finalizar Compra" desabilitada até que sejam adicionados novamente. |

## 14. Ponto de Extensão

| Identificador | Nome do Ponto de Extensão | Tipo | Ponto de Invocação | Descrição |
| :--- | :--- | :---: | :--- | :--- |
| **PE01** | Validar Transação de Pagamento | Include | Passo P6.1 | Comunica-se com as adquirentes e validação de cupons para autorização de crédito. |
| **PE02** | Calcular Frete e Prazos | Include | Passo P3.3 | Consulta serviço logístico com base no CEP do endereço de entrega e peso/cubagem. |
| **PE03** | Gerar Cupom de Troca | Include | Passos P11.6 e A3.4 | Emite e persiste cupom de troca único com validade e saldo na carteira do cliente. |
| **PE04** | Notificar Cliente | Extend | Passos P10.4 e E4.4 | Dispara e-mail/notificação push ao cliente informando autorização de troca ou reprovação. |

## 15. Critérios de Aceite

1. **Bloqueio e Expiração do Carrinho:**
   - O sistema deve reservar o estoque no momento em que o item entra no carrinho ([RN0044]).
   - A contagem regressiva deve ser reiniciada tendo como base o último livro inserido ([RN0044]).
   - Faltando 5 minutos para o vencimento, o sistema deve exibir alerta na tela ([RN0044]).
   - Ao expirar o tempo, os produtos devem ser retirados do carrinho e o estoque deve ser desbloqueado imediatamente ([RN0044], [RN0045], [RNF0042]).
2. **Políticas de Pagamento Multimodal:**
   - Permitir rateio em múltiplos cartões de crédito desde que cada um processe no mínimo R$ 10,00 ([RN0034]).
   - Permitir cartão com valor inferior a R$ 10,00 única e exclusivamente quando for complemento de saldo após uso máximo de cupons ([RN0035]).
   - Rejeitar a inclusão de mais de um cupom promocional na mesma compra ([RN0033]).
   - Se o valor dos cupons superar o total do pedido, gerar novo cupom de troca com o troco exato ([RN0036]).
3. **Controle Estrito de Estados e Estoque:**
   - A baixa de estoque só pode ocorrer após a aprovação formal do pagamento (status APROVADA) ([RF0053], [RN0028], [RN0038]).
   - Caso o pagamento seja recusado (status REPROVADA), os itens devem ser desbloqueados e restaurados no estoque livre sem qualquer débito ([RN0028]).
   - Apenas o Administrador pode despachar pedidos aprovados (status EM TRANSPORTE) e confirmar entrega (status ENTREGUE) ([RF0039], [RF0040]).
4. **Ciclo Completo de Pós-Venda e Trocas:**
   - O botão de solicitação de troca deve estar estritamente acessível apenas para pedidos com status ENTREGUE ([RN0043]).
   - Ao ser autorizada a troca pelo Administrador (status TROCA AUTORIZADA), uma notificação automática deve ser disparada ao Cliente ([RF0042], [RN0046]).
   - Na confirmação física do recebimento (status TROCADO), a reentrada no estoque deve obedecer à indicação do Administrador ([RF0044], [RF0054]), gerando obrigatoriamente o cupom de troca disponibilizado na conta do usuário ([RF0045]).

## 16. Observações

### 16.1. Prioridade de Desenvolvimento
- **Prioridade:** **Crítica / Alta**
- *Justificativa:* O módulo de Gestão de Vendas compreende o core business da livraria virtual (geração de receita, conversão de carrinho, processamento financeiro, entrega e fidelização de clientes através do fluxo de trocas).

### 16.2. Inconsistências, Lacunas e Ambiguidades Encontradas no DRS
Em estrito cumprimento às instruções da atividade acadêmica, registram-se abaixo as divergências e indefinições identificadas no DRS, com os respectivos identificadores envolvidos:

1. **Divergência de Nomenclatura no Estado de Remessa Logística:**
   - *Identificadores Envolvidos:* `RF0039`, `RN0039` versus `RN0074`.
   - *Descrição:* O requisito `RF0039` e a regra `RN0039` estipulam que o status atribuído após o despacho é **`EM TRANSPORTE`**. Em contrapartida, no grupo de Análise, a regra `RN0074` referencia o status como **`EM TRÂNSITO/TRANSPORTE`**. Para garantir a integridade da especificação e o padrão exigido pelo professor, adotou-se o estado canônico `EM TRANSPORTE`.
2. **Inconsistência de Pré-requisito no Recebimento de Trocas:**
   - *Identificadores Envolvidos:* `RF0044` versus `RF0042` e `RN0046`.
   - *Descrição:* O requisito `RF0044` estabelece que o Administrador confirma o recebimento de compras ou pedidos com status `EM TROCA`. Todavia, o ciclo formal do DRS e o requisito `RF0042` determinam que a solicitação deve ser previamente autorizada, transitando para **`TROCA AUTORIZADA`**. Confirmar o recebimento diretamente de `EM TROCA` criaria uma contradição de processo que suprimiria a fase de autorização e envio da notificação do cliente ([RN0046]). A especificação modelou a transição encadeada: `EM TROCA` -> `TROCA AUTORIZADA` -> `TROCADO`.
3. **Ausência de Definição do Tempo Padrão de Bloqueio do Carrinho:**
   - *Identificadores Envolvidos:* `RN0044` e `RNF0042`.
   - *Descrição:* A regra `RN0044` estabelece que o bloqueio temporário segue um "prazo parametrizado" e que o cliente é notificado 5 minutos antes do término, mas o DRS não define o valor default desse parâmetro sistêmico (por exemplo, 15, 20 ou 30 minutos).
4. **Ausência de Metodologia e Parâmetros para Cálculo de Frete:**
   - *Identificador Envolvido:* `RF0034`.
   - *Descrição:* O DRS estipula que o frete deve ser calculado com base nos itens selecionados e no endereço do cliente, porém omite a fórmula de cálculo, tabelas de faixas de CEP, integração com APIs de transportadoras/Correios e parâmetros de cubagem e peso dos livros.
5. **Indefinição do Ator de Execução da Transição de Pagamento:**
   - *Identificadores Envolvidos:* `RN0037` e `RN0038`.
   - *Descrição:* As regras determinam que a compra transita para `APROVADA` ou `REPROVADA`, mas não especificam explicitamente o ator responsável. A transição foi caracterizada tecnicamente como uma rotina executada pelo ator secundário **Sistema (Gateway / Processador Financeiro)**.
6. **Ambiguidade Conceitual entre Pedido Original e Pedido de Troca:**
   - *Identificadores Envolvidos:* `RF0041`, `RN0041` e `RN0042`.
   - *Descrição:* O DRS estabelece que a troca de um item gera um "pedido de troca", mas também prevê que a "compra passa a ficar com status EM TROCA". Há ambiguidade quanto a manter o status na entidade Pedido de Venda ou na entidade subordinada Pedido de Troca quando ocorre devolução parcial (ex.: 1 livro trocado em um pedido contendo 5 livros).

## 17. Referências

1. **Documento de Requisitos de Software (DRS)** – *E-Commerce de Livros*, Laboratório de Engenharia de Software (LES), 2º Semestre de 2026. Prof. Rodrigo Rocha Silva.
2. **Template de Especificação de Casos de Uso (UC_FATEC)** – Faculdade de Tecnologia de Mogi das Cruzes (FATEC).
3. **Código-Fonte e Protótipos de Interface do Bookstore** – Telas de carrinho (`carrinho.html`), checkout (`pagamento.html`), pedidos (`pedidos.html`), trocas (`troca.html`, `admin/trocas.html`) e despacho (`admin/pedidos.html`).
