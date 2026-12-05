# Entrega 2 — Apresentação do Protótipo Funcional (25/08/2026)

- **Tipo:** apresentação online · **Situação no Teams:** Em atraso (sem arquivo de entrega)
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, linhas 26 a 59
- **Plano escrito em:** 04/12/2026 · **Executado em:** 05/12/2026

## Exigências do enunciado

Apresentar o protótipo das funcionalidades abaixo.

**Cliente**

1. Cadastrar, alterar, consultar e inativar cliente.
2. Realizar pedido: adicionar e alterar itens do carrinho, selecionar cupom de troca ou promocional, selecionar um ou mais cartões, adicionar novo cartão, combinar vários cartões e cupons.
3. Selecionar um endereço de entrega já cadastrado ou inserir novo endereço.
4. Consultar pedido.
5. Confirmar recebimento do pedido.
6. Cancelar pedido.
7. Solicitar troca de um item.
8. Informar o despacho do item.
9. Consultar cupons.
10. Interagir com o chatbot de recomendação de produtos.

**Administrador**

11. Consultar cliente e pedidos.
12. Alterar status: EM ABERTO → EM PROCESSAMENTO → PAGAMENTO REALIZADO → EM TRÂNSITO → ENTREGUE; TROCA SOLICITADA → TROCA ACEITA/NEGADA; ITEM ENVIADO → ITEM RECEBIDO → TROCA PROCESSADA.
13. Gráfico de análise.

Dependência: a Entrega 3 (PPT atualizado, mesma data) mostra as telas deste protótipo.

## a) O que já existe

O protótipo existe **só na máquina local**: `index.html`, `admin/` (7 telas), `cliente/` (11 telas), `css/app.css` e `js/app.js`. As cinco entradas estão no `.gitignore` e nunca foram commitadas. É HTML5 + Tailwind CSS + jQuery, sem back-end; os dados são simulados em `js/app.js` e guardados no `localStorage`. O `README.md` da raiz ainda descreve este protótipo.

| # | Exigência | Evidência | Situação |
|---|---|---|---|
| 1 | Cadastrar cliente | `admin/cadastrar-cliente.html` (dados, senha forte, endereço de entrega/cobrança) | Existe |
| 1 | Alterar cliente | `cliente/meus-dados.html` (dados e senha) | Existe |
| 1 | Consultar cliente | `admin/clientes.html` (filtros por código, nome, CPF, e-mail e status) e `admin/cliente-detalhes.html` | Existe |
| 1 | Inativar cliente | Só há o filtro "INATIVO" na listagem; nenhuma tela tem a ação de inativar | **Não existe** |
| 2 | Carrinho | `cliente/carrinho.html` (alterar quantidade, remover, reserva temporária com item expirado) | Existe |
| 2 | Cupons, vários cartões, novo cartão | `cliente/pagamento.html` (cupons, um promocional por compra, vários cartões com mínimo de R$ 10,00, formulário de novo cartão) | Existe |
| 3 | Endereço cadastrado ou novo | `cliente/pagamento.html` (lista de endereços e "Cadastrar novo endereço") | Existe |
| 4 | Consultar pedido | `cliente/pedidos.html` (filtro por status) e `cliente/pedido-detalhes.html` (linha do tempo) | Existe |
| 5 | Confirmar recebimento | Botão "Confirmar recebimento" em `cliente/pedido-detalhes.html`, visível em EM TRANSPORTE | Existe |
| 6 | Cancelar pedido | Botão "Cancelar pedido" em `cliente/pedido-detalhes.html` | Existe |
| 7 | Solicitar troca | `cliente/troca.html` (motivo e observações; bloqueia pedido que não está ENTREGUE) | Existe |
| 8 | Informar despacho | `cliente/troca.html`, após TROCA AUTORIZADA (transportadora, rastreio, data) | Existe |
| 9 | Consultar cupons | `cliente/cupons.html` | Existe |
| 10 | Chatbot | Janela flutuante em `cliente/home.html` e `cliente/detalhes-livro.html`, com resposta simulada | Existe |
| 11 | ADM consulta cliente e pedidos | `admin/clientes.html`, `admin/cliente-detalhes.html`, `admin/pedidos.html`, `admin/pedido-detalhes.html` | Existe |
| 12 | Alterar status | `admin/pedido-detalhes.html` e `admin/trocas.html` | Existe, com outros nomes (ver b) |
| 13 | Gráfico de análise | `admin/dashboard.html` (Chart.js, categorias, período, exportar dados) | Existe |

Kanban (`docs/kanban.md`, seção "Entrega 2"): os 27 cards `[PROTÓTIPO]` estão em Done; "Criar slides da apresentação do protótipo navegável" está em In progress.

