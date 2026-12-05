---
name: gerar-diagramas
description: Cria ou atualiza os diagramas PlantUML das entregas (docs/entregas/fontes/diagramas/*.puml) e gera os PNGs. Use ao mudar pacotes, classes, implantação ou o modelo de dados, ou ao precisar de um diagrama novo para o DVP, o caso de uso ou os slides.
---

# Gerar diagramas

Fonte: `docs/entregas/fontes/diagramas/*.puml`. Saída: `docs/entregas/out/diagramas/*.png`, por `make docs`. Nunca edite um PNG.

## Regras

1. Todo arquivo começa com `@startuml nome` e `!include _tema.puml`. Cores, fonte e resolução ficam só em `_tema.puml`.
2. Arquivos com nome iniciado por `_` são de apoio e não viram imagem.
3. `der.puml` é gerado por `scripts/docs/gerar_der.py` a partir de `docs/DATABASE.dbml`. Não edite à mão: mude o DBML.
4. Só entra no diagrama o que existe no repositório. Antes de desenhar, confira:
   - pacotes e dependências: os `import` entre os pacotes de `src/main/java/br/com/fatecmogidascruzes/bookstore/`;
   - classes e rotas: os controladores, casos de uso e repositórios reais;
   - implantação: `docker-compose.yml`.
5. Diagrama com mais de 4000 px de largura é cortado pelo PlantUML. Use `left to right direction` ou divida o diagrama.

## Como gerar

`make docs` usa o `plantuml` instalado ou, se não houver, o Docker (`plantuml/plantuml`). O Docker precisa estar rodando.

## Conferência

Abra cada PNG alterado e confira: texto legível, nenhuma seta sobre texto, nada cortado na borda.
