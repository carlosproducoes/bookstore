# LES — Entrega Final do Projeto: orientações para os alunos

## 1. Visão geral

A entrega final comprova, com o sistema funcionando e com o código aberto na tela, que vocês implementaram e entendem o e-commerce do início ao fim. Ela é composta por um vídeo, uma apresentação (PPT) e um pacote de artefatos (documentação, código-fonte, banco de dados e instruções de ambiente e deploy).

O vídeo tem três partes, nesta ordem:

1. Apresentação do projeto, apoiada no PPT: o e-commerce, as tecnologias e o checklist de requisitos.
2. Operação manual do sistema, seguindo exatamente o roteiro deste documento (cadastro, compra, status, troca, gráfico e chat de recomendação), seguida da execução de todos os cenários de testes automatizados.
3. Explicação do código, mostrando como foram construídos o fluxo de venda, o gráfico de análise e o chat de recomendação.

O que será avaliado: se cada passo do roteiro funciona como descrito, se as regras de negócio são respeitadas pelo sistema (e não apenas pela interface), se o checklist de requisitos é honesto e se vocês conseguem explicar, com as próprias palavras, o código que entregaram. Usar IA para desenvolver é permitido; não saber explicar o que foi entregue não é.

## 2. O que deve ser entregue

Todos os itens abaixo são obrigatórios. A falta de qualquer um deles será considerada na avaliação.

| Item | O que deve conter |
|---|---|
| Vídeo | Gravação completa, com a apresentação dos integrantes, o PPT, a operação manual do sistema, a execução dos testes automatizados e a explicação do código (seções 4 a 9). |
| PPT | Descrição do e-commerce, tecnologias planejadas e utilizadas, checklist de requisitos, cenários de testes automatizados e as demais entregas do semestre (seção 3). |
| DVP | Documento de Visão de Projeto atualizado com o que foi de fato construído. |
| Documento de caso de uso | Especificação dos casos de uso no template UC_FATEC. |
| Casos de teste | Casos de teste que cobrem os requisitos, com indicação dos requisitos verificados por cada um. |
| Estimativa | Planilha ou documento de estimativa do projeto. |
| Código-fonte | Código completo da aplicação (frontend e backend), em repositório ou arquivo compactado. |
| Banco de dados | Script de criação das tabelas e script de carga com os dados usados na apresentação (clientes, produtos, cupons e pedidos que geram o gráfico do período pedido). |
| Instruções de ambiente e deploy | Arquivo (por exemplo, README) com o passo a passo para montar o ambiente de desenvolvimento, criar e popular o banco, configurar variáveis e chaves de API e publicar a aplicação. |

Teste de qualidade das instruções: uma pessoa que nunca viu o projeto deve conseguir subir o sistema apenas lendo o arquivo. Informe versões das ferramentas (linguagem, framework, banco), comandos na ordem de execução e onde configurar credenciais. Nunca envie chaves de API reais no código; use um arquivo de exemplo de configuração.

## 3. Conteúdo obrigatório do PPT

O PPT é o fio condutor da primeira parte do vídeo e também um artefato entregue. Ele deve conter, no mínimo, os blocos a seguir.

**Descrição do e-commerce.** O que a loja vende, quem são os usuários (cliente e administrador) e quais são as principais funcionalidades. Uma tela do sistema ajuda a contextualizar.

**Tecnologias planejadas e tecnologias utilizadas.** Monte uma comparação lado a lado. Onde houve mudança, explique o motivo em uma frase.

| Camada | Planejado no início | Utilizado de fato | Motivo da mudança |
|---|---|---|---|
| Frontend | | | |
| Backend | | | |
| Banco de dados | | | |
| Gráfico de análise | | | |
| IA de recomendação | | | |
| Testes | | | |
| Deploy | | | |

**Checklist de requisitos.** Liste todos os requisitos do DRS, separados em requisitos funcionais (RF), requisitos não funcionais (RNF) e regras de negócio (RN). Para cada um, indique se foi implementado, implementado parcialmente ou não implementado. Use o identificador exato do DRS.