Cenários automatizados: não há `tests/entrega-2-prototipo-funcional/`.

## b) Incompleto — plano para finalizar

| Item | O que falta | Como finalizar |
|---|---|---|
| Protótipo fora do repositório | Quem clonar o projeto não recebe o protótipo, e o `README.md` manda abrir um `index.html` que não vem no clone. | Mover `index.html`, `admin/`, `cliente/`, `css/` e `js/` para `prototipo/`, tirar as cinco linhas do `.gitignore` e versionar. Os caminhos entre as telas são relativos, então nada quebra. A raiz fica livre para o `README.md` da entrega final. |
| Nomes de status | O protótipo usa os nomes do DRS, não os do enunciado. | Não alterar o protótipo (o DRS é a referência do sistema). Registrar a correspondência em um slide da Entrega 3: |

Correspondência de status:

| Enunciado da Entrega 2 | Protótipo (nomes do DRS) |
|---|---|
| EM ABERTO → EM PROCESSAMENTO | Pedido criado já em EM PROCESSAMENTO |
| EM PROCESSAMENTO → PAGAMENTO REALIZADO | EM PROCESSAMENTO → APROVADA (ou REPROVADA) |
| PAGAMENTO REALIZADO → EM TRÂNSITO | APROVADA → EM TRANSPORTE |
| EM TRÂNSITO → ENTREGUE | EM TRANSPORTE → ENTREGUE |
| TROCA SOLICITADA → TROCA ACEITA/NEGADA | EM TROCA → TROCA AUTORIZADA / NEGADA |
| ITEM ENVIADO → ITEM RECEBIDO → TROCA PROCESSADA | Despacho informado pelo cliente → "Confirmar recebimento" → TROCADO (com pergunta de retorno ao estoque e cupom gerado) |

Outras limitações, que ficam só registradas:

- O protótipo depende de internet: Tailwind, jQuery, Chart.js e as capas vêm de CDN.
- O chatbot devolve sempre a mesma recomendação (Duna), sem IA.

## c) Não implementado — plano para criar

1. **Ação de inativar cliente no protótipo** — em `admin/cliente-detalhes.html`, botão "Inativar cliente" (e "Reativar" quando INATIVO) que altera o status no `localStorage` e atualiza o badge. É a única funcionalidade do enunciado sem tela.
2. **Capturas das telas** — `scripts/docs/capturar_telas.py` (Selenium, Chrome headless) abre cada tela do protótipo e salva em `docs/entregas/fontes/slides/img/entrega-02-*.png`. Lista prevista: seleção de perfil, catálogo com chatbot, carrinho, checkout, detalhes do pedido, troca, cupons, cadastro de cliente, listagem de clientes, pedido (ADM), trocas (ADM) e dashboard.
3. **Slides** — pertencem à Entrega 3; as capturas e a tabela de status acima são o insumo.

## Pendências que dependem de você

Respondidas em 05/12/2026:

| Pendência | Resposta |
|---|---|
| Versionar o protótipo em `prototipo/` | Sim |
| Adicionar o botão de inativar cliente | Sim |
| Cenários Selenium para o protótipo | Não criar |
| O protótipo foi apresentado? | Sim, foi apresentado ao professor |

## Execução (05/12/2026)

- `index.html`, `admin/`, `cliente/`, `css/` e `js/` movidos para `prototipo/`; as cinco linhas saíram do `.gitignore`.
- `prototipo/admin/cliente-detalhes.html`: botão "Inativar cliente" / "Reativar cliente" (`id="toggle-status"`), que grava o status no `localStorage` e atualiza o badge. Testado em Chrome headless: inativar, conferir "INATIVO" na listagem e reativar, sem erro no console.
- `scripts/docs/capturar_telas.py` criado; `python scripts/docs/capturar_telas.py prototipo` gera as 14 capturas `docs/entregas/fontes/slides/img/entrega-02-*.png` (2880×1620), todas conferidas por imagem.
- `README.md`: a instrução aponta para `prototipo/index.html`. `AGENTS.md`: a pasta `tests/entrega-2-prototipo-funcional/` saiu da lista, com a nota de que a Entrega 2 não tem cenários automatizados.
- Os slides com as telas e a tabela de correspondência de status entram na Entrega 3.

## Verificação

- Abrir `prototipo/index.html` e percorrer as 13 exigências, incluindo inativar e reativar um cliente.
- `git status` mostra o protótipo versionado e a raiz sem `index.html`, `admin/`, `cliente/`, `css/` e `js/`.
- As capturas existem em `docs/entregas/fontes/slides/img/` e estão nítidas.
- `make docs-check` passa.
