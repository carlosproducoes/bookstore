# Lista de Entregas de LES

---

## 1. [ENTREGA_TEAMS] Entrega de APRESENTAÇÃO DE PROJETO

- **Data de conclusão:** 18 de agosto de 2026 às 23:59
- **Arquivos anexados:** Nenhum
- **Entrega:** `PRIMEIRA ENTREGA.pptx`
- **Status:** Concluída

### Descrição

Deverá ser entregue através desta atividade um PPT com a estrutura abaixo:

- **SLIDE 1:**
  - TÍTULO DO PROJETO
  - NOME DO(S) ALUNO(S)
- **SLIDE 2:**
  - TEMA E UMA EXPLICAÇÃO (ESCOPO DO E-COMMERCE, VENDER QUAIS TIPOS DE PRODUTOS?)
- **SLIDE 3:**
  - TECNOLOGIAS A SEREM UTILIZADAS (FRONT-END, BACK-END, IA A SER UTILIZADA PARA IMPLEMENTAÇÃO DE RECOMENDAÇÃO DE PRODUTOS, FERRAMENTA DE IA PARA DESENVOLVIMENTO, FERRAMENTA PARA AUTOMAÇÃO DE TESTES FUNCIONAIS E SGBD)

---

## 2. [ONLINE] Apresentação Protótipo Funcional

- **Data de conclusão:** 25 de agosto de 2026 às 20:40
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Deverá ser apresentado o protótipo das funcionalidades abaixo:

**[CLIENTE]**
- Cadastrar, alterar, consultar e inativar cliente;
- Realizar pedido, adicionar e alterar itens do carrinho, selecionar cupom de troca/promocional, selecionar um ou mais cartões para pagamento, adicionar novo cartão. Combinar pagamentos com vários cartões e cupons.
- Selecionar um endereço de entrega já cadastrado ou inserir novo endereço;
- Consultar pedido;
- Confirmar recebimento do pedido;
- Cancelar pedido;
- Solicitar troca de um item;
- Informar o despacho do item.
- Consultar cupons;
- Interagir com chatbot de recomendação de produtos

**[ADM]**
- Consultar cliente e pedidos
- Alterar status de:
  - EM ABERTO para EM PROCESSAMENTO
  - EM PROCESSAMENTO para PAGAMENTO REALIZADO
  - PAGAMENTO REALIZADO para EM TRÂNSITO
  - EM TRÂNSITO para ENTREGUE
  - TROCA SOLICITADA para TROCA ACEITA/NEGADA
  - ITEM ENVIADO para ITEM RECEBIDO
  - ITEM RECEBIDO para TROCA PROCESSADA
- Gráfico de análise

---

## 3. [ENTREGA_TEAMS] PPT ATUALIZADO ENTREGA 25/08/2026

- **Data de conclusão:** 25 de agosto de 2026 às 23:59
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Deverá ser entregue nesta atividade o ppt atualizado, constando o slide com data de entrega, objetivo da entrega, slide com Kanban atualizado, e slides com os protótipos de tela apresentados.

---

## 4. [ENTREGA_TEAMS] Entrega estimativa

- **Data de conclusão:** 5 de setembro de 2026 às 23:59
- **Arquivos anexados:** [`ESTIMATIVA.csv`](MATERIAIS%20DE%20REFERÊNCIA/ESTIMATIVA.csv)
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Deverá ser entregue nesta atividade a estimativa de TODAS as atividades previstas para a conclusão do projeto, seguindo o template em anexo com um pequeno EXEMPLO de preenchimento. Abaixo instruções para preenchimento:

#### Guia de Preenchimento da Planilha de Estimativas

##### 1. Para que serve esta planilha?

Antes de começar a desenvolver, todo projeto de software precisa responder a uma pergunta difícil: "Quanto tempo isso vai levar?"

Essa planilha existe para ajudar vocês a responder essa pergunta de forma estruturada, usando uma técnica chamada estimativa de três pontos (Otimista / Realista / Pessimista), também conhecida como PERT (Program Evaluation and Review Technique). Em vez de "chutar" um único número (que quase sempre está errado), vocês vão estimar um intervalo de possibilidades para cada atividade e depois registrar o quão confiantes estão nesse intervalo.

##### 2. Como preencher cada coluna

Para cada atividade da planilha, vocês devem preencher três valores, sempre em horas:

| Coluna | O que significa | Pergunta que vocês devem se fazer |
|---|---|---|
| **Otimista** | O tempo mínimo, se tudo correr perfeitamente bem | "Se nada der errado e eu já souber exatamente o que fazer, quanto tempo levo?" |
| **Realista** | O tempo mais provável, considerando pequenos imprevistos normais | "Considerando um dia de trabalho normal, com pequenas interrupções e dúvidas, quanto tempo levo?" |
| **Pessimista** | O tempo se as coisas derem errado (bugs difíceis, dependências, retrabalho) | "Se eu tiver problemas sérios, dependências travadas ou precisar refazer parte do trabalho, quanto tempo levo?" |

**Dica prática:** uma regra comum é que o valor Pessimista costuma ficar entre 1,5x e 2x o Realista, e o Otimista, entre 0,5x e 1x o Realista. Vocês vão perceber que isso já está refletido nos exemplos da planilha — usem isso como referência, mas ajustem conforme a realidade de cada atividade.

##### 3. A coluna "Certeza" (`:(` / `:|` / `:)`)

Depois de estimar os três valores, marquem com um **X** uma das três colunas de certeza:

- **`:(` (baixa certeza)** — vocês nunca fizeram algo parecido, não sabem bem por onde começar, ou a atividade depende de algo externo e incerto (ex.: uma API de terceiros, uma decisão que ainda não foi tomada).
- **`: |` (certeza média)** — vocês já têm uma ideia razoável de como fazer, mas há detalhes ou riscos que podem alterar o tempo necessário.
- **`:)` (alta certeza)** — vocês já fizeram algo muito parecido primeiro, o escopo está bem claro e não há dependências externas relevantes.