| Código | Descrição resumida | Situação | Observação |
|---|---|---|---|
| RF00xx | | Implementado | |
| RN00xx | | Parcial | O que falta |
| RNF00xx | | Não implementado | Motivo |

O checklist deve ser honesto. Um requisito marcado como implementado precisa funcionar se for testado na apresentação. Requisitos parciais ou não implementados devem ter o motivo registrado; isso não zera a nota, mas declarar como pronto algo que não funciona pesa contra.

**Cenários de testes automatizados.** Liste, em bullets, todos os cenários de teste que foram automatizados. Cada bullet informa o cenário (o que é executado) e o objetivo (o que o teste verifica), com o requisito do DRS relacionado. Exemplo de formato:

- Cenário: cadastro de cliente com campo obrigatório em branco. Objetivo: verificar que o sistema impede o cadastro e exibe a mensagem de erro (RN00xx).
- Cenário: pagamento com um cartão abaixo do valor mínimo. Objetivo: verificar que o sistema recusa o pagamento menor que R$ 10,00 (RN00xx).

Todos os cenários listados aqui serão executados no vídeo (seção 8).

**Demais entregas.** Inclua slides com o resumo das entregas do semestre: DVP, casos de uso, casos de teste e estimativa.

## 4. Roteiro do vídeo

Siga a ordem abaixo. Ela facilita a correção e garante que nenhum item obrigatório fique de fora.

1. Apresentação dos integrantes (antes de qualquer conteúdo). Cada integrante aparece, diz o nome e, no caso de dupla, explica qual foi a sua participação e quais partes do sistema implementou (por exemplo: "implementei o fluxo de venda e o cálculo do pagamento com múltiplos cartões").
2. PPT: descrição do e-commerce, tecnologias planejadas e utilizadas, checklist de requisitos, cenários de testes automatizados e demais entregas (seção 3).
3. Operação manual: cliente e compra (seção 5).
4. Operação manual: status do pedido e troca (seção 6).
5. Operação manual: gráfico de análise e chat de recomendação (seção 7).
6. Execução dos testes automatizados: todos os cenários listados no PPT (seção 8).
7. Explicação do código: fluxo de venda, gráfico de análise e chat de recomendação (seção 9).

Recomendações de gravação:

- Grave a tela em resolução que permita ler o código (fonte do editor ampliada).
- Narre o que está fazendo e o que o sistema deveria fazer em cada passo.
- Não corte o vídeo no meio da operação manual: o roteiro deve mostrar a sequência real, do cadastro do cliente até a compra com o cupom de troca.
- Na explicação do código, quem implementou a parte é quem explica.

## 5. Operação manual: cliente e primeira compra

Tudo deve ser feito pela interface do sistema, com o mesmo cliente do início ao fim.

**Cadastro e dados do cliente**

1. Cadastre um novo cliente com todos os dados obrigatórios.
2. Altere o endereço de entrega desse cliente e mostre que a alteração foi gravada.
3. Adicione um cartão de crédito para esse cliente.

**Montagem do carrinho**

4. Adicione ao carrinho 5 produtos diferentes, nas quantidades abaixo (9 itens no total):

| Produto | Quantidade |
|---|---|
| A (ex: livro dom casmurro) | 4 |
| B (ex: livro clean code) | 2 |
| C (ex: o Pequeno principe) | 1 |
| D (ex: aprenda java em 21 dias) | 1 |
| E (ex: a arte da guerra) | 1 |

Escolha produtos com preços que permitam demonstrar o pagamento a seguir. O produto A será usado depois na troca.

**Pagamento**

5. Pague o pedido com 3 cartões de crédito diferentes e 1 cupom de troca. O cupom deve abater parte do valor e os cartões, o restante.
6. Antes de concluir, tente pagar com um dos cartões um valor menor que R$ 10,00. O sistema deve recusar e exibir uma mensagem clara. Em seguida, ajuste os valores e conclua o pagamento.
7. Finalize o pedido e mostre o número do pedido apresentado ao cliente.

Preparação necessária: o cliente é novo, então o cupom de troca usado nesta primeira compra precisa estar disponível para ele antes da gravação (por exemplo, criado pelo script de carga ou pelo administrador). Explique no vídeo como esse cupom foi gerado. Os 3 cartões também precisam estar cadastrados para o cliente; o cartão do passo 3 é um deles.

