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
	@echo "Reiniciando o app para aplicar ddl-auto do Spring..."
	@docker compose restart app
