---
name: gerar-dvp
description: Cria ou atualiza o Documento de Visão de Projeto (docs/entregas/fontes/dvp/DVP.md) e gera o .docx. Use ao mudar escopo, requisitos, arquitetura, implantação ou cronograma, ou ao registrar uma nova versão do documento.
---

# Gerar o DVP

Fonte: `docs/entregas/fontes/dvp/DVP.md`. Saída: `docs/entregas/out/DVP_Livraria_LES.docx`, por `make docs`. Nunca edite o `.docx`.

## Regras

1. As seções seguem o modelo `docs/MATERIAIS DE REFERÊNCIA/DVP.md`: mesmos títulos, mesma ordem. Não remova nem renomeie seção.
2. Nenhum texto do exemplo do modelo entra no documento. A busca por `biblioteca`, `Struts`, `Hibernate`, `Oracle` e `XXX` no DVP deve voltar vazia.
3. As tabelas de requisitos copiam código, nome e grupo de `docs/REQUISITOS.md`. Mudou o DRS, refaça as três tabelas. O DVP não informa a situação dos requisitos.
4. Toda afirmação sobre o sistema é conferida no código antes de ser escrita. O que depende de decisão do grupo fica como `[PENDENTE: ...]`.
5. As figuras vêm de `docs/entregas/out/diagramas/` (skill `gerar-diagramas`). Figura larga fica entre `<!-- paisagem -->` e `<!-- retrato -->`.
6. Documentos são citados por título, versão, data e autor, nunca por caminho do repositório. Caminho só onde a estrutura do projeto é o assunto (Visão de Implementação, pacotes, `docker-compose.yml`).
7. A seção "Índice" contém só `<!-- sumario -->`: o gerador põe o índice ali e não cria o sumário depois da capa.
8. Versão nova: acrescente uma linha no Histórico de Versões e atualize `versao` e `data` no cabeçalho.

## Conferência

1. `make docs` e `make docs-check` sem erro.
2. Títulos do DVP comparados com os do modelo.
3. Abrir o `.docx` no Word, atualizar o sumário (F9) e conferir as quebras de página.