No vídeo, deixe claro como o valor foi distribuído entre o cupom e os 3 cartões e que a soma confere com o total do pedido (produtos e frete).

## 6. Operação manual: status do pedido e troca

Esta parte continua com o mesmo cliente e o mesmo pedido da seção 5. Alterne entre a visão do administrador e a do cliente, deixando claro na tela quem está operando.

1. Administrador: altere o status do pedido para EM TRANSPORTE.
2. Administrador: altere o status do pedido para ENTREGUE.
3. Cliente: mostre que o pedido aparece como entregue e solicite a troca de um item do produto A (dos 4 comprados, apenas 1).
4. Administrador: localize a solicitação de troca. O sistema deve permitir aprovar ou negar. Aprove a solicitação.
5. Administrador: registre o recebimento do produto devolvido.
6. Sistema: após o recebimento, gera um cupom de troca para o cliente. Mostre o cupom disponível na área do cliente, com o valor correspondente.
7. Cliente: faça uma nova compra usando esse cupom de troca e pague a diferença com um cartão de crédito.

Ao longo do fluxo, mostre os status do pedido e da troca exatamente como definidos no DRS. Se a troca negada também estiver implementada, vale demonstrá-la com outra solicitação, mas o caminho obrigatório é o da troca aprovada.

Para a nova compra, escolha produtos cujo valor total seja maior que o do cupom, de modo que a diferença precise ser paga com o cartão.

## 7. Operação manual: gráfico de análise e chat de recomendação

**Gráfico de análise**

1. Acesse o gráfico de análise como administrador.
2. Faça a consulta para o período de 10/11/2025 a 15/03/2026.
3. Mostre o gráfico gerado e explique o que ele representa (eixos, séries e unidades).

O banco precisa ter vendas distribuídas ao longo desse período para que o gráfico tenha conteúdo. Esses dados devem estar no script de carga entregue.

**Chat de recomendação**

Mostre primeiro uma recomendação válida: um pedido coerente com a loja, respondido com produtos que existem no catálogo do e-commerce.

Em seguida, demonstre que o chat recusa pedidos fora do contexto da loja. Ele não pode recomendar produtos que a loja não vende nem responder a pedidos absurdos. Use pedidos como estes (adaptados ao tipo de produto da sua loja):

- Um livro para ler no fundo do mar ou no chuveiro.
- Um disco de freio, quando a loja vende discos de vinil.
- Um disco de freio para disco voador.
- Um creme facial para amigos extraterrestres.
- Um produto real que existe no mercado, mas não está no catálogo da loja.

Para cada pedido, o chat deve responder de forma educada que não pode atender e, se fizer sentido, redirecionar para o que a loja oferece. Ele não pode inventar produtos, preços ou disponibilidade. Prepare também pelo menos um pedido "criativo" de sua autoria para mostrar que a proteção não depende de frases decoradas.

## 8. Execução dos testes automatizados

No vídeo, todos os cenários de testes automatizados listados no PPT devem ser executados, sem exceção.

1. Mostre a ferramenta de automação utilizada (por exemplo, Selenium ou Cypress) e onde ficam os scripts de teste no projeto.
2. Execute os cenários com o navegador visível, para que se veja o sistema sendo operado pelo teste.
3. Para cada cenário, diga qual é e qual o objetivo, na mesma ordem do PPT.
4. Ao final, mostre o relatório ou a saída da execução com o resultado de cada cenário (aprovado ou reprovado).

Se algum cenário falhar, não corte do vídeo: explique o motivo da falha e o que seria necessário para corrigir. O conjunto executado deve ser o mesmo listado no PPT.

## 9. Explicação do código

Nesta parte, o código fica aberto na tela e vocês percorrem o caminho real que os dados fazem. Não basta mostrar arquivos: é preciso dizer qual classe é instanciada, qual método é chamado, com quais parâmetros e por quê. Usar o depurador (breakpoints) para acompanhar uma requisição real é uma ótima forma de fazer isso.

### 9.1 Fluxo de venda (do frontend ao banco)