Essa coluna é tão importante quanto os números. Ela sinaliza **onde estão os riscos do cronograma**. Uma atividade marcada com `:(` merece atenção redobrada da equipe — talvez seja o momento de fazer um pequeno protótipo antes, pesquisar mais, ou conversar com o professor.

##### 4. Por que granularidade importa (e muito!)

Olhem a diferença entre estas duas formas de estimar a mesma coisa:

**Baixa granularidade (ruim):**

| Atividade | Otimista | Realista | Pessimista |
|---|---|---|---|
| Desenvolver módulo de Clientes | 10h | 20h | 40h |

**Alta granularidade (boa):**

| Atividade | Otimista | Realista | Pessimista |
|---|---|---|---|
| API CRUD Cliente: Análise e modelagem | 0,5h | 1h | 1,5h |
| API CRUD Cliente: Implementação CRUD | 3h | 6h | 9h |
| API CRUD Cliente: Validações e regras | 0,5h | 1h | 1,5h |

Repare que a soma dos três itens granulares resulta em um total aproximadamente igual ao do item genérico. Então por que dá tanto trabalho quebrar em pedaços menores? Por alguns motivos muito concretos:

1. **O intervalo entre Otimista e Pessimista torna-se proporcionalmente menor.** No exemplo genérico, a diferença entre otimista e pessimista é de 30 horas — uma incerteza enorme. Quando quebramos em partes menores, cada incerteza individual é pequena e o erro de uma parte tende a compensar o de outra. O resultado final é uma estimativa **muito mais confiável**.
2. **É mais fácil identificar onde está o risco real.** "Desenvolver módulo de Clientes" pode esconder uma parte fácil (o CRUD básico) e outra genuinamente difícil (as validações de negócio). Se tudo estiver junto, vocês não conseguem enxergar isso — e provavelmente vão marcar a certeza como média para o pacote inteiro, quando na verdade só uma parte pequena é incerta.
3. **Facilita o acompanhamento do progresso.** Uma atividade de 40 horas pode ficar "80% pronta" por semanas, sem que ninguém saiba exatamente o que falta. Uma atividade de 1,5 horas está pronta ou não está — não tem meio-termo. Isso torna o Kanban muito mais honesto quanto ao andamento real do projeto.
4. **Erros de estimativa em atividades grandes se multiplicam.** Se vocês erram a estimativa de uma tarefa de 40 horas em 50%, o impacto no cronograma é de 20 horas perdidas ou ganhas de uma só vez. Se essa mesma tarefa estivesse dividida em 8 atividades de 5 horas, um erro de 50% em uma delas custaria só 2,5 horas — e é mais provável que os erros para mais e para menos se cancelem entre si ao longo do projeto.
5. **Ajuda a planejar quem faz o quê.** Tarefas pequenas e bem definidas são mais fáceis de distribuir entre os membros da equipe e de paralelizar, em vez de uma pessoa ficar "dona" de um bloco enorme e pouco claro por semanas.

**Regra prática de bolso**

Se, ao estimar o tempo de uma atividade, vocês não conseguem estimar o tempo **pessimista** com razoável confiança, ou se a diferença entre otimista e pessimista é muito grande (por exemplo, mais de 3x), isso é um sinal de que a atividade ainda está grande demais e precisa ser dividida em partes menores.

Uma boa referência (não uma regra rígida) é que a maioria das atividades no nível "Realista" deveria durar entre 1 e 8 horas. Atividades muito maiores do que isso quase sempre podem e devem ser decompostas.

##### 5. Resumo do processo

1. Listem as atividades do projeto, dividindo tarefas grandes em subtarefas específicas e concretas (o mais próximo possível de "uma coisa que dá para terminar em um dia ou menos").
2. Para cada atividade, preencham Otimista, Realista e Pessimista, em horas.
3. Marquem a certeza (`:(` , `:|` ou `:)`) de acordo com o quanto o time já domina aquele tipo de tarefa.
4. Revisem: atividades com o pessimista muito distante do realista, ou marcadas como de baixa certeza, são candidatas a serem quebradas em pedaços menores ou investigadas com mais cuidado antes do início do desenvolvimento.

Uma boa estimativa não é aquela que acerta o número exato — é aquela que dá à equipe uma visão honesta e confiável de onde estão as certezas e os riscos do projeto.

---

## 5. [ENTREGA_TEAMS] Entrega do Documento de Visão de Projeto - DVP

- **Data de conclusão:** 12 de setembro de 2026 às 23:59
- **Arquivos anexados:**
  - [`Guia_Elaboracao_DVP.md`](MATERIAIS%20DE%20REFERÊNCIA/Guia_Elaboracao_DVP.md)
  - [`DVP.md`](MATERIAIS%20DE%20REFERÊNCIA/DVP.md)
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

#### Objetivo

Elaborar o Documento de Visão de Projeto (DVP) do sistema a ser desenvolvido ao longo da disciplina, formalizando o entendimento inicial do problema, do escopo e da arquitetura da solução.

#### Material de apoio

Vocês receberão dois arquivos:
- `DVP.docx` — template oficial a ser preenchido, com a estrutura padrão de seções e exemplos ilustrativos (baseados em um sistema fictício).
- `Guia_Elaboracao_DVP.docx` — guia que explica o objetivo de cada seção do template e o que deve ser escrito nela, com base no projeto real da equipe.

Leiam o guia antes de preencherem o template.

#### O que deve ser entregue

O template preenchido (`DVP.docx`), com todas as seções elaboradas com base no projeto real da equipe, incluindo:
- Necessidades de negócio, objetivo do projeto e escopo preliminar próprios do sistema desenvolvido;
- Requisitos funcionais e não funcionais de alto nível;
- Premissas e stakeholders reais (ou simulados no contexto da disciplina);
- Diagrama de representação arquitetural elaborado pela equipe;
- Diagrama de caso de uso geral do sistema e descrição dos casos de uso arquiteturalmente significativos;
- Diagramas de camadas/pacotes (visão lógica) referentes à estrutura real do projeto;
- Visão de implantação, visão de dados (DER e/ou modelo físico) e demais visões aplicáveis;
- Cronograma macro com os marcos reais da disciplina.

