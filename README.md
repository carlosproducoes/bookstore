# Livraria LES

E-commerce de livros com recomendação por IA generativa. Projeto da disciplina Laboratório de Engenharia de Software, FATEC Mogi das Cruzes, 2º semestre de 2026.

Equipe: Carlos Gonçalves da Silva Neto e Luiz Felipe Pierre de Carvalho.

Este arquivo ensina a montar o ambiente, criar e popular o banco, configurar as variáveis e subir a aplicação.

## 1. O que o sistema usa

| Item | Versão | Onde roda |
|---|---|---|
| Java | 17 (código); a imagem Docker usa o JDK 21 | Container `bookstore-app` |
| Spring Boot | 4.1.1 (WebMVC, Data JPA, Validation, Security Crypto) | Container `bookstore-app` |
| Thymeleaf, HTML, CSS e JavaScript | Arquivos servidos pela própria aplicação | Container `bookstore-app` |
| Maven | 3.9 | Container `bookstore-app` |
| MySQL | 8.4 | Container `bookstore-mysql` |
| Ollama | 0.40 ou mais novo, com o modelo `bookstation-v1` | Sua máquina, fora do Docker |
| Gemini | `gemini-2.5-flash`, usado quando o Ollama não responde | Serviço externo |
| Python | 3.13, com Selenium 4 | Sua máquina (testes e documentos) |

## 2. O que instalar antes

1. **Docker** com Docker Compose (testado com Docker 29 e Compose 5).
2. **make** (já vem no macOS e no Linux).
3. **Python 3** e **Google Chrome**, só para rodar os testes automatizados.
4. **Ollama**, só para o chatbot com o modelo local. Sem ele, o chatbot usa o Gemini (passo 5).

Java e Maven não precisam estar instalados: a aplicação compila e roda dentro do container.

## 3. Subir o sistema

Rode os comandos nesta ordem, na raiz do projeto.

```bash
# 1. Crie o arquivo de configuração a partir do exemplo
cp .env.example .env

# 2. Suba os containers, crie as tabelas e carregue os dados
make setup
```

O `make setup` faz três coisas: sobe os containers (`docker compose up -d`), espera o MySQL responder e recria o banco (`make db:reset`).

Na primeira vez, o container da aplicação baixa as dependências do Maven e leva alguns minutos para responder. Acompanhe com:

```bash
docker logs -f bookstore-app
```

Quando aparecer `Started BookstoreApplication`, abra **http://localhost:8080**.

O sistema não tem login. No cabeçalho, o campo **Perfil** troca entre Cliente e Administrador, e o campo **Simulando** escolhe o cliente em uso.

## 4. Banco de dados

| Comando | O que faz |
|---|---|
| `make db:reset` | Apaga o banco, cria as tabelas, carrega os dados e reinicia a aplicação |
| `make db:create` | Só cria as tabelas (`database/create/`, 30 scripts) |
| `make db:populate` | Só carrega os dados (`database/populate/`, 30 scripts) |
| `make db:clear` | Só apaga e recria o banco vazio |

- Os scripts rodam em ordem numérica. Cada tabela tem um script de criação e um de carga.
- A aplicação não cria nem altera tabelas: ela só confere, ao iniciar, se as tabelas batem com o código. Se o banco estiver vazio ou desatualizado, a aplicação não sobe. Rode `make db:reset`.
- Para acessar o MySQL de fora do Docker: host `localhost`, porta `3308`, usuário e senha do `.env` (`DB_USER` e `DB_PASS`).

## 5. Variáveis e chaves

Todas as configurações ficam no arquivo `.env`, que **não é versionado**. O `.env.example` traz todos os nomes, sem nenhuma chave real.

| Variável | Para que serve | Valor do exemplo |
|---|---|---|
| `DB_NAME`, `DB_USER`, `DB_PASS` | Banco, usuário e senha do MySQL | `bookstore`, `root`, `root` |
| `SPRING_DATASOURCE_URL` | Endereço do banco quando a aplicação roda fora do Docker | `jdbc:mysql://localhost:3308/bookstore` |
| `OLLAMA_API_URL` | Endereço do Ollama visto de dentro do container | `http://host.docker.internal:11434/api/chat` |
| `OLLAMA_MODEL_NAME` | Nome do modelo local | `bookstation-v1` |
| `GEMINI_API_KEY` | Chave da API do Gemini | vazio: **preencha com a sua chave** |
| `GEMINI_MODEL_NAME` | Modelo do Gemini | `gemini-2.5-flash` |
| `AI_*` | Ajustes do chatbot (temperatura, memória da conversa, quantidade de livros por resposta, quantidade de livros do catálogo enviados ao modelo e tamanho máximo da resposta) | ver `.env.example` |

Depois de mudar o `.env`, recrie o container da aplicação: `docker compose up -d --force-recreate app`.

### Chatbot: duas formas de funcionar

O chatbot tenta primeiro o modelo local no Ollama. Se o Ollama não responder no tempo limite, ele usa o Gemini.

