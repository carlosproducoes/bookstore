---
name: gerar-caso-de-uso
description: Cria ou atualiza a especificação de caso de uso no template UC_FATEC (docs/entregas/fontes/caso-de-uso/UC_GESTAO_DE_VENDAS.md) e gera o .docx. Use ao corrigir fluxos, requisitos, estados, protótipos de tela ou observações da especificação.
---

# Gerar a especificação de caso de uso

Fonte: `docs/entregas/fontes/caso-de-uso/UC_GESTAO_DE_VENDAS.md`. Saída: `docs/entregas/out/UC_Gestao_de_Vendas.docx`, por `make docs`.

## Regras

1. As 17 seções do template `docs/MATERIAIS DE REFERÊNCIA/UC_FATEC.md`, com os mesmos títulos e na mesma ordem.
2. O DRS (`docs/REQUISITOS.md`) é a única fonte: nenhum requisito, estado ou regra fora dele. Lacuna ou contradição do DRS vai para a seção 16 (Observações), com os identificadores, e não é resolvida por suposição.
3. Passos numerados P1, P1.1...; fluxos alternativos A1...; exceções E1.... Todo fluxo alternativo ou de exceção diz de qual passo sai e para onde volta. A regra de negócio é citada, pelo código, no passo em que se aplica.
4. Os oito estados do pedido (EM PROCESSAMENTO, APROVADA, REPROVADA, EM TRANSPORTE, ENTREGUE, EM TROCA, TROCA AUTORIZADA, TROCADO) aparecem com o passo, o evento e o ator.
5. Protótipos de tela: imagem do protótipo (`fontes/slides/img/entrega-02-*.png`) e tabela de elementos (Elemento, Tipo, Status, Tamanho, Comportamento, Passo).
6. Nada entre colchetes do template pode sobrar no documento, nem texto do exemplo (cadastro de escolas).
7. O documento é individual: um autor por arquivo.

## Conferência

`make docs` e `make docs-check` sem erro; títulos comparados com os do template; os oito estados presentes.