#### Regra fundamental: não copiar o conteúdo de exemplo

O template contém exemplos de texto e diagramas apenas para ilustrar o nível de detalhe esperado (ex.: sistema de biblioteca, tecnologias como Struts/Hibernate/Oracle, stakeholders fictícios). Esse conteúdo não deve constar no documento entregue. Todo texto, diagrama e decisão arquitetural registrados devem refletir o projeto real de vocês, inclusive quando a tecnologia, os stakeholders ou as regras de negócio forem diferentes dos exemplos do template. Substituir apenas os nomes, mantendo a mesma estrutura de frases e as mesmas decisões técnicas do exemplo, será considerado cópia, não elaboração própria, e será penalizado na avaliação.

#### Critérios de avaliação

- **Originalidade:** O conteúdo reflete o projeto real da equipe (nenhum trecho ou diagrama copiado do template de exemplo)
- **Completude:** Todas as seções do template foram preenchidas de forma coerente
- **Consistência:** Necessidades de negócio, objetivo, requisitos e arquitetura descritos são coerentes entre si
- **Qualidade dos diagramas:** Diagramas (caso de uso, camadas, implantação, dados) elaborados pela equipe, corretos do ponto de vista de notação e representativos do sistema real
- **Clareza de escrita:** Texto objetivo, sem erros graves de português, seguindo o padrão normativo do template

---

## 6. [PRESENCIAL] Apresentação CRUD completo

- **Data de conclusão:** 22 de setembro de 2026 às 19:00
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Cada aluno/dupla deve apresentar, em sala de aula, o CRUD completo de Cliente (cadastrar, consultar, alterar e inativar/excluir), implementado conforme os requisitos funcionais e as regras de negócio do módulo de gestão de clientes especificados no Documento de Requisitos (DRS_LES_1_2026).

A apresentação deve demonstrar, para cada operação do CRUD:
- Requisitos funcionais atendidos — cobertura de todos os RFs relacionados à manutenção de dados do cliente definidos no DRS;
- Regras de negócio aplicadas — validações, restrições e regras associadas (RNs correspondentes), incluindo tratamento correto da distinção entre inativação e exclusão;
- Requisitos não funcionais relevantes — quando aplicável (ex.: validação de formato de dados, mensagens de erro adequadas).

Todas as funcionalidades apresentadas devem ser demonstradas por meio de testes automatizados de interface, utilizando uma ferramenta apropriada (ex.: Selenium ou Cypress). Não serão aceitas demonstrações manuais como forma de comprovação; os testes automatizados devem cobrir os fluxos principais e as principais validações das regras de negócio de cada operação.

#### Critérios de avaliação

- Aderência do CRUD implementado aos RFs e RNs do DRS (sem divergências de nomenclatura ou comportamento);
- Cobertura das regras de negócio pelos testes automatizados;
- Qualidade e organização da suíte de testes apresentada;
- Clareza da apresentação (a equipe deve indicar explicitamente qual RF/RN cada teste valida).

**Obs.:** Nesta atividade deverá ser entregue o PPT atualizado.

---

## 7. [ENTREGA_TEAMS] Especificação de Caso de Uso: Gestão de Vendas

- **Data de conclusão:** 29 de setembro de 2026 às 23:59
- **Arquivos anexados:** [`UC_FATEC.md`](MATERIAIS%20DE%20REFERÊNCIA/UC_FATEC.md)
- **Entrega:** `CARLOS_GONÇALVES_E_LUIZ_FELIPE.docx`
- **Status:** Concluída

### Descrição

Nesta atividade, cada aluno deverá elaborar a Especificação do Caso de Uso de Gestão de Vendas do sistema de e-commerce da livraria, utilizando obrigatoriamente o template `UC_FATEC` disponibilizado junto a esta atividade.

- O gerenciamento do carrinho de compra, incluindo a definição de quantidades, a validação de estoque, o bloqueio temporário de itens e a remoção de itens por expiração do prazo.
- A realização e a finalização da compra, incluindo a seleção do endereço de entrega, o cálculo do frete e a escolha da forma de pagamento (cartões de crédito, cupons de troca e cupom promocional).
- A validação da forma de pagamento e a consequente aprovação ou reprovação da compra, com seus efeitos sobre o estoque.
- O despacho dos produtos para entrega e a confirmação da entrega.
- O processo de troca, desde a solicitação pelo cliente até a autorização, o recebimento dos itens, a reentrada em estoque e a emissão do cupom de troca.

O controle de estados deverá contemplar todos os estados definidos no DRS: `EM PROCESSAMENTO`, `APROVADA`, `REPROVADA`, `EM TRANSPORTE`, `ENTREGUE`, `EM TROCA`, `TROCA AUTORIZADA` e `TROCADO`. Para cada estado, a especificação deve indicar em qual passo do fluxo ele é atribuído, qual evento provoca a transição e qual ator a executa.

Os requisitos do grupo Gerenciar Vendas Eletrônicas formam a base do caso de uso, mas não são os únicos. Há requisitos e regras de outros grupos do DRS que participam diretamente desse processo, e cabe ao grupo identificá-los e incluí-los na seção de requisitos, garantindo a rastreabilidade completa.

O DRS é a única fonte válida para esta especificação. Não devem ser incluídos requisitos, estados, regras ou comportamentos que não estejam previstos nele. Caso o grupo identifique lacunas, ambiguidades ou contradições no DRS, estas devem ser registradas na seção Observações, indicando os identificadores envolvidos, e não resolvidas por suposição.

#### Uso do template: formato e metodologia

O template deve ser seguido na estrutura e também na forma de escrever e analisar cada seção:

