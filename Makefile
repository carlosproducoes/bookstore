include .env
export $(shell sed 's/=.*//' .env)

MYSQL_CMD = docker exec -i bookstore-mysql mysql --default-character-set=utf8mb4 -u $(DB_USER) -p$(DB_PASS)

.PHONY: up setup db\:create db\:clear db\:reset db\:populate

up:
	@echo "Subindo containers..."
	@docker compose up -d

setup: up
	@echo "Aguardando o MySQL ficar pronto para conexões..."
	@while ! docker exec bookstore-mysql mysqladmin ping -u $(DB_USER) -p$(DB_PASS) --silent; do \
		sleep 2; \
	done
	@echo "MySQL está pronto!"
	@$(MAKE) db:reset

db\:create:
	@echo "======================================"
	@echo "Criando as tabelas no MySQL ($(DB_NAME))"
	@echo "======================================"
	@for script in database/create/*_create_*_table.sql; do \
		echo "-> Executando $$(basename $$script)..."; \
		$(MYSQL_CMD) $(DB_NAME) < "$$script"; \
	done
	@echo "✅ Sucesso! Todas as tabelas foram criadas."

db\:populate:
	@echo "======================================"
	@echo "Populando as tabelas no MySQL ($(DB_NAME))"
	@echo "======================================"
	@if ls database/populate/*_populate_*_table.sql 1> /dev/null 2>&1; then \
		for script in database/populate/*_populate_*_table.sql; do \
			echo "-> Executando $$(basename $$script)..."; \
			$(MYSQL_CMD) $(DB_NAME) < "$$script"; \
		done; \
		echo "✅ Sucesso! Tabelas populadas."; \
	else \
		echo "Nenhum script de população encontrado ainda."; \
	fi

db\:clear:
	@echo "Limpando o banco de dados $(DB_NAME)..."
	@$(MYSQL_CMD) -e "DROP DATABASE IF EXISTS $(DB_NAME); CREATE DATABASE $(DB_NAME);"
	@echo "✅ Banco de dados zerado com sucesso!"

db\:reset:
	@$(MAKE) db:clear
	@$(MAKE) db:create
	@$(MAKE) db:populate
	@echo "Reiniciando o app (ddl-auto=validate confere as entidades com o banco recriado)..."
	@docker compose restart app

.PHONY: test apresentar \
        chat-1 chat-2 chat-3 chat-4 chat-5 chat-6 chat-7 chat-8 chat-all \
        analise-1 analise-2 analise-3 analise-4 analise-5 analise-6 analise-7 analise-8 analise-all \
        cenario-1 cenario-2 cenario-3 cenario-4 cenario-5 cenario-6 cenario-7 cenario-8 cenario-9 cenario-10 cenario-11 cenario-all \
        test-1 test-2 test-3 test-4 test-5 test-6 test-7 test-8 test-9 test-10 test-11 test-all \
        kanban

kanban:
	@echo "=================================================================="
	@echo "📋 Visualizador Kanban (Auto-Sync com docs/KANBAN.md):"
	@echo "👉 Acesse: http://localhost:3000/kanban-timeline.html"
	@echo "=================================================================="
	@python3 -m http.server 3000 --directory docs

# ==============================================================================
# 🤖 ENTREGA 12: CHATBOT DE RECOMENDAÇÃO COM IA GENERATIVA
# ==============================================================================

test apresentar:
	@.venv/bin/python tests/menu.py

chat-1:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-01-demonstracao-integracao-ia.py

chat-2:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-02-recomendacao-personalizada-cliente.py

chat-3:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-03-recomendacoes-distintas-clientes.py

chat-4:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-04-ajuda-busca-livros.py

chat-5:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-05-resposta-duvidas-livros.py

chat-6:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-06-sugestao-conteudos-relevantes.py

chat-7:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-07-avaliacao-feedback-util-nao-util.py

chat-8:
	@.venv/bin/python tests/entrega-12-chatbot-recomendacao/cenario-08-apresentacao-treinamento-ajuste-fino.py

chat-all:
	@.venv/bin/python tests/menu.py all 12

# ==============================================================================
# 🎓 ENTREGA 11: ANÁLISE DE VENDAS (NOVO PADRÃO EM tests/)
# ==============================================================================

analise-1:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-01-consulta-uma-categoria-periodo.py

analise-2:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-02-comparacao-multiplas-categorias.py

analise-3:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-03-validacao-grafico-linhas-reais-mes.py

analise-4:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-04-alteracao-datas-atualiza-grafico.py

analise-5:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-05-status-diferente-entregue-ignorado.py

analise-6:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-06-novo-pedido-entregue-reflete-grafico.py

analise-7:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-07-controle-acesso-admin-vs-cliente.py

analise-8:
	@.venv/bin/python tests/entrega-11-analise-vendas/cenario-08-tempo-resposta-menor-1-segundo.py

analise-all:
	@.venv/bin/python tests/menu.py all 11

# ==============================================================================
# 📦 VERSÃO ANTIGA DA ENTREGA 10 (arquivo único; os cenários válidos são os de tests/, ver vendas-all)
# ==============================================================================

cenario-1 test-1:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 1

cenario-2 test-2:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 2

cenario-3 test-3:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 3

cenario-4 test-4:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 4

cenario-5 test-5:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 5

cenario-6 test-6:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 6

cenario-7 test-7:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 7

cenario-8 test-8:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 8

cenario-9 test-9:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 9

cenario-10 test-10:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 10

cenario-11 test-11:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py 11

cenario-all test-all:
	@.venv/bin/python tests_presentation/test_roteiro_11_cenarios.py all

# Verifica se os templates seguem o padrão de interface (docs/UI_GUIDELINES.md)
ui-check:
	@bash scripts/ui-check.sh

# ==============================================================================
# 📄 DOCUMENTAÇÃO DAS ENTREGAS (Markdown/CSV é a fonte; Office é build)
# ==============================================================================
.PHONY: clientes-all pedido-all vendas-all

# Roda os 13 cenários do CRUD de clientes (Entrega 6) em sequência
clientes-all:
	@.venv/bin/python tests/menu.py all 6

# Roda os 8 cenários da criação de pedido (Entrega 8) em sequência
pedido-all:
	@.venv/bin/python tests/menu.py all 8

# Roda os 11 cenários de vendas e trocas (Entrega 10) em sequência
vendas-all:
	@.venv/bin/python tests/menu.py all 10

.PHONY: docs docs-check docs-kanban

# Regenera docs/entregas/out/ (slides, estimativa, DVP, caso de uso, plano de testes, diagramas)
docs:
	@.venv/bin/python scripts/docs/build.py

# Confere IDs de requisitos, marcadores de modelo e cenários citados
docs-check:
	@.venv/bin/python scripts/docs/conferir.py

# Recalcula a coluna To do de cada retrato de docs/kanban.md (só a entrega seguinte)
docs-kanban:
	@.venv/bin/python scripts/docs/gerar_kanban.py
