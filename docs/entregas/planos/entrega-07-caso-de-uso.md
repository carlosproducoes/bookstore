# Entrega 7 — Especificação de Caso de Uso: Gestão de Vendas (29/09/2026)

- **Tipo:** entrega pelo Teams, individual, em `.docx` com a identificação do aluno
- **Enunciado:** `docs/LISTA DE ENTREGAS.md`, seção 7; template `docs/MATERIAIS DE REFERÊNCIA/UC_FATEC.md`
- **Plano escrito e executado em:** 05/12/2026 (sem parada para aprovação, como combinado)

## Exigências do enunciado

As 17 seções do template UC_FATEC, cobrindo carrinho, compra, validação do pagamento, despacho e entrega, e troca; os oito estados do DRS com passo, evento e ator; regras de negócio citadas no passo em que se aplicam; protótipos de tela com tabela de elementos; inconsistências do DRS em Observações; nada fora do DRS; nenhum texto do exemplo do template.

## a) O que já existe

A especificação completa existia só na branch `feat/tests` (`docs/ESPECIFICACAO_CASO_DE_USO_GESTAO_VENDAS.md`, 647 linhas, autor Carlos Gonçalves, datada de 29/09/2026), com as 17 seções, 11 passos principais, 6 fluxos alternativos, 7 de exceção, 5 telas com tabela de elementos e 6 inconsistências do DRS.

## b) Incompleto — o que foi ajustado

| Item | Ajuste |
|---|---|
| Fora da `main` e fora do padrão "Markdown é fonte" | Trazida para `docs/entregas/fontes/caso-de-uso/UC_GESTAO_DE_VENDAS.md`; o `.docx` sai por `make docs` |
| Protótipos desenhados em texto (caixas de caracteres), que quebram no Word | Trocados pelas capturas do protótipo real (`fontes/slides/img/entrega-02-*.png`); as tabelas de elementos foram mantidas |
| Índice escrito à mão | Trocado pelo índice do Word (`<!-- sumario -->`) |
| Caixas `[X]` / `[ ]` em Tipo de Caso de Uso | Trocadas por texto ("Concreto"), porque o enunciado manda remover as marcações entre colchetes |
| Cabeçalho | Nome completo do autor; o e-mail saiu do documento; a linha "Coordenação LES" saiu das assinaturas (não é parte interessada conhecida) |

O texto dos fluxos, requisitos, critérios de aceite e observações **não foi reescrito**: é o da versão do autor.

## c) Não implementado

Nada.

## Decisões tomadas sem consulta

- Mantida a data 29/09/2026 e a versão 1.0, que já estavam no documento do autor.
- O documento é individual (enunciado): só Carlos aparece como autor. Se o Luiz entregar o dele, é outro arquivo.

## Verificação

- `make docs` gera `docs/entregas/out/UC_Gestao_de_Vendas.docx`; `make docs-check` passa (todos os IDs existem no DRS).
- Os oito estados do DRS aparecem no texto; os títulos das 17 seções batem com o template.
- **Não conferido:** leitura completa do Word paginado. Abra, atualize o índice (F9) e confira as figuras.