1. **Nome do Caso de Uso:** identificador no padrão CDU seguido do nome, conforme o exemplo do template.
2. **Objetivo:** a finalidade do caso de uso em um único parágrafo.
3. **Descrição:** visão geral da funcionalidade, contextualizando o leitor, com no máximo 3 parágrafos.
4. **Requisitos Funcionais:** lista de identificadores e nomes dos requisitos do DRS realizados neste caso de uso.
5. **Tipo de Caso de Uso:** indicar se é concreto ou abstrato.
6. **Atores:** listar os atores que interagem com o caso de uso (no DRS, cliente e administrador), classificando cada um como primário ou secundário.
7. **Pré-condições:** estado do sistema que deve estar presente antes da execução, incluindo as permissões de usuário.
8. **Fluxo Principal:** passos numerados de forma hierárquica (P1, P1.1, P1.2, P2...), descrevendo a interação entre ator e sistema, com as decisões que desviam para fluxos alternativos (A) e de exceção (E) referenciadas explicitamente por seu código.
9. **Fluxos Alternativos:** cada fluxo deve iniciar com uma linha indicando a partir de qual passo ocorre e em que condição é executado, e encerrar com uma linha indicando para onde o fluxo segue.
10. **Fluxos de Exceção:** cada fluxo deve descrever o tratamento de um problema ocorrido no fluxo principal ou alternativo, indicando o retorno. Situações como estoque insuficiente, expiração do bloqueio do carrinho e pagamento reprovado devem ser tratadas aqui ou nos fluxos alternativos, conforme a análise do grupo.
11. **Protótipos de Tela:** apresentar os protótipos das telas envolvidas nos fluxos, acompanhados da tabela de elementos (Elemento, Tipo, Status, Tamanho e Comportamento), vinculando cada elemento ao passo do fluxo correspondente.
12. **Pós-condições:** estados possíveis do sistema imediatamente após a conclusão do caso de uso.
13. **Requisitos Não Funcionais:** RNFs do DRS aplicáveis a este caso de uso.
14. **Ponto de Extensão:** casos de uso com relacionamento de include ou extend, indicando em que ponto dos fluxos são invocados.
15. **Critérios de Aceite.**
16. **Observações:** incluindo, obrigatoriamente, a prioridade de desenvolvimento e as inconsistências encontradas no DRS.
17. **Referências.**

As regras de negócio devem aparecer nos passos do fluxo em que são aplicadas, citadas pelo seu identificador, da mesma forma que o exemplo do template indica o caso de uso PE3 no passo P7 e a atribuição do status ATIVA no passo P8.2.

#### Atenção

O exemplo contido no template (Manter Cadastro de Escolas) serve apenas como referência de estrutura e metodologia. Não copie o texto do exemplo e remova todas as instruções entre colchetes do documento final. Especificações que reproduzam o conteúdo do exemplo ou que contenham elementos não previstos no DRS serão consideradas inadequadas.

#### Entrega

Arquivo no formato `.docx`, com a identificação do aluno.

---

## 8. [ONLINE] Apresentação da Implementação: Criação de Pedido

- **Data de conclusão:** 6 de outubro de 2026 às 19:00
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Deverá ser apresentada online, via chamada do teams aberta em horário de aula pelo professor, a implementação da funcionalidade de criação de pedido do sistema de e-commerce, demonstrando o caminho feliz completo, desde a inclusão de itens no carrinho até a finalização da compra.

#### Escopo

A implementação deverá atender integralmente aos seguintes requisitos e regras do Documento de Requisitos (DRS):

1. **Carrinho de compra (RF0031, RF0032 e RN0031):** adicionar, alterar, excluir e visualizar itens no carrinho, com mais de um item, permitindo editar a quantidade de cada item tanto no momento da adição quanto na visualização do carrinho, sem permitir adicionar itens indisponíveis ou em quantidade superior à disponível em estoque.
2. **Realização da compra (RF0033):** iniciar a compra a partir do carrinho.
3. **Endereço de entrega (RF0035, RN0023):** selecionar um endereço de entrega previamente cadastrado no perfil do cliente ou cadastrar um novo durante a compra, com a possibilidade de incorporá-lo ao perfil. O novo endereço deve respeitar a composição obrigatória definida na RN0023.
4. **Cálculo do frete (RF0034):** calcular o frete com base nos itens selecionados e no endereço informado. Como o DRS não define a fórmula de cálculo, o aluno deverá explicar, na apresentação, o critério adotado.
5. **Forma de pagamento (RF0036, RF0037, RN0024 e RN0025):** selecionar um cartão de crédito previamente cadastrado ou cadastrar um novo durante a compra, com a possibilidade de incorporá-lo ao perfil. O novo cartão deve respeitar a composição e as bandeiras definidas nas RN0024 e RN0025. O pagamento pode incluir cartões de crédito, cupons de troca e cupons promocionais.
6. **Regras de pagamento:**
   - a. **RN0033:** apenas um cupom promocional por compra.
   - b. **RN0034:** pagamento com mais de um cartão de crédito, com valor mínimo de R$ 10,00 por cartão.
   - c. **RN0035:** ao combinar cupons e cartões, considerar sempre o valor máximo dos cupons; apenas nesse caso, é permitido um valor inferior a R$ 10,00 no cartão.
   - d. **RN0036:** geração de cupom de troca quando o valor dos cupons utilizados superar o valor da compra, sem permitir o uso de cupons desnecessários.
7. **Finalização da compra (RF0038):** finalizar a compra após a seleção da forma de pagamento e do endereço de entrega, registrando o pedido com status `EM PROCESSAMENTO`.
8. **Requisitos não funcionais gerais (RNF0011 e RNF0012):** tempo de resposta das consultas e registro de log das operações de escrita.

Os cadastros de livros, clientes, endereços, cartões e a entrada em estoque necessários para a demonstração devem existir previamente na base, por meio das funcionalidades já implementadas. Como o processo de geração de cupons de troca está fora do escopo desta fase, os cupons utilizados na demonstração podem ser carregados previamente na base.

#### Fora do escopo desta fase