Escolha a finalização de um pedido e mostre o caminho completo, na ordem:

1. Frontend: qual tela envia a requisição, para qual endpoint, com qual método HTTP e qual o formato dos dados enviados (itens, quantidades, endereço, cartões, cupom).
2. Controller: qual classe recebe a requisição, qual método é acionado e como os dados recebidos são convertidos em objetos do sistema.
3. Regras de negócio: em que classes e métodos as regras são verificadas. Mostre no mínimo: valor mínimo de R$ 10,00 por cartão, uso do cupom de troca, verificação de estoque e cálculo do total. Explique o que acontece quando uma regra é violada (como o erro volta para a tela).
4. Persistência: quais classes gravam o pedido, os itens, os pagamentos e a baixa do estoque, e qual o SQL ou o mapeamento utilizado. Mostre as tabelas afetadas no banco.
5. Retorno: como o número do pedido volta até a tela do cliente.

Para cada etapa, responda em voz alta: por que essa classe existe, por que esse método recebe esses parâmetros e o que aconteceria se essa etapa fosse removida. Se o projeto usa padrões de projeto (por exemplo, Facade, Strategy, DAO), mostre onde e por que foram aplicados.

### 9.2 Gráfico de análise

1. Qual biblioteca ou framework foi usado para desenhar o gráfico e por que foi escolhido.
2. Como o período (data inicial e final) sai da tela e chega ao backend.
3. A consulta executada no banco: mostre o SQL (ou a consulta do framework de persistência), explique os filtros, agrupamentos e somatórios.
4. Como o resultado da consulta é transformado no formato que a biblioteca de gráfico espera e como chega à tela.

### 9.3 Chat de recomendação

1. Qual serviço ou modelo de IA foi utilizado.
2. Em que ponto do código a integração acontece: a classe e o método que montam a requisição para a IA e tratam a resposta.
3. Estratégia de treinamento do modelo: como o modelo foi preparado para recomendar somente produtos da loja. Explique a técnica usada (por exemplo, instruções de sistema no prompt, envio do catálogo como contexto, busca no banco antes da chamada, ajuste fino) e mostre no código onde ela está.
4. Como o sistema garante que pedidos fora de contexto sejam recusados e que nenhum produto inexistente seja recomendado. Se houver validação da resposta da IA contra o catálogo, mostre onde ela é feita.

## 10. Checklist de conferência antes de entregar

Marque cada item antes de enviar.

**Vídeo**

- [ ] Integrantes se apresentam no início; em dupla, cada um diz o que implementou
- [ ] PPT apresentado: e-commerce, tecnologias planejadas e utilizadas, checklist de requisitos
- [ ] PPT lista em bullets cada cenário de teste automatizado com seu objetivo
- [ ] Cadastro do cliente, alteração do endereço de entrega e inclusão de cartão
- [ ] Compra com A (4), B (2), C (1), D (1) e E (1)
- [ ] Pagamento com 3 cartões e 1 cupom de troca
- [ ] Recusa de pagamento menor que R$ 10,00 em um cartão
- [ ] Número do pedido exibido ao cliente
- [ ] Status alterado para EM TRANSPORTE e depois para ENTREGUE
- [ ] Troca de 1 item do produto A solicitada, aprovada e recebida
- [ ] Cupom de troca gerado e usado em nova compra, com diferença paga no cartão
- [ ] Gráfico consultado de 10/11/2025 a 15/03/2026
- [ ] Chat recomenda produtos do catálogo e recusa pedidos fora de contexto
- [ ] Todos os cenários de testes automatizados executados, com o resultado de cada um exibido
- [ ] Código do fluxo de venda explicado do frontend ao banco
- [ ] Construção do gráfico explicada (framework, consulta, exibição)
- [ ] Integração do chat e estratégia de treinamento explicadas no código

**Artefatos**

- [ ] PPT
- [ ] DVP
- [ ] Documento de caso de uso
- [ ] Casos de teste
- [ ] Estimativa
- [ ] Código-fonte completo
- [ ] Scripts do banco (criação e carga)
- [ ] Instruções de ambiente de desenvolvimento e deploy, testadas por alguém de fora do grupo
