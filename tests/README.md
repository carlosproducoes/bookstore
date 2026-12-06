# Guia Rápido — Testes Automatizados de Apresentação (`tests/`)

## 1. Como Rodar na Apresentação

No terminal, na raiz do projeto, execute:

```bash
make test
```

Isso abrirá o **Menu Interativo** (`tests/menu.py`) e uma única janela do Google Chrome que **permanece aberta** durante toda a apresentação:
- Digite **`1` a `8`**: Executa o cenário escolhido e mantém a tela final aberta no navegador para o professor visualizar.
- Digite **`T`**: Executa todos os cenários do 1 ao 8 em sequência, **pausando na tela final de cada um** até você pressionar `[ENTER]`.
- Digite **`V`**: Alterna a velocidade dos cliques (`Normal 1.0x` -> `Rápido 0.5x` -> `Lento 1.5x`).
- Digite **`R`**: Reseta o banco de dados (`make db:reset`).
- Digite **`0`**: Fecha o navegador e encerra o menu.

A tecla **`E`** troca a entrega ativa do menu, nesta ordem:

| Entrega | Pasta | Cenários |
|---|---|---|
| 12 — Chatbot de recomendação | `tests/entrega-12-chatbot-recomendacao/` | 8 |
| 11 — Análise de vendas | `tests/entrega-11-analise-vendas/` | 8 |
| 6 — CRUD de clientes | `tests/entrega-6-crud-clientes/` | 13 |
| 8 — Criação de pedido | `tests/entrega-8-criacao-pedido/` | 8 |
| 10 — Vendas e trocas | `tests/entrega-10-vendas-e-trocas/` | 11 |

- Os cenários da Entrega 6 criam os próprios clientes, com CPF e e-mail gerados, e podem ser repetidos sem resetar o banco.
- Os cenários das Entregas 8 e 10 usam o cliente CLI001 (dois cartões e o endereço "Trabalho" em SP) e os cupons BEMVINDO10 e PROMO25 da carga. Podem ser repetidos, mas cada execução consome de 1 a 4 unidades do estoque dos livros 1 a 12 e deixa pedidos, cupons e trocas no cliente CLI001. Depois de muitas execuções, rode `make db:reset`.
- O cenário 07 da Entrega 8 passa com um aviso: o sistema não mostra EM PROCESSAMENTO na tela, porque o pedido já sai da finalização como APROVADA ou REPROVADA.

### Atalhos Diretos (Opcional)
Caso queira rodar um cenário direto pelo terminal sem abrir o menu:
```bash
make analise-1   # até make analise-8
make analise-all # roda todos do 1 ao 8 e fecha no final
make clientes-all # roda os 13 cenários do CRUD de clientes
make pedido-all   # roda os 8 cenários da criação de pedido
make vendas-all   # roda os 11 cenários de vendas e trocas
make chat-all     # roda os 8 cenários do chatbot
```

---

## 2. Como Alterar Dados na Hora da Apresentação (Hot-Reload)

Se o professor pedir para testar outra data, outra categoria ou outro valor:
1. Abra o arquivo correspondente em `tests/entrega-11-analise-vendas/cenario-0X-...py`.
2. Altere apenas as variáveis no bloco **`⚙️ CONFIGURAÇÕES DO CENÁRIO`** no topo do arquivo e salve (`Cmd + S`).
3. Volte ao terminal onde o `make test` já está aberto e digite o número do cenário novamente — o menu recarrega o código atualizado na hora, sem precisar reiniciar o navegador!

---

## 3. Padrão de Cores da Borda do Robô na Tela

Durante a execução, apenas **um elemento por vez** recebe a borda de foco:
- 🔵 **Borda Azul (`.robo-foco-acao`)**: Indica onde o robô está clicando ou preenchendo dados.
- 🟢 **Borda Verde (`.robo-foco-validacao`)**: Indica o gráfico, tabela ou indicador que está sendo validado pelo teste.