Não devem ser apresentados nesta atividade: a validação da forma de pagamento e as mudanças de estado posteriores à finalização (RN0037, RN0038, RF0039, RF0040, RN0039 e RN0040), a baixa em estoque (RF0053 e RN0028), o bloqueio e a expiração de itens no carrinho (RN0032, RN0044, RN0045 e RNF0042), e todo o processo de troca (RF0041 a RF0045, RF0054 e RN0041 a RN0046).

#### Roteiro mínimo da apresentação

A demonstração deverá evidenciar, através da execução de testes funcionais automatizados, no mínimo:

1. Inclusão de mais de um livro no carrinho e alteração da quantidade de itens.
2. Uma compra com endereço e cartão previamente cadastrados.
3. Uma compra com novo endereço e novo cartão cadastrados durante o processo, incorporados ao perfil do cliente.
4. Pagamento com mais de um cartão de crédito, respeitando o valor mínimo de cada cartão.
5. Pagamento com cartão de crédito e cupons, incluindo o caso de valor inferior a R$ 10,00 no cartão previsto na RN0035.
6. Uso de cupons cujo valor supere o da compra, com a emissão de cupom de troca para a diferença.
7. O pedido finalizado foi registrado com status `EM PROCESSAMENTO`.

O DRS é a única referência para esta implementação. Comportamentos, campos ou regras que não estejam previstos nele não serão considerados.

---

## 9. [ENTREGA_TEAMS] Entregar Plano de Testes

- **Data de conclusão:** 17 de outubro de 2026 às 23:59
- **Arquivos anexados:**
  - [`Exemplo_Plano_de_Testes_SGA.md`](MATERIAIS%20DE%20REFERÊNCIA/Exemplo_Plano_de_Testes_SGA.md)
  - [`Template_Plano_de_Testes.md`](MATERIAIS%20DE%20REFERÊNCIA/Template_Plano_de_Testes.md)
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

Elaborar o Plano de Testes do sistema de e‑commerce em desenvolvimento, garantindo que as funcionalidades implementadas sejam verificadas de forma sistemática, rastreável e reproduzível. Nas equipes reais, o plano de testes é o documento que define o que será testado, como, por quem e quando. Ele também serve de base para decidir se uma entrega está pronta.

#### O que deve ser feito

Cada grupo deverá preencher o template `Template_Plano_de_Testes.docx` disponibilizado nesta atividade, contemplando as seguintes funcionalidades: [listar as funcionalidades ou grupos de requisitos do DRS que farão parte do escopo].

O plano deverá conter, no mínimo:

1. Os itens a serem testados, identificados pelos RF, RN e RNF correspondentes do DRS_LES_2_2026, e os itens explicitamente fora do escopo.
2. A estratégia de testes, indicando os níveis aplicados (unitário, integração, sistema e aceitação), as ferramentas e as técnicas utilizadas para derivar os casos (partição de equivalência, valor limite, tabela de decisão).
3. Pelo menos [N] casos de teste por funcionalidade, cobrindo o fluxo principal e cenários de erro, como dados inválidos, campos obrigatórios vazios e violações de regras de negócio.
4. A matriz de rastreabilidade, na qual todo requisito listado no escopo esteja associado a pelo menos um caso de teste.
5. O cronograma das atividades de teste, com estimativas PERT e responsáveis.
6. A identificação de ao menos [N] casos de teste a serem automatizados com Selenium ou Cypress.

#### Regras importantes

Todos os requisitos citados devem constar no DRS. Não é permitido criar ou inferir requisitos. Caso o grupo identifique uma ambiguidade ou inconsistência no DRS, ela deve ser registrada na seção de riscos e comunicada ao professor.

A ficha marcada como EXEMPLO e as caixas de orientação devem ser removidas da versão final.

#### Fora do escopo desta atividade

[Ex.: fluxos de troca, devolução e transições de status do pedido.]

A execução completa dos testes e a implementação dos scripts automatizados não fazem parte desta entrega. O plano deve apenas indicar quais casos serão automatizados.

#### Entrega

Arquivo `.docx` nomeado como `PlanoTestes_Grupo[X].docx`.

Em anexo um exemplo de plano de testes preenchido de um sistema acadêmico.

---

## 10. [PRESENCIAL] Implementação do UC Gerenciar Vendas Eletrônicas

- **Data de conclusão:** 20 de outubro de 2026 às 19:00
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Em atraso

### Descrição

#### Instruções

##### 1. Objetivo

Implementar, de ponta a ponta, o caso de uso de venda no e-commerce de livros, do carrinho ao fechamento do ciclo de troca, incluindo as mudanças de status realizadas pelo administrador e pelo sistema, a emissão de cupons e a movimentação de estoque correspondente. A implementação deve atender aos requisitos do DRS e ser rastreável a eles.

##### 2. Requisitos contemplados

- **Carrinho:** RF0031, RF0032, RN0031, RN0044, RNF0042, RNF0045
- **Compra e pagamento:** RF0033, RF0034, RF0035, RF0036, RF0037, RN0032, RN0033, RN0034, RN0035, RN0036, RN0037
- **Status do pedido:** RN0038, RF0038, RN0039, RF0039, RN0040, RN0028
- **Troca e devolução:** RF0040, RF0041, RF0042, RF0043, RF0044, RN0041, RN0042, RN0043, RNF0046
- **Estoque ligado à venda:** RF0053, RF0054, RN0028
- **Transversais:** RNF0011, RNF0012

##### 3. O que deve ser implementado

###### 3.1 Perfil Cliente

- Adicionar e alterar itens do carrinho, validando o estoque (RF0031, RF0032, RN0031).
- Ver o carrinho com os itens removidos por expiração do bloqueio: a opção de comprar fica desabilitada e os itens voltam ao carrinho (RNF0042).
- Realizar a compra: frete calculado pelos itens e pelo endereço, com regra definida pelo grupo (RF0034); seleção do endereço de entrega, já cadastrado ou novo, com opção de incorporá-lo ao perfil (RF0035); forma de pagamento com um ou mais cartões, cupom de troca, cupom promocional ou combinação, podendo cadastrar um novo cartão e incorporá-lo ao perfil (RF0036); finalização (RF0037).
- Consultar os pedidos e seus respectivos status.
- Solicitar troca de um item ou de toda a compra em pedidos `ENTREGUE` (RF0040, RN0041, RN0043).
- Receber a notificação de autorização para a troca (RNF0046).
- Consultar os cupons de troca e usá-los em novas compras (RF0044).