**Forma A — só o Gemini (mais simples).** Crie uma chave em https://aistudio.google.com/apikey, coloque em `GEMINI_API_KEY` no `.env` e recrie o container. Não precisa do Ollama.

**Forma B — modelo local no Ollama.**

1. Instale o Ollama (https://ollama.com) e deixe o serviço rodando.
2. Coloque o arquivo do modelo ajustado (`.gguf`) na pasta `ai-training/`, com o nome que está na linha `FROM` do `ai-training/Modelfile`. O arquivo tem cerca de 940 MB e não fica no repositório. Ele é gerado pelo notebook `ai-training/Colab_FineTuning_Bookstation_GGUF.ipynb`, com os dados de `ai-training/fine_tuning_dataset.jsonl`. O arquivo já treinado pode ser baixado em https://drive.google.com/file/d/1spEBdjEVgvZv-zGyVTjWL1wkE-pY_0cc/view (o Google Drive avisa que não verifica vírus em arquivos grandes; confirme o download e mantenha o nome `Qwen2.5-1.5B-Instruct.Q4_K_M.gguf`).
3. Crie o modelo:

```bash
ollama create bookstation-v1 -f ai-training/Modelfile
ollama list   # deve mostrar bookstation-v1
```

Sem o Ollama e sem a chave do Gemini, o resto do sistema funciona, e o chatbot avisa que está indisponível.

## 6. Testes automatizados

Os testes são cenários em Python com Selenium, que operam o sistema no Chrome. Eles ficam em `tests/`, um arquivo por cenário, em uma pasta por entrega.

```bash
# uma vez só: ambiente Python
python3 -m venv .venv
.venv/bin/pip install -r requirements.txt

# com o sistema no ar (passo 3)
make test
```

O `make test` abre um menu e uma janela do Chrome que fica aberta entre os cenários. A tecla `E` troca de entrega, o número roda um cenário e `T` roda todos da entrega. Detalhes em `tests/README.md`.

Antes de uma rodada completa, restaure os dados com `make db:reset`: alguns cenários consomem cupons e estoque da carga.

## 7. Publicar a aplicação (deploy)

O projeto não tem um ambiente de produção publicado. A publicação é feita com o mesmo Docker Compose, em um servidor com Docker:

1. Copie o repositório para o servidor (`git clone`).
2. Crie o `.env` a partir do `.env.example`, com uma senha forte em `DB_PASS` e a sua `GEMINI_API_KEY`.
3. Rode `make setup`.
4. Libere a porta `8080` do servidor. A porta `3308` (MySQL) só deve ser liberada se você precisar acessar o banco de fora.

Limites desta forma de publicar, que valem para um projeto acadêmico: a aplicação roda com `mvn spring-boot:run` (modo de desenvolvimento, com recarga automática), sem HTTPS e sem login.

## 8. Comandos do dia a dia

| Comando | O que faz |
|---|---|
| `make up` | Sobe os containers |
| `make setup` | Sobe os containers e recria o banco |
| `make db:reset` | Recria o banco com a carga inicial |
| `make test` | Menu dos testes automatizados |
| `make clientes-all`, `make pedido-all`, `make vendas-all`, `make analise-all`, `make chat-all` | Roda todos os cenários de uma entrega (6, 8, 10, 11 e 12) |
| `make ui-check` | Confere se as telas seguem o padrão de interface |
| `make docs` | Gera os documentos das entregas em `docs/entregas/out/` |
| `docker compose down` | Para os containers (os dados do banco ficam no volume) |

## 9. Problemas comuns

| Sintoma | Causa provável | O que fazer |
|---|---|---|
| A página não abre logo depois do `make setup` | A aplicação ainda está compilando | Acompanhe `docker logs -f bookstore-app` até `Started BookstoreApplication` |
| A aplicação cai ao iniciar, com erro de validação de tabela ou coluna | Banco vazio ou diferente dos scripts | `make db:reset` |
| `make` reclama que não achou o `.env` | Faltou copiar o exemplo | `cp .env.example .env` |
| O chatbot responde que está indisponível | Ollama parado e `GEMINI_API_KEY` vazia | Siga a forma A ou a forma B do passo 5 |
| Um cenário de teste falha na segunda execução | Ele consumiu um cupom ou o estoque da carga | `make db:reset` e rode de novo |

## 10. Onde está cada coisa

| Pasta | Conteúdo |
|---|---|
| `src/main/java/.../bookstore/` | Código Java, um pacote por funcionalidade (`customer`, `catalog`, `checkout`, `order`, `analytics`, `chat`, `core`) |
| `src/main/resources/templates/` | Telas (Thymeleaf) |
| `database/create/` e `database/populate/` | Scripts de criação e de carga do banco |
| `tests/` | Cenários de teste automatizados |
| `ai-training/` | Dados e roteiro do ajuste fino do modelo de recomendação |
| `docs/` | Requisitos, modelo de dados e padrão de interface |
| `docs/entregas/out/` | Documentos das entregas: apresentação, estimativa, DVP, caso de uso e plano de testes |
| `prototipo/` | Protótipo navegável da Entrega 2 (abra `prototipo/index.html`) |