###### 3.2 Perfil Administrador

- Consultar os pedidos.
- Selecionar vendas `APROVADAS` para despacho, alterando para `EM TRANSPORTE` (RF0038, RN0039).
- Confirmar a entrega, alterando para `ENTREGUE` (RF0039, RN0040).
- Visualizar os pedidos de troca com status `EM TROCA` (RF0042).
- Autorizar a troca, alterando para `TROCA AUTORIZADA` (RF0041).
- Confirmar o recebimento dos itens da troca, alterando-os para `TROCADO` (RF0043, RN0042).

###### 3.3 Comportamentos do Sistema

- Ao finalizar a compra, definir o status `EM PROCESSAMENTO` (RF0037).
- Validar o pagamento (RN0037): validade e veracidade dos cupons de troca e promocionais, e o aceite da operadora de cartão, simulado pelo grupo.
- Definir `APROVADA` ou `REPROVADA` conforme a validação (RN0038).
- Dar baixa no estoque somente nas compras aprovadas, com status diferente de `EM PROCESSAMENTO`. Itens de compras não aprovados são desbloqueados e mantidos em estoque (RF0053, RN0028).
- Bloquear temporariamente o item ao adicioná-lo ao carrinho, com prazo parametrizado contado a partir do último item incluído. Ao desbloquear, retirar do carrinho todos os itens do mesmo produto (RN0044, RNF0045).
- Gerar cupom de troca quando a compra for paga com cupons cujo valor total supere o da compra (RN0036).
- Gerar cupom de troca ao confirmar o recebimento dos itens e disponibilizá-lo ao cliente (RF0044).
- Realizar a reentrada dos itens trocados no estoque (RF0054).
- Gerar notificação ao cliente quando a troca for autorizada (RNF0046).

##### 4. Ciclo de vida dos status (de → para: quem executa, requisito)

- Compra finalizada → `EM PROCESSAMENTO`: Sistema (RF0037)
- `EM PROCESSAMENTO` → `APROVADA`: Sistema, após validar o pagamento (RN0037, RN0038)
- `EM PROCESSAMENTO` → `REPROVADA`: Sistema, após validar o pagamento (RN0038)
- `APROVADA` → `EM TRANSPORTE`: Administrador (RF0038, RN0039)
- `EM TRANSPORTE` → `ENTREGUE`: Administrador (RF0039, RN0040)
- `ENTREGUE` → `EM TROCA`: Cliente solicita, sistema registra (RF0040, RN0041, RN0043)
- `EM TROCA` → `TROCA AUTORIZADA`: Administrador (RF0041)
- `TROCA AUTORIZADA` → `TROCADO`: Administrador confirma o recebimento (RF0043, RN0042)

##### 5. Regras de pagamento e cupons a validar

1. Apenas um cupom promocional por compra (RN0033).
2. Com mais de um cartão, o valor mínimo é de R$ 10,00 por cartão (RN0034).
3. Ao combinar cupons e cartões, considere sempre o valor máximo dos cupons. Somente nesse caso é permitido pagar menos de R$ 10,00 no cartão. Exemplo do DRS: compra de R$ 35,00, cupons de R$ 30,00 e R$ 5,00 no cartão (RN0035).
4. Não é permitido o uso desnecessário de cupons além do valor da compra. Se o valor dos cupons usados superar o da compra, a diferença gera um novo cupom de troca (RN0036).
5. Revalidar o estoque entre a adição ao carrinho e a finalização da compra. Havendo mudança, notificar o usuário, atualizar as quantidades e remover os itens indisponíveis, exibindo mensagem de alerta (RN0032).

##### 6. Escopo da troca e da devolução

O DRS especifica que o item devolvido pelo cliente gera um cupom de troca, válido para compras futuras, e retorna ao estoque. Esse é o escopo desta atividade. Estorno financeiro no cartão e recusa de troca pelo administrador não fazem parte dos requisitos e não devem ser implementados.

##### 7. Roteiro mínimo de demonstração

Os cenários abaixo devem ser apresentados por meio de testes funcionais automatizados:

1. Compra aprovada com um cartão.
2. Compra com dois ou mais cartões, incluindo a tentativa de pagar menos de R$ 10,00 em um deles (deve ser bloqueada).
3. Compra com cupom promocional e cartão, com menos de R$ 10,00 no cartão (permitido).
4. Compra paga com cupons de troca de valor superior ao da compra, com emissão do cupom de diferença.
5. Compra `REPROVADA`, com itens desbloqueados e sem baixa de estoque.
6. Expiração do bloqueio no carrinho, com remoção dos itens e desativação do botão de compra.
7. Fluxo do administrador: `APROVADA`, `EM TRANSPORTE`, `ENTREGUE`.
8. Tentativa de solicitar a troca de um pedido que não está `ENTREGUE` (deve ser bloqueada).
9. Troca de um item de um pedido e troca de uma compra inteira.
10. Fluxo da troca: solicitação, visualização pelo administrador, autorização com notificação ao cliente, confirmação do recebimento, emissão do cupom e reentrada no estoque.
11. Uso do cupom de troca gerado em uma nova compra.

---

## 11. [ONLINE] Análise de Vendas: Gráfico de Linhas por Categoria

- **Data de conclusão:** 10 de novembro de 2026 às 19:00
- **Arquivos anexados:** Nenhum
- **Entrega:** Nenhum
- **Status:** Concluída

### Descrição

#### Instruções

##### 1. Objetivo

Implementar a análise gráfica do histórico de vendas por categoria de produtos do e-commerce de livros, a partir das vendas registradas no caso de uso de venda. A implementação deve atender aos requisitos do DRS e ser rastreável a eles.

##### 2. Requisitos contemplados

- **RF0055 Analisar histórico de vendas:** o sistema deve possibilitar que o usuário consulte o histórico de vendas comparando produtos ou categorias de produtos a partir de uma busca por período, considerando uma data de início e uma de fim.
- **RNF0043 Gráfico de linhas:** o sistema deve apresentar o histórico de vendas em um gráfico de linhas.
- **RNF0011 Tempo de resposta para consultas:** toda consulta de usuário deve ter resposta em no máximo 1 segundo.

##### 3. Critérios definidos para esta atividade

Para que todos os grupos implementem a mesma análise, valem os critérios abaixo:
- a) A comparação deve ser feita entre categorias de produtos.
- b) O gráfico é acessado somente pelo perfil administrador.
- c) O eixo horizontal agrupa as vendas por mês (mês/ano).
- d) Somente compras com status `ENTREGUE` entram no cálculo.
- e) A medida do histórico é o valor total das vendas, em reais.

##### 4. O que deve ser implementado

- a) Informar uma data de início e uma data de fim para a busca por período (RF0055).
- b) Selecionar as categorias de produtos a serem comparadas (RF0055).
- c) Consultar o histórico de vendas do período para as categorias selecionadas, possibilitando a comparação entre elas (RF0055).
- d) Apresentar o resultado em um gráfico de linhas, com os valores totais de vendas em reais agrupados por mês (RNF0043).
- e) Restringir o acesso ao gráfico ao perfil administrador.
- f) Responder a cada consulta em no máximo 1 segundo (RNF0011).

##### 5. Massa de dados para teste

O sistema deve conter vendas de várias categorias, distribuídas em diferentes meses e com compras em status distintos, incluindo compras `ENTREGUE` e compras em outros status.

##### 6. Fora do escopo

Comparação por produto individual, funcionalidades não previstas no DRS, como exportação de dados, projeções de vendas e outros indicadores, além da recomendação com IA.

##### 7. Roteiro mínimo de demonstração

Os cenários abaixo devem ser apresentados EM CHAMADA ONLINE COM O PROFESSOR por meio de testes funcionais automatizados:

1. Consulta de uma categoria em um período válido, com valores mensais iguais à soma das vendas `ENTREGUE` registradas na base.
2. Comparação entre duas ou mais categorias no período.
3. Apresentação do resultado em gráfico de linhas, com valores em reais agrupados por mês.
4. Alteração da data de início ou de fim resultando em um novo resultado no gráfico.
5. Compra com status diferente de `ENTREGUE` não contabilizada no gráfico.
6. Compra que passa a `ENTREGUE` dentro do período refletida na consulta seguinte.
7. Acesso ao gráfico permitido ao administrador e negado a outros perfis.
8. Tempo de resposta da consulta de até 1 segundo.

---

## 12. [PRESENCIAL] Chatbot de Recomendação com IA Generativa

- **Data de conclusão:** 23 de novembro de 2026 às 23:59
- **Arquivos anexados:** Nenhum
- **Entrega:** Vários envios permitidos
- **Status:** Em andamento

### Descrição

#### Instruções

##### 1. Objetivo

Implementar o chatbot de recomendação personalizada de livros do e-commerce, com integração a uma IA generativa. A implementação deve atender ao requisito do DRS e ser rastreável a ele. A funcionalidade será testada presencialmente pelo professor durante a apresentação.

##### 2. Requisito contemplado

- **RNF0044 Recomendação com IA Generativa:**
  1. O sistema deve integrar uma IA generativa para oferecer recomendações personalizadas de livros aos clientes com base no histórico de compras e preferências.
  2. A IA deve permitir a interação via chatbot para auxiliar na busca por livros, responder dúvidas e sugerir conteúdos relevantes.
  3. O modelo de IA deve ser treinado com base em dados de vendas e feedback dos usuários, garantindo personalização contínua.

##### 3. Critérios definidos para esta atividade

Para que todos os grupos implementem a mesma funcionalidade, valem os critérios abaixo:
- a) O chatbot é utilizado pelo perfil cliente.
- b) A IA generativa utilizada é de livre escolha do grupo, que deve justificar a escolha.
- c) O modelo deve passar por treinamento ou ajuste fino com dados de vendas e feedback dos usuários. Não basta enviar esses dados como contexto das perguntas.
- d) O feedback dos usuários é obtido por meio da avaliação das respostas no próprio chat (ex.: útil ou não útil).
- e) O DRS não define como as preferências do cliente são obtidas. O grupo deve decidir, documentar e justificar essa escolha.

##### 4. O que deve ser implementado

- a) Integração do sistema com a IA generativa escolhida (RNF0044, item 1).
- b) Recomendações personalizadas de livros para o cliente, com base no histórico de compras e nas preferências (RNF0044, item 1).
- c) Interação via chatbot para auxiliar na busca por livros, responder dúvidas e sugerir conteúdos relevantes (RNF0044, item 2).
- d) Avaliação de cada resposta do chatbot pelo cliente, com registro do feedback (RNF0044, item 3).
- e) Treinamento ou ajuste fino do modelo com os dados de vendas e o feedback registrado, de forma que novos dados continuem sendo incorporados para garantir personalização contínua (RNF0044, item 3).

##### 5. Massa de dados para teste

O sistema deve conter pelo menos dois clientes com históricos de compras distintos, além de vendas e feedback registrados em quantidade suficiente para o treinamento ou ajuste fino realizado.

##### 6. Fora do escopo

Funcionalidades não previstas no DRS, como recomendação fora do chat e integração com outros canais de atendimento.

##### 7. Roteiro de demonstração (Apresentação presencial)

O professor testará a funcionalidade ao vivo. O grupo deve apresentar o sistema em execução e preparado para uso, sem depender de ajustes durante a apresentação. O professor poderá fazer perguntas livres ao chatbot, além dos cenários abaixo:

1. Demonstração da integração com a IA generativa escolhida e justificativa da escolha.
2. Recomendação personalizada para um cliente, coerente com seu histórico de compras e preferências.
3. Recomendações diferentes para dois clientes com históricos distintos.
4. Ajuda na busca por livros pelo chat.
5. Resposta a dúvidas sobre livros feitas pelo professor.
6. Sugestão de conteúdos relevantes pelo chatbot.
7. Avaliação de uma resposta como útil ou não útil, com demonstração do feedback registrado.
8. Apresentação do treinamento ou ajuste fino: dados utilizados, procedimento realizado e como novos dados de vendas e feedback passam a ser incorporados ao modelo.

---

## 13. [ENTREGA_TEAMS] Entrega Final do Projeto

- **Data de conclusão:** 5 de dezembro de 2026 às 23:59
- **Arquivos anexados:** [`ENTREGA_FINAL.md`](MATERIAIS%20DE%20REFERÊNCIA/ENTREGA_FINAL.md)
- **Entrega:** Nenhum
- **Status:** Em andamento

### Descrição

#### Instruções

##### 1. Visão geral

A entrega final comprova, com o sistema funcionando e com o código aberto na tela, que vocês implementaram e entendem o e-commerce do início ao fim. Ela é composta por um vídeo, uma apresentação (PPT) e um pacote de artefatos (documentação, código-fonte, banco de dados e instruções de ambiente e deploy).

O vídeo tem três partes, nesta ordem:

1. Apresentação do projeto, apoiada no PPT: o e-commerce, as tecnologias e o checklist de requisitos.
2. Operação manual do sistema, seguindo exatamente o roteiro deste documento (cadastro, compra, status, troca, gráfico e chat de recomendação), seguida da execução de todos os cenários de testes automatizados.
3. Explicação do código, mostrando como foram construídos o fluxo de venda, o gráfico de análise e o chat de recomendação.

O que será avaliado: se cada passo do roteiro funciona como descrito, se as regras de negócio são respeitadas pelo sistema (e não apenas pela interface), se o checklist de requisitos é honesto e se vocês conseguem explicar, com as próprias palavras, o código que entregaram. Usar IA para desenvolver é permitido; não saber explicar o que foi entregue não é.

##### 2. O que deve ser entregue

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

##### 3. Conteúdo obrigatório do PPT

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

##### 4. Roteiro do vídeo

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

##### 5. Operação manual: cliente e primeira compra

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

##### 6. Operação manual: status do pedido e troca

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

##### 7. Operação manual: gráfico de análise e chat de recomendação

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

##### 8. Execução dos testes automatizados

No vídeo, todos os cenários de testes automatizados listados no PPT devem ser executados, sem exceção.

1. Mostre a ferramenta de automação utilizada (por exemplo, Selenium ou Cypress) e onde ficam os scripts de teste no projeto.
2. Execute os cenários com o navegador visível, para que se veja o sistema sendo operado pelo teste.
3. Para cada cenário, diga qual é e qual o objetivo, na mesma ordem do PPT.
4. Ao final, mostre o relatório ou a saída da execução com o resultado de cada cenário (aprovado ou reprovado).

Se algum cenário falhar, não corte do vídeo: explique o motivo da falha e o que seria necessário para corrigir. O conjunto executado deve ser o mesmo listado no PPT.

##### 9. Explicação do código

Nesta parte, o código fica aberto na tela e vocês percorrem o caminho real que os dados fazem. Não basta mostrar arquivos: é preciso dizer qual classe é instanciada, qual método é chamado, com quais parâmetros e por quê. Usar o depurador (breakpoints) para acompanhar uma requisição real é uma ótima forma de fazer isso.

###### 9.1 Fluxo de venda (do frontend ao banco)

Escolha a finalização de um pedido e mostre o caminho completo, na ordem:

1. Frontend: qual tela envia a requisição, para qual endpoint, com qual método HTTP e qual o formato dos dados enviados (itens, quantidades, endereço, cartões, cupom).
2. Controller: qual classe recebe a requisição, qual método é acionado e como os dados recebidos são convertidos em objetos do sistema.
3. Regras de negócio: em que classes e métodos as regras são verificadas. Mostre no mínimo: valor mínimo de R$ 10,00 por cartão, uso do cupom de troca, verificação de estoque e cálculo do total. Explique o que acontece quando uma regra é violada (como o erro volta para a tela).
4. Persistência: quais classes gravam o pedido, os itens, os pagamentos e a baixa do estoque, e qual o SQL ou o mapeamento utilizado. Mostre as tabelas afetadas no banco.
5. Retorno: como o número do pedido volta até a tela do cliente.

Para cada etapa, responda em voz alta: por que essa classe existe, por que esse método recebe esses parâmetros e o que aconteceria se essa etapa fosse removida. Se o projeto usa padrões de projeto (por exemplo, Facade, Strategy, DAO), mostre onde e por que foram aplicados.

###### 9.2 Gráfico de análise

1. Qual biblioteca ou framework foi usado para desenhar o gráfico e por que foi escolhido.
2. Como o período (data inicial e final) sai da tela e chega ao backend.
3. A consulta executada no banco: mostre o SQL (ou a consulta do framework de persistência), explique os filtros, agrupamentos e somatórios.
4. Como o resultado da consulta é transformado no formato que a biblioteca de gráfico espera e como chega à tela.

###### 9.3 Chat de recomendação

1. Qual serviço ou modelo de IA foi utilizado.
2. Em que ponto do código a integração acontece: a classe e o método que montam a requisição para a IA e tratam a resposta.
3. Estratégia de treinamento do modelo: como o modelo foi preparado para recomendar somente produtos da loja. Explique a técnica usada (por exemplo, instruções de sistema no prompt, envio do catálogo como contexto, busca no banco antes da chamada, ajuste fino) e mostre no código onde ela está.
4. Como o sistema garante que pedidos fora de contexto sejam recusados e que nenhum produto inexistente seja recomendado. Se houver validação da resposta da IA contra o catálogo, mostre onde ela é feita.

##### 10. Checklist de conferência antes de entregar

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
