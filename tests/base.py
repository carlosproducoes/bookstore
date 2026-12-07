"""
Motor base para os testes automatizados visuais (Selenium).
Fornece funções em português claro e aplica destaque visual (borda azul + rolagem suave)
em todos os elementos interagidos durante a apresentação.
"""
import os
import subprocess
import time
from pathlib import Path
from selenium.common.exceptions import StaleElementReferenceException
from selenium import webdriver
from selenium.webdriver.chrome.service import Service as ChromeService
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select
from webdriver_manager.chrome import ChromeDriverManager

URL_BASE = os.getenv("BASE_URL", "http://localhost:8080")
FATOR_VELOCIDADE = float(os.getenv("VELOCIDADE", "1.0"))


def definir_velocidade(fator: float):
    """Altera a velocidade global das pausas durante a apresentação (ex: 0.5 = rápido, 1.0 = normal, 1.5 = lento)."""
    global FATOR_VELOCIDADE
    FATOR_VELOCIDADE = fator


def obter_velocidade() -> float:
    return FATOR_VELOCIDADE


def pausar(segundos: float = 1.5):
    """Pausa a execução proporcionalmente à velocidade escolhida."""
    time.sleep(max(0.1, segundos * FATOR_VELOCIDADE))


def abrir_navegador():
    """Abre o navegador Google Chrome maximizado (ou Safari como fallback)."""
    options = webdriver.ChromeOptions()
    options.add_argument("--start-maximized")
    options.add_experimental_option("excludeSwitches", ["enable-automation"])
    options.add_experimental_option("useAutomationExtension", False)

    if os.getenv("HEADLESS", "0") == "1":
        options.add_argument("--headless=new")
        options.add_argument("--window-size=1440,900")

    try:
        driver = webdriver.Chrome(
            service=ChromeService(ChromeDriverManager().install()),
            options=options,
        )
    except Exception:
        driver = webdriver.Safari()
        driver.maximize_window()

    driver.implicitly_wait(10)
    return driver


def fechar_navegador(driver):
    """Fecha o navegador com segurança."""
    try:
        driver.quit()
    except Exception:
        pass


def executar_cenario(funcao_rodar):
    """
    Executa um cenário individualmente quando o arquivo é chamado direto pelo terminal ou VS Code.
    Se a variável MANTER_ABERTO=1 estiver ativa, aguarda ENTER antes de fechar.
    """
    driver = abrir_navegador()
    try:
        funcao_rodar(driver)
        if os.getenv("MANTER_ABERTO", "0") == "1":
            input("\n>>> Pressione [ENTER] para fechar o navegador...")
    finally:
        fechar_navegador(driver)


# ==============================================================================
# 🎨 FUNÇÕES VISUAIS E DE INTERAÇÃO BÁSICA
# ==============================================================================

def titulo_cenario(texto: str):
    """Imprime o cabeçalho destacado do cenário no terminal."""
    print("\n" + "=" * 70)
    print(f" 🎯 {texto}")
    print("=" * 70)


def passo(texto: str):
    """Imprime o passo atual no terminal."""
    print(f"\n👉 {texto}")


def concluir_cenario(mensagem: str):
    """Imprime a mensagem de sucesso ao final do cenário e mantém a tela visível."""
    print(f"\n✅ {mensagem}")
    pausar(2.5)


CLASSE_FOCO_ACAO = "robo-foco-acao"           # Borda azul/roxa (cliques e preenchimento de campos)
CLASSE_FOCO_VALIDACAO = "robo-foco-validacao" # Borda verde (validação do gráfico e resultados)


def destacar_elemento(driver, elemento, classe_foco: str = CLASSE_FOCO_ACAO):
    """
    1. Garante que o <style> com as classes de foco exista na página.
    2. Remove as classes de foco de TODOS os elementos da página.
    3. Rola suavemente até o elemento atual e adiciona a classe de foco nele.
    """
    try:
        driver.execute_script(
            """
            if (!document.getElementById('estilo-foco-robo')) {
                const style = document.createElement('style');
                style.id = 'estilo-foco-robo';
                style.innerHTML = `
                    .robo-foco-acao {
                        outline: 3px solid #2563eb !important;
                        outline-offset: 2px !important;
                        transition: outline 0.15s ease !important;
                    }
                    .robo-foco-validacao {
                        outline: 3px solid #16a34a !important;
                        outline-offset: 2px !important;
                        transition: outline 0.15s ease !important;
                    }
                `;
                document.head.appendChild(style);
            }

            document.querySelectorAll('.robo-foco-acao, .robo-foco-validacao').forEach(el => {
                el.classList.remove('robo-foco-acao', 'robo-foco-validacao');
            });

            arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});
            """,
            elemento,
        )

        driver.execute_script(
            "arguments[0].classList.add(arguments[1]);",
            elemento,
            classe_foco,
        )
    except Exception:
        pass


def abrir_pagina(driver, caminho: str, espera: float = 1.5):
    """Abre uma rota do sistema (ex: '/admin/orders')."""
    url = caminho if caminho.startswith("http") else f"{URL_BASE}{caminho}"
    driver.get(url)
    pausar(espera)


def clicar_id(driver, id_elemento: str, espera: float = 2.0):
    """Encontra um elemento pelo seu ID, destaca na tela e clica."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    try:
        elemento.click()
    except Exception:
        driver.execute_script("arguments[0].click();", elemento)
    pausar(espera)


def focar_id(driver, id_elemento: str, espera: float = 1.5):
    """Apenas rola a tela até o elemento e destaca com borda verde para mostrar ao professor."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(espera)
    return elemento


def obter_texto_id(driver, id_elemento: str) -> str:
    """Retorna o texto visível de um elemento pelo ID."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_VALIDACAO)
    return elemento.text


def elemento_esta_visivel(driver, id_elemento: str) -> bool:
    """Verifica se um elemento está visível na tela e o destaca."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_VALIDACAO)
    return elemento.is_displayed()


# ==============================================================================
# 📊 FUNÇÕES ESPECÍFICAS: ENTREGA 11 (ANÁLISE DE VENDAS / GRÁFICO)
# ==============================================================================

def garantir_pedido_18_em_transporte():
    """
    Garante no banco que o Pedido #18 (Junho/2026, categoria Fantasia, R$ 200,00)
    esteja com status 'EM TRANSPORTE' antes de iniciar os cenários de comparação/entrega.
    """
    comando = [
        "docker", "exec", "-i", "bookstore-mysql",
        "mysql", "--default-character-set=utf8mb4", "-u", "root", "-proot", "bookstore",
        "-e",
        "UPDATE orders SET status='EM TRANSPORTE' WHERE id=18; "
        "UPDATE order_items SET status='EM TRANSPORTE' WHERE order_id=18;",
    ]
    subprocess.run(comando, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def abrir_tela_analise_vendas(driver, parametros_url: str = ""):
    """Abre a tela administrativa do Gráfico de Análise de Vendas com perfil ADMIN."""
    sufixo = f"&{parametros_url}" if parametros_url else ""
    abrir_pagina(driver, f"/admin/analytics/sales?role=ADMIN{sufixo}", espera=1.8)


def definir_periodo(driver, data_inicio: str, data_fim: str):
    """Preenche os campos de Data Inicial e Data Final (formato YYYY-MM-DD)."""
    for id_campo, valor_data in [("startDate", data_inicio), ("endDate", data_fim)]:
        campo = driver.find_element(By.ID, id_campo)
        destacar_elemento(driver, campo)
        driver.execute_script(
            "arguments[0].value = arguments[1]; "
            "arguments[0].dispatchEvent(new Event('change'));",
            campo,
            valor_data,
        )
        pausar(0.5)


def selecionar_categorias(driver, ids_categorias: list[int]):
    """Limpa a seleção atual e marca apenas as categorias informadas na lista de IDs."""
    clicar_id(driver, "btn-clear-categories", espera=0.7)
    for id_cat in ids_categorias:
        checkbox = driver.find_element(By.ID, f"cat-check-{id_cat}")
        if not checkbox.is_selected():
            destacar_elemento(driver, checkbox)
            checkbox.click()
            pausar(0.5)


def selecionar_todas_as_categorias(driver):
    """Clica no botão 'Selecionar Todas' as categorias."""
    clicar_id(driver, "btn-select-all-categories", espera=0.8)


def consultar_grafico(driver, espera: float = 2.2):
    """Clica no botão 'Consultar Histórico' para atualizar o gráfico."""
    clicar_id(driver, "btn-consultar-vendas", espera=espera)
    focar_id(driver, "salesLineChart", espera=1.0)


def obter_valores_mensais_no_grafico(driver, id_categoria: int) -> list[float]:
    """Retorna a lista de valores mensais plotados no gráfico para o ID da categoria informada."""
    return driver.execute_script(
        "const s = window.salesChartData.series.find(item => item.categoryId === arguments[0]);"
        "return s ? s.data.map(v => Number(v)) : [];",
        id_categoria,
    )


def obter_meses_no_eixo_x(driver) -> list[str]:
    """Retorna os rótulos de mês/ano exibidos no eixo horizontal do gráfico."""
    return driver.execute_script("return window.salesChartInstance.data.labels;")


def obter_quantidade_linhas_grafico(driver) -> int:
    """Retorna quantas linhas (categorias) estão desenhadas no gráfico."""
    return driver.execute_script(
        "return window.salesChartInstance.data.datasets.length;"
    )


def obter_tipo_grafico(driver) -> str:
    """Retorna o tipo configurado no Chart.js (ex: 'line')."""
    return driver.execute_script("return window.salesChartInstance.config.type;")


def obter_titulo_eixo_vertical(driver) -> str:
    """Retorna o título do eixo Y do gráfico (ex: 'Valor Total de Vendas (R$)')."""
    return driver.execute_script(
        "return window.salesChartInstance.options.scales.y.title.text;"
    )


def obter_total_categoria(driver, id_categoria: int) -> float:
    """Lê o valor total acumulado da categoria plotado no gráfico."""
    focar_id(driver, "salesLineChart", espera=0.8)
    return float(driver.execute_script(
        "const s = window.salesChartData.series.find(item => item.categoryId === arguments[0]);"
        "return s ? s.totalCategoryAmount : 0;",
        id_categoria,
    ))


def obter_total_geral(driver) -> float:
    """Lê o valor total geral do período na tabela resumo."""
    elemento_total = driver.find_element(By.ID, "analytics-grand-total")
    destacar_elemento(driver, elemento_total, classe_foco=CLASSE_FOCO_VALIDACAO)
    return float(elemento_total.get_attribute("data-grand-total"))


def obter_tempo_resposta_ms(driver) -> int:
    """Lê o tempo de processamento da consulta (em milissegundos) exibido no badge da tela."""
    badge = driver.find_element(By.ID, "badge-response-time")
    destacar_elemento(driver, badge, classe_foco=CLASSE_FOCO_VALIDACAO)
    return int(badge.get_attribute("data-elapsed-ms"))


# ==============================================================================
# 🤖 FUNÇÕES DE NEGÓCIO: CHATBOT DE RECOMENDAÇÃO COM IA GENERATIVA (ENTREGA 12)
# ==============================================================================

def resetar_estado_chatbot_padrao():
    """Restaura as sessões, mensagens com feedback e preferências iniciais a partir dos scripts database/populate/."""
    raiz = Path(__file__).resolve().parents[1]
    sql_limpeza = (
        "SET FOREIGN_KEY_CHECKS=0; "
        "TRUNCATE TABLE chat_messages; "
        "TRUNCATE TABLE chat_sessions; "
        "TRUNCATE TABLE category_customer; "
        "SET FOREIGN_KEY_CHECKS=1;"
    )
    sql_18 = (raiz / "database/populate/018_populate_chat_sessions_table.sql").read_text(encoding="utf-8")
    sql_25 = (raiz / "database/populate/025_populate_chat_messages_table.sql").read_text(encoding="utf-8")
    sql_30 = (raiz / "database/populate/030_populate_category_customer_table.sql").read_text(encoding="utf-8")

    comando = [
        "docker", "exec", "-i", "bookstore-mysql",
        "mysql", "--default-character-set=utf8mb4", "-u", "root", "-proot", "bookstore",
        "-e", f"{sql_limpeza}\n{sql_30}\n{sql_18}\n{sql_25}",
    ]
    subprocess.run(comando, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def abrir_catalogo_como_cliente(driver, id_cliente: int = 1):
    """Abre o catálogo no perfil CLIENTE, seleciona o cliente desejado e recalibra o modelo inicial."""
    abrir_pagina(driver, "/customer-home?role=CUSTOMER", espera=1.2)
    driver.execute_script("fetch('/api/chat/retrain', {method: 'POST'});")
    pausar(0.4)
    selecionar_cliente_simulacao(driver, id_cliente)


def selecionar_cliente_simulacao(driver, id_cliente: int):
    """Seleciona o cliente ativo no cabeçalho de simulação ('Simulando como:')."""
    seletor = driver.find_element(By.ID, "simulation-customer-select")
    valor_atual = seletor.get_attribute("value")
    if str(valor_atual) != str(id_cliente):
        destacar_elemento(driver, seletor, classe_foco=CLASSE_FOCO_ACAO)
        Select(seletor).select_by_value(str(id_cliente))
        pausar(1.4)
    else:
        destacar_elemento(driver, seletor, classe_foco=CLASSE_FOCO_ACAO)
        pausar(0.6)


def abrir_chatbot(driver):
    """Abre o painel flutuante do Assistente Literário IA caso esteja fechado."""
    painel = driver.find_element(By.ID, "chat-panel")
    if "hidden" in (painel.get_attribute("class") or ""):
        clicar_id(driver, "chat-toggle-btn", espera=1.0)
        if "hidden" in (painel.get_attribute("class") or ""):
            driver.execute_script("if (window.LesChat) window.LesChat.openPanel();")
            pausar(0.8)
    else:
        focar_id(driver, "chat-panel", espera=0.5)


def iniciar_nova_conversa_chatbot(driver):
    """Clica no botão '🔄 Nova Conversa' para encerrar a sessão atual e limpar o histórico do chat."""
    abrir_chatbot(driver)
    clicar_id(driver, "btn-new-chat-session", espera=1.0)


def enviar_mensagem_chatbot(driver, texto_pergunta: str) -> dict:
    """Digita uma pergunta no campo do chatbot, envia e retorna os dados da resposta gerada pela IA."""
    abrir_chatbot(driver)
    mensagens_antes = len(driver.find_elements(By.CSS_SELECTOR, ".chat-ai-message"))

    campo = driver.find_element(By.ID, "chat-input")
    destacar_elemento(driver, campo, classe_foco=CLASSE_FOCO_ACAO)
    campo.clear()
    campo.send_keys(texto_pergunta)
    pausar(0.6)

    clicar_id(driver, "chat-send-btn", espera=1.0)

    # Aguarda a resposta da IA (Ollama local com timeout 15s ou fallback Gemini)
    inicio = time.time()
    while time.time() - inicio < 20:
        msgs = driver.find_elements(By.CSS_SELECTOR, ".chat-ai-message")
        if len(msgs) > mensagens_antes:
            break
        time.sleep(0.3)

    pausar(0.8)
    return obter_ultima_resposta_chatbot(driver)


def obter_ultima_resposta_chatbot(driver) -> dict:
    """Lê a última mensagem respondida pela IA no chat, aplica foco verde de validação e extrai livros/motor."""
    # O chat redesenha todas as mensagens a cada resposta: se a tela mudar durante a leitura, lê de novo.
    for _ in range(10):
        try:
            return _ler_ultima_resposta_chatbot(driver)
        except StaleElementReferenceException:
            time.sleep(0.4)
    return _ler_ultima_resposta_chatbot(driver)


def _ler_ultima_resposta_chatbot(driver) -> dict:
    msgs = driver.find_elements(By.CSS_SELECTOR, ".chat-ai-message")
    if not msgs:
        return {"id": 0, "texto": "", "motor": "", "titulos_recomendados": [], "feedback": None}

    ultima = msgs[-1]
    destacar_elemento(driver, ultima, classe_foco=CLASSE_FOCO_VALIDACAO)

    msg_id = int(ultima.get_attribute("data-message-id") or "0")
    texto = ultima.find_element(By.CSS_SELECTOR, ".chat-ai-text").text
    motor = ultima.find_element(By.CSS_SELECTOR, ".chat-engine-badge").text
    cards = ultima.find_elements(By.CSS_SELECTOR, ".chat-book-card")
    titulos = [c.get_attribute("data-book-title") for c in cards]

    status_els = ultima.find_elements(By.CSS_SELECTOR, ".chat-feedback-status")
    feedback = status_els[0].get_attribute("data-feedback") if status_els else None

    pausar(1.0)
    return {
        "id": msg_id,
        "texto": texto,
        "motor": motor,
        "titulos_recomendados": titulos,
        "feedback": feedback,
    }


def avaliar_ultima_resposta_chatbot(driver, tipo_feedback: str = "HELPFUL") -> dict:
    """Clica em '👍 Útil' (HELPFUL) ou '👎 Não útil' (UNHELPFUL) na última resposta da IA."""
    ultima = obter_ultima_resposta_chatbot(driver)
    msg_id = ultima["id"]
    prefixo = "btn-helpful-" if tipo_feedback.upper() == "HELPFUL" else "btn-unhelpful-"
    # O chat pode redesenhar as mensagens no instante do clique e o clique se perde:
    # confere se a tela mostrou a avaliação gravada e, se não mostrou, clica de novo.
    resposta = ultima
    for _ in range(3):
        if not driver.find_elements(By.ID, f"{prefixo}{msg_id}"):
            break  # o botão some quando a avaliação já foi gravada
        clicar_id(driver, f"{prefixo}{msg_id}", espera=1.2)
        inicio = time.time()
        resposta = obter_ultima_resposta_chatbot(driver)
        while resposta["feedback"] != tipo_feedback.upper() and time.time() - inicio < 4:
            time.sleep(0.4)
            resposta = obter_ultima_resposta_chatbot(driver)
        if resposta["feedback"] == tipo_feedback.upper():
            break
    return resposta


def abrir_modal_treinamento_ia(driver) -> dict:
    """Abre o modal '🧠 Fine-Tuning' do chatbot, destaca os indicadores e retorna as métricas."""
    abrir_chatbot(driver)
    clicar_id(driver, "btn-open-training-modal", espera=1.2)
    focar_id(driver, "training-architecture-card", espera=0.8)
    focar_id(driver, "training-metrics-grid", espera=0.8)

    return {
        "versao": obter_texto_id(driver, "metric-model-version"),
        "vendas": obter_texto_id(driver, "metric-sales-count"),
        "feedbacks": obter_texto_id(driver, "metric-feedbacks-count"),
        "progresso_auto_retreino": obter_texto_id(driver, "metric-auto-retrain-progress"),
        "exemplos_sft": obter_texto_id(driver, "metric-sft-examples"),
        "previa_jsonl": obter_texto_id(driver, "training-dataset-preview"),
    }


def executar_retreinamento_ia_no_modal(driver) -> dict:
    """Clica no botão '🔄 Consolidar Novos Dados / Gerar .jsonl Agora' dentro do modal de Fine-Tuning."""
    clicar_id(driver, "btn-retrain-model", espera=1.5)
    focar_id(driver, "training-dataset-preview", espera=1.0)
    return {
        "versao": obter_texto_id(driver, "metric-model-version"),
        "exemplos_sft": obter_texto_id(driver, "metric-sft-examples"),
        "previa_jsonl": obter_texto_id(driver, "training-dataset-preview"),
    }


def fechar_modal_treinamento_ia(driver):
    """Fecha o modal de Fine-Tuning da IA."""
    clicar_id(driver, "btn-close-training-modal", espera=0.8)



# ==============================================================================
# 👤 FUNÇÕES ESPECÍFICAS: ENTREGA 6 (CRUD DE CLIENTES)
# ==============================================================================

def gerar_cpf() -> str:
    """Gera um CPF válido e aleatório (só dígitos), para o cenário poder rodar várias vezes."""
    import random
    numeros = [random.randint(0, 9) for _ in range(9)]
    for _ in range(2):
        soma = sum(valor * peso for valor, peso in zip(numeros, range(len(numeros) + 1, 1, -1)))
        numeros.append((soma * 10 % 11) % 10)
    return "".join(str(n) for n in numeros)


def gerar_email(prefixo: str = "cliente") -> str:
    """Gera um e-mail único para o cenário."""
    return f"{prefixo}.{int(time.time() * 1000) % 100000000}@teste.com"


def _buscar_sem_espera(driver, por, seletor):
    """Procura elementos que podem não existir, sem aguardar os 10 s da espera implícita."""
    driver.implicitly_wait(0)
    try:
        return driver.find_elements(por, seletor)
    finally:
        driver.implicitly_wait(10)


def _digitar(driver, elemento, texto: str, espera: float):
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    elemento.clear()
    elemento.send_keys(texto)
    pausar(espera)


def preencher_id(driver, id_elemento: str, texto: str, espera: float = 0.3):
    """Limpa e preenche um campo de texto pelo ID."""
    _digitar(driver, driver.find_element(By.ID, id_elemento), texto, espera)


def preencher_nome(driver, nome_campo: str, texto: str, espera: float = 0.3):
    """Limpa e preenche um campo de texto pelo atributo name (dentro do conteúdo da página)."""
    _digitar(driver, driver.find_element(By.CSS_SELECTOR, f"main [name='{nome_campo}']"), texto, espera)


def preencher_data_id(driver, id_elemento: str, data_iso: str, espera: float = 0.3):
    """Preenche um campo de data (formato AAAA-MM-DD) pelo ID."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    driver.execute_script(
        "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
        elemento, data_iso)
    pausar(espera)


def selecionar_id(driver, id_elemento: str, valor: str, espera: float = 0.3):
    """Escolhe uma opção de uma lista pelo valor (código) da opção."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    Select(elemento).select_by_value(valor)
    pausar(espera)


def selecionar_texto_id(driver, id_elemento: str, texto: str, espera: float = 0.3):
    """Escolhe uma opção de uma lista pelo texto visível."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    Select(elemento).select_by_visible_text(texto)
    pausar(espera)


def marcar_id(driver, id_elemento: str, marcado: bool = True, espera: float = 0.4):
    """Marca ou desmarca uma caixa de seleção pelo ID."""
    elemento = driver.find_element(By.ID, id_elemento)
    destacar_elemento(driver, elemento, classe_foco=CLASSE_FOCO_ACAO)
    if elemento.is_selected() != marcado:
        driver.execute_script("arguments[0].click();", elemento)
    pausar(espera)


def confirmar_id(driver, id_elemento: str, espera: float = 1.5):
    """Ação destrutiva: o 1º clique pede a confirmação no próprio botão e o 2º executa."""
    clicar_id(driver, id_elemento, espera=1.0)
    clicar_id(driver, id_elemento, espera=espera)


def confirmar_botao_da_linha(driver, texto_da_linha: str, texto_do_botao: str, espera: float = 1.5):
    """Na linha da tabela que contém o texto, clica duas vezes (confirmação) no botão indicado."""
    xpath = f"//*[self::tr or self::article][contains(., '{texto_da_linha}')]//button[contains(., '{texto_do_botao}')]"
    botao = driver.find_element(By.XPATH, xpath)
    destacar_elemento(driver, botao, classe_foco=CLASSE_FOCO_ACAO)
    botao.click()
    pausar(1.0)
    botao = driver.find_element(By.XPATH, f"//*[self::tr or self::article][contains(., '{texto_da_linha}')]//button[@data-confirm]")
    botao.click()
    pausar(espera)


def clicar_botao_da_linha(driver, texto_da_linha: str, texto_do_botao: str, espera: float = 1.5):
    """Na linha da tabela que contém o texto, clica no botão indicado."""
    xpath = f"//*[self::tr or self::article][contains(., '{texto_da_linha}')]//button[contains(., '{texto_do_botao}')]"
    botao = driver.find_element(By.XPATH, xpath)
    destacar_elemento(driver, botao, classe_foco=CLASSE_FOCO_ACAO)
    botao.click()
    pausar(espera)


def obter_mensagem(driver, tipo: str = "success") -> str:
    """Texto da mensagem exibida no topo da tela. Tipos: success, error, warning, info. Vazio se não houver."""
    elementos = _buscar_sem_espera(driver, By.ID, f"flash-{tipo}")
    if not elementos:
        return ""
    destacar_elemento(driver, elementos[0], classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(1.0)
    return elementos[0].text.strip()


def obter_erros_dos_campos(driver) -> list[str]:
    """Lista das mensagens de erro exibidas junto aos campos do formulário."""
    elementos = [e for e in _buscar_sem_espera(driver, By.CSS_SELECTOR, ".field-error") if e.is_displayed()]
    if elementos:
        destacar_elemento(driver, elementos[0], classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
    return [e.text.strip() for e in elementos]


def texto_da_pagina(driver) -> str:
    """Todo o texto visível do conteúdo da página."""
    return driver.find_element(By.TAG_NAME, "main").text


def endereco_atual(driver) -> str:
    """Endereço (URL) da página aberta."""
    return driver.current_url


def linha_da_tabela_contem(driver, texto: str) -> bool:
    """Diz se existe uma linha de tabela (ou cartão de endereço/cartão de crédito) com o texto e a destaca."""
    linhas = _buscar_sem_espera(driver, By.XPATH, f"//*[self::tr or self::article][contains(., '{texto}')]")
    if linhas:
        destacar_elemento(driver, linhas[0], classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
    return bool(linhas)


def texto_da_linha(driver, texto: str) -> str:
    """Texto completo da primeira linha de tabela que contém o texto."""
    linhas = _buscar_sem_espera(driver, By.XPATH, f"//*[self::tr or self::article][contains(., '{texto}')]")
    if not linhas:
        return ""
    destacar_elemento(driver, linhas[0], classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(1.0)
    return linhas[0].text


def preencher_endereco(driver, prefixo: str, endereco: dict):
    """
    Preenche um bloco de endereço. Prefixos: 'residential-address', 'delivery-address',
    'billing-address' (cadastro do cliente) ou 'address' (tela de endereços).
    """
    preencher_id(driver, f"{prefixo}-label", endereco["identificacao"])
    preencher_id(driver, f"{prefixo}-cep", endereco["cep"])
    selecionar_id(driver, f"{prefixo}-state", endereco["estado"], espera=1.2)  # carrega as cidades do estado
    selecionar_id(driver, f"{prefixo}-city", endereco["cidade"])
    preencher_id(driver, f"{prefixo}-neighborhood", endereco["bairro"])
    selecionar_id(driver, f"{prefixo}-street-type", endereco["tipo_logradouro"])
    selecionar_id(driver, f"{prefixo}-residence-type", endereco["tipo_residencia"])
    preencher_id(driver, f"{prefixo}-street", endereco["logradouro"])
    preencher_id(driver, f"{prefixo}-number", endereco["numero"])


ENDERECO_PADRAO = {
    "identificacao": "Casa", "cep": "08700000", "estado": "SP", "cidade": "Mogi das Cruzes",
    "bairro": "Centro", "tipo_logradouro": "STREET", "tipo_residencia": "HOUSE",
    "logradouro": "Rua das Flores", "numero": "100",
}


def abrir_cadastro_de_cliente(driver):
    """Abre a consulta de clientes e clica em 'Novo cliente'."""
    abrir_pagina(driver, "/admin/customers")
    clicar_id(driver, "btn-new-customer", espera=1.2)


def preencher_dados_pessoais(driver, cliente: dict):
    """Preenche nome, gênero, nascimento, CPF, e-mail e telefone no cadastro de cliente."""
    preencher_id(driver, "name", cliente["nome"])
    selecionar_id(driver, "gender", cliente.get("genero", "FEMALE"))
    preencher_data_id(driver, "birth", cliente.get("nascimento", "1995-05-20"))
    preencher_id(driver, "cpf", cliente["cpf"])
    preencher_id(driver, "email", cliente["email"])
    selecionar_id(driver, "phoneType", cliente.get("tipo_telefone", "MOBILE"))
    preencher_id(driver, "ddd", cliente.get("ddd", "11"))
    preencher_id(driver, "phoneNumber", cliente.get("telefone", "987654321"))


def preencher_senha_do_cadastro(driver, senha: str, confirmacao: str):
    """Preenche a senha e a confirmação no cadastro de cliente."""
    preencher_id(driver, "password", senha)
    preencher_id(driver, "passwordConfirmation", confirmacao)


def cadastrar_cliente(driver, cliente: dict, senha: str = "Senha@123", confirmacao: str = None):
    """
    Preenche o cadastro completo (dados, senha e endereço residencial, usado também
    como entrega e cobrança) e salva.
    """
    abrir_cadastro_de_cliente(driver)
    preencher_dados_pessoais(driver, cliente)
    preencher_senha_do_cadastro(driver, senha, senha if confirmacao is None else confirmacao)
    preencher_endereco(driver, "residential-address", cliente.get("endereco", ENDERECO_PADRAO))
    marcar_id(driver, "same-delivery", True)
    marcar_id(driver, "same-address", True)
    clicar_id(driver, "btn-save-customer", espera=1.8)


def filtrar_clientes(driver, codigo: str = "", nome: str = "", cpf: str = "", email: str = "", status: str = ""):
    """Abre a consulta de clientes, preenche os filtros informados e clica em 'Filtrar'."""
    abrir_pagina(driver, "/admin/customers")
    for id_campo, valor in (("filter-code", codigo), ("filter-name", nome), ("filter-cpf", cpf), ("filter-email", email)):
        if valor:
            preencher_id(driver, id_campo, valor)
    if status:
        selecionar_id(driver, "filter-status", status)
    clicar_id(driver, "btn-filter", espera=1.5)


def obter_clientes_listados(driver) -> list[dict]:
    """Clientes visíveis na consulta: lista de {codigo, nome, cpf, email, status}."""
    linhas = [l for l in _buscar_sem_espera(driver, By.CSS_SELECTOR, "#tbody tr[data-customer]") if l.is_displayed()]
    if linhas:
        destacar_elemento(driver, driver.find_element(By.ID, "tbody"), classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
    return [{"codigo": l.get_attribute("data-code"), "nome": l.get_attribute("data-name"),
             "cpf": l.get_attribute("data-cpf"), "email": l.get_attribute("data-email"),
             "status": l.get_attribute("data-status")} for l in linhas]


def obter_codigo_do_cliente(driver, cpf: str) -> str:
    """Consulta o cliente pelo CPF e devolve o código (ex.: CLI010). Vazio se não existir."""
    filtrar_clientes(driver, cpf=cpf)
    clientes = [c for c in obter_clientes_listados(driver) if c["cpf"] == cpf]
    return clientes[0]["codigo"] if clientes else ""


def abrir_detalhes_do_cliente(driver, codigo: str):
    """Abre a tela de detalhes do cliente."""
    abrir_pagina(driver, f"/admin/customers/{codigo}")


def criar_cliente_de_teste(driver, nome: str = "Cliente de Teste") -> dict:
    """Cadastra um cliente novo, com CPF e e-mail gerados, e devolve os dados com o código."""
    cliente = {"nome": nome, "cpf": gerar_cpf(), "email": gerar_email()}
    cadastrar_cliente(driver, cliente)
    cliente["codigo"] = obter_codigo_do_cliente(driver, cliente["cpf"])
    assert cliente["codigo"], "O cliente de teste não foi cadastrado: " + (obter_mensagem(driver, "error") or "sem mensagem")
    return cliente


def elemento_existe(driver, id_elemento: str) -> bool:
    """Diz se existe na página um elemento com o ID (sem aguardar)."""
    return bool(_buscar_sem_espera(driver, By.ID, id_elemento))


def obter_pedidos_do_cliente(driver) -> list[dict]:
    """Pedidos listados nos detalhes do cliente: lista de {numero, data, itens, status, total}."""
    linhas = _buscar_sem_espera(driver, By.CSS_SELECTOR, "#customer-orders-table tbody tr")
    pedidos = []
    for linha in linhas:
        celulas = [c.text.strip() for c in linha.find_elements(By.TAG_NAME, "td")]
        if len(celulas) >= 5:
            pedidos.append({"numero": celulas[0], "data": celulas[1], "itens": celulas[2],
                            "status": celulas[3], "total": celulas[4]})
    if linhas:
        destacar_elemento(driver, driver.find_element(By.ID, "customer-orders-table"), classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
    return pedidos


# ==============================================================================
# 🛒 FUNÇÕES ESPECÍFICAS: ENTREGAS 8 E 10 (VENDAS E TROCAS)
# ==============================================================================

def reais(valor) -> str:
    """Formata um número como dinheiro para as mensagens do terminal (ex.: 34 -> 'R$ 34,00')."""
    return "R$ " + f"{float(valor):,.2f}".replace(",", "X").replace(".", ",").replace("X", ".")


def _valor_em_reais(texto: str) -> float:
    """Converte um texto de tela ('R$ 1.234,56', '− R$ 25,00') em número."""
    import re
    achado = re.search(r"\d[\d.]*,\d{2}", texto or "")
    return float(achado.group(0).replace(".", "").replace(",", ".")) if achado else 0.0


def _aguardar_troca_de_pagina(driver, elemento_antigo, limite: float = 6.0):
    """Aguarda a página recarregar depois de um envio feito por JavaScript (o elemento antigo deixa de existir)."""
    inicio = time.time()
    while time.time() - inicio < limite:
        try:
            elemento_antigo.is_enabled()
        except Exception:
            break
        time.sleep(0.1)
    inicio = time.time()
    while time.time() - inicio < limite:
        try:
            if driver.execute_script("return document.readyState") == "complete":
                return
        except Exception:
            pass
        time.sleep(0.1)


def _texto_se_existir(driver, id_elemento: str) -> str:
    """Texto do elemento, com destaque verde. Vazio se o elemento não existir ou estiver oculto."""
    elementos = [e for e in _buscar_sem_espera(driver, By.ID, id_elemento) if e.is_displayed()]
    if not elementos:
        return ""
    destacar_elemento(driver, elementos[0], classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(1.0)
    linhas = elementos[0].text.strip().split("\n")
    if len(linhas) > 1 and len(linhas[0].strip()) <= 1:  # ícone do aviso ("!", "✓", "i")
        linhas = linhas[1:]
    return "\n".join(linhas).strip()


# ----------------------------- Perfil em uso ---------------------------------

def entrar_como_cliente(driver, id_cliente: int = 1):
    """Começa uma sessão nova no perfil Cliente (sem sobras de pagamento anterior) e escolhe o cliente em uso."""
    abrir_pagina(driver, "/simulate/start-customer", espera=1.0)
    seletor = driver.find_element(By.ID, "simulation-customer-select")
    precisa_trocar = str(seletor.get_attribute("value")) != str(id_cliente)
    selecionar_cliente_simulacao(driver, id_cliente)
    if precisa_trocar:
        _aguardar_troca_de_pagina(driver, seletor)


def entrar_como_cliente_pelo_nome(driver, nome: str) -> int:
    """Entra como o cliente com o nome informado (o mais recente, se houver repetidos) e devolve o id dele."""
    abrir_pagina(driver, "/simulate/start-customer", espera=1.0)
    seletor = driver.find_element(By.ID, "simulation-customer-select")
    opcoes = [o for o in Select(seletor).options if o.text.strip() == nome]
    assert opcoes, f"O cliente '{nome}' não aparece na lista de clientes do cabeçalho."
    id_cliente = int(opcoes[-1].get_attribute("value"))
    selecionar_cliente_simulacao(driver, id_cliente)
    _aguardar_troca_de_pagina(driver, seletor)
    return id_cliente


def abrir_meus_pedidos(driver):
    """Abre a tela 'Meus pedidos e cupons' no perfil Cliente."""
    abrir_pagina(driver, "/orders?role=CUSTOMER")


def abrir_pedidos_do_administrador(driver, status: str = ""):
    """Abre a tela 'Pedidos e trocas' no perfil Administrador (opcional: só os pedidos com o status informado)."""
    from urllib.parse import quote
    filtro = f"&orderStatus={quote(status)}" if status else ""
    abrir_pagina(driver, f"/admin/orders?role=ADMIN{filtro}")


# ----------------------------- Catálogo e carrinho ---------------------------

def abrir_livro(driver, id_livro: int) -> dict:
    """Abre os detalhes do livro e devolve {id, titulo, preco, estoque} (estoque = unidades disponíveis para compra)."""
    import re
    abrir_pagina(driver, f"/books/{id_livro}?role=CUSTOMER", espera=1.0)
    titulo = driver.find_element(By.ID, "book-title").text.strip()
    preco = _valor_em_reais(driver.find_element(By.ID, "book-price").text)
    texto_estoque = obter_texto_id(driver, "book-stock")
    achado = re.search(r"\d+", texto_estoque)
    pausar(0.8)
    return {"id": id_livro, "titulo": titulo, "preco": preco, "estoque": int(achado.group(0)) if achado else 0}


def obter_estoque_do_livro(driver, id_livro: int) -> int:
    """Abre os detalhes do livro e devolve quantas unidades estão disponíveis para compra."""
    return abrir_livro(driver, id_livro)["estoque"]


def obter_limite_de_quantidade(driver) -> int:
    """Na tela do livro: maior quantidade que o campo 'Quantidade' aceita (limite pelo estoque)."""
    campo = driver.find_element(By.ID, "qtyInput")
    destacar_elemento(driver, campo, classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(0.8)
    return int(campo.get_attribute("max") or 0)


def adicionar_livro_ao_carrinho(driver, id_livro: int, quantidade: int = 1) -> dict:
    """Abre o livro, informa a quantidade e clica em 'Adicionar ao Carrinho'. Devolve os dados do livro antes da adição."""
    livro = abrir_livro(driver, id_livro)
    if quantidade != 1:
        preencher_id(driver, "qtyInput", str(quantidade), espera=0.6)
    clicar_id(driver, "btn-add-to-cart", espera=1.5)
    return livro


def abrir_carrinho(driver):
    """Abre o carrinho de compras no perfil Cliente."""
    abrir_pagina(driver, "/cart?role=CUSTOMER", espera=1.2)


def esvaziar_carrinho(driver):
    """Abre o carrinho e remove todos os itens (reservados e expirados)."""
    abrir_carrinho(driver)
    for _ in range(50):
        botoes = _buscar_sem_espera(driver, By.CSS_SELECTOR, "main form[action='/cart/remove'] button")
        if not botoes:
            break
        destacar_elemento(driver, botoes[0], classe_foco=CLASSE_FOCO_ACAO)
        botoes[0].click()
        pausar(0.6)


def itens_do_carrinho(driver) -> dict:
    """Itens reservados no carrinho aberto: {id_do_livro: quantidade}."""
    itens = {}
    for artigo in _buscar_sem_espera(driver, By.CSS_SELECTOR, "article[id^='cart-item-']"):
        id_livro = int(artigo.get_attribute("id").replace("cart-item-", ""))
        itens[id_livro] = int(artigo.find_element(By.ID, f"cart-qty-{id_livro}").get_attribute("value"))
    return itens


def alterar_quantidade_no_carrinho(driver, id_livro: int, quantidade: int):
    """No carrinho, troca a quantidade do item (a tela salva sozinha ao alterar o campo)."""
    campo = driver.find_element(By.ID, f"cart-qty-{id_livro}")
    destacar_elemento(driver, campo, classe_foco=CLASSE_FOCO_ACAO)
    pausar(0.6)
    driver.execute_script(
        "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
        campo, str(quantidade))
    _aguardar_troca_de_pagina(driver, campo)
    pausar(1.2)


def aumentar_quantidade_no_carrinho(driver, id_livro: int):
    """No carrinho, clica no botão '+' do item."""
    botao = driver.find_element(By.CSS_SELECTOR, f"#cart-item-{id_livro} button[data-qty-step='1']")
    destacar_elemento(driver, botao, classe_foco=CLASSE_FOCO_ACAO)
    pausar(0.6)
    botao.click()
    _aguardar_troca_de_pagina(driver, botao)
    pausar(1.2)


def remover_livro_do_carrinho(driver, id_livro: int):
    """No carrinho, clica em 'Remover' no item do livro."""
    botao = driver.find_element(By.CSS_SELECTOR, f"#cart-item-{id_livro} form[action='/cart/remove'] button")
    destacar_elemento(driver, botao, classe_foco=CLASSE_FOCO_ACAO)
    pausar(0.6)
    botao.click()
    pausar(1.2)


def obter_valor_id(driver, id_elemento: str) -> float:
    """Lê um valor em reais exibido no elemento (ex.: 'cart-subtotal', 'cart-total')."""
    return _valor_em_reais(obter_texto_id(driver, id_elemento))


def obter_aviso_do_carrinho(driver, tipo: str = "warning") -> str:
    """Mensagem exibida no topo do carrinho. Tipos: success, warning, error. Vazio se não houver."""
    return _texto_se_existir(driver, f"cart-{tipo}-alert")


def simular_expiracao_da_reserva(driver):
    """No carrinho, clica em 'Simular expiração da reserva' (ferramenta de demonstração)."""
    clicar_id(driver, "btn-simulate-expiration", espera=1.5)


def botao_de_compra_esta_habilitado(driver) -> bool:
    """No carrinho: diz se o botão 'Continuar para pagamento' pode ser usado."""
    ativos = _buscar_sem_espera(driver, By.ID, "btn-checkout")
    if ativos:
        destacar_elemento(driver, ativos[0], classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
        return True
    desabilitados = _buscar_sem_espera(driver, By.ID, "btn-checkout-disabled")
    if desabilitados:
        destacar_elemento(driver, desabilitados[0], classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
        return desabilitados[0].is_enabled()
    return False


def ir_para_o_pagamento(driver):
    """No carrinho, clica em 'Continuar para pagamento'."""
    clicar_id(driver, "btn-checkout", espera=1.5)


# ----------------------------- Pagamento (checkout) --------------------------

def _aguardar_recalculo(driver):
    """Aguarda o resumo do pedido terminar de recalcular."""
    time.sleep(0.4)
    inicio = time.time()
    while time.time() - inicio < 6:
        carregando = _buscar_sem_espera(driver, By.ID, "checkout-loader")
        if not carregando or "hidden" in (carregando[0].get_attribute("class") or ""):
            break
        time.sleep(0.1)
    pausar(0.8)


def obter_resumo_do_pagamento(driver) -> dict:
    """Resumo do pedido na tela de pagamento: {subtotal, frete, descontos, total_a_pagar, nos_cartoes, falta_distribuir}."""
    campos = {"subtotal": "summary-subtotal", "frete": "summary-freight", "descontos": "summary-discounts",
              "total_a_pagar": "summary-remainder", "nos_cartoes": "summary-cards", "falta_distribuir": "summary-balanceDue"}
    resumo = {nome: _valor_em_reais(driver.find_element(By.ID, id_campo).text) for nome, id_campo in campos.items()}
    destacar_elemento(driver, driver.find_element(By.ID, "summary-balanceDue"), classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(1.0)
    return resumo


def enderecos_de_entrega_no_pagamento(driver) -> list[dict]:
    """Endereços de entrega oferecidos no pagamento: lista de {id, texto, selecionado}."""
    enderecos = []
    for cartao in _buscar_sem_espera(driver, By.CSS_SELECTOR, "#address-list label.address-card"):
        opcao = cartao.find_element(By.CSS_SELECTOR, "input[name='addressId']")
        enderecos.append({"id": int(opcao.get_attribute("value")), "texto": cartao.text.strip(),
                          "selecionado": opcao.is_selected()})
    if enderecos:
        destacar_elemento(driver, driver.find_element(By.ID, "address-list"), classe_foco=CLASSE_FOCO_VALIDACAO)
        pausar(1.0)
    return enderecos


def selecionar_endereco_de_entrega(driver, texto_do_endereco: str):
    """No pagamento, escolhe o endereço de entrega que contém o texto (ex.: a identificação 'Trabalho')."""
    for cartao in driver.find_elements(By.CSS_SELECTOR, "#address-list label.address-card"):
        if texto_do_endereco in cartao.text:
            destacar_elemento(driver, cartao, classe_foco=CLASSE_FOCO_ACAO)
            opcao = cartao.find_element(By.CSS_SELECTOR, "input[name='addressId']")
            if not opcao.is_selected():
                driver.execute_script("arguments[0].click();", opcao)
            _aguardar_recalculo(driver)
            return
    raise AssertionError(f"Endereço de entrega '{texto_do_endereco}' não encontrado no pagamento.")


def cadastrar_endereco_no_pagamento(driver, endereco: dict, salvar_no_perfil: bool = True):
    """No pagamento, abre 'Cadastrar novo endereço', preenche e salva (por padrão, incorporando ao perfil)."""
    clicar_id(driver, "btn-toggle-address-form", espera=0.8)
    preencher_endereco(driver, "new-address", endereco)
    caixa = driver.find_element(By.CSS_SELECTOR, "#addrForm input[name='saveToProfile']")
    destacar_elemento(driver, caixa, classe_foco=CLASSE_FOCO_ACAO)
    if caixa.is_selected() != salvar_no_perfil:
        driver.execute_script("arguments[0].click();", caixa)
    pausar(0.6)
    clicar_id(driver, "btn-save-address", espera=1.5)


def cadastrar_cartao_no_pagamento(driver, cartao: dict, valor: float = None, salvar_no_perfil: bool = True):
    """
    No pagamento, abre 'Adicionar cartão', preenche {numero, bandeira, nome, codigo} e salva.
    O valor a pagar já vem preenchido com o que falta distribuir; informe 'valor' para trocar.
    """
    clicar_id(driver, "btn-toggle-card-form", espera=0.8)
    preencher_id(driver, "card-number", cartao["numero"])
    selecionar_texto_id(driver, "card-brand", cartao["bandeira"])
    preencher_id(driver, "card-printed-name", cartao["nome"])
    preencher_id(driver, "card-security-code", cartao["codigo"])
    if valor is not None:
        preencher_id(driver, "card-payment-value", f"{valor:.2f}")
    caixa = driver.find_element(By.CSS_SELECTOR, "#cardForm input[name='saveToProfile']")
    destacar_elemento(driver, caixa, classe_foco=CLASSE_FOCO_ACAO)
    if caixa.is_selected() != salvar_no_perfil:
        driver.execute_script("arguments[0].click();", caixa)
    pausar(0.6)
    clicar_id(driver, "btn-save-card", espera=1.5)


def cartoes_do_pagamento(driver) -> list[dict]:
    """Cartões oferecidos no pagamento, na ordem da tela: lista de {id, texto, valor}."""
    cartoes = []
    for campo in _buscar_sem_espera(driver, By.CSS_SELECTOR, "input[data-card-payment]"):
        caixa = campo.find_element(By.XPATH, "./ancestor::div[contains(@class, 'grid')][1]")
        cartoes.append({"id": int(campo.get_attribute("data-card-payment")),
                        "texto": caixa.text.split("\n")[0].strip(),
                        "valor": float(campo.get_attribute("value") or 0)})
    return cartoes


def informar_valor_no_cartao(driver, id_cartao: int, valor: float):
    """No pagamento, informa quanto pagar no cartão (0 retira o cartão do pagamento) e aguarda o resumo recalcular."""
    campo = driver.find_element(By.ID, f"paymentValue_{id_cartao}")
    destacar_elemento(driver, campo, classe_foco=CLASSE_FOCO_ACAO)
    pausar(0.5)
    driver.execute_script(
        "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
        campo, f"{valor:.2f}")
    _aguardar_recalculo(driver)


def pagar_restante_no_cartao(driver, id_cartao: int = None) -> float:
    """Coloca no cartão (o primeiro da tela, se não for informado) todo o valor que falta distribuir. Devolve o valor."""
    falta = float(driver.find_element(By.ID, "summary-balanceDue-raw").get_attribute("value") or 0)
    cartoes = cartoes_do_pagamento(driver)
    assert cartoes, "O cliente não tem cartão disponível no pagamento."
    alvo = id_cartao if id_cartao is not None else cartoes[0]["id"]
    ja_informado = next((c["valor"] for c in cartoes if c["id"] == alvo), 0)
    informar_valor_no_cartao(driver, alvo, ja_informado + falta)
    return ja_informado + falta


def obter_erro_do_cartao(driver, id_cartao: int) -> str:
    """Mensagem de erro exibida junto ao campo de valor do cartão. Vazio se não houver."""
    erros = _buscar_sem_espera(
        driver, By.XPATH,
        f"//input[@id='paymentValue_{id_cartao}']/ancestor::div[contains(@class, 'relative')][1]"
        "/following-sibling::p[contains(@class, 'field-error')]")
    if not erros:
        return ""
    destacar_elemento(driver, erros[0], classe_foco=CLASSE_FOCO_VALIDACAO)
    pausar(1.2)
    return erros[0].text.strip()


def obter_erro_geral_do_pagamento(driver) -> str:
    """Mensagem do aviso geral de erro do pagamento (recalculado sem recarregar a página). Vazio se não houver."""
    return _texto_se_existir(driver, "global-error-banner")


def cupons_promocionais_no_pagamento(driver) -> list[dict]:
    """Cupons promocionais oferecidos no pagamento: lista de {id, codigo, valor, selecionado}."""
    cupons = []
    for cartao in _buscar_sem_espera(driver, By.CSS_SELECTOR, "label.promo-card[id^='promotionalCouponId_']"):
        opcao = cartao.find_element(By.CSS_SELECTOR, "input[name='promotionalCouponId']")
        if not opcao.get_attribute("value"):
            continue
        cupons.append({"id": int(opcao.get_attribute("value")), "codigo": cartao.find_element(By.CSS_SELECTOR, "b.font-mono").text.strip(),
                       "valor": _valor_em_reais(cartao.text), "selecionado": opcao.is_selected()})
    return cupons


def selecionar_cupom_promocional(driver, codigo: str):
    """No pagamento, escolhe o cupom promocional pelo código (só um pode ficar marcado)."""
    for cartao in driver.find_elements(By.CSS_SELECTOR, "label.promo-card"):
        if codigo in cartao.text:
            destacar_elemento(driver, cartao, classe_foco=CLASSE_FOCO_ACAO)
            pausar(0.5)
            opcao = cartao.find_element(By.CSS_SELECTOR, "input[name='promotionalCouponId']")
            if not opcao.is_selected():
                driver.execute_script("arguments[0].click();", opcao)
            _aguardar_recalculo(driver)
            return
    raise AssertionError(f"Cupom promocional '{codigo}' não encontrado no pagamento.")


def cupons_de_troca_no_pagamento(driver) -> list[dict]:
    """Cupons de troca disponíveis no pagamento: lista de {id, codigo, valor, selecionado}."""
    cupons = []
    for cartao in _buscar_sem_espera(driver, By.CSS_SELECTOR, "label.exchange-card"):
        caixa = cartao.find_element(By.CSS_SELECTOR, "input[name='exchangeCouponIds']")
        cupons.append({"id": int(caixa.get_attribute("value")),
                       "codigo": cartao.find_element(By.CSS_SELECTOR, "b.font-mono").text.strip(),
                       "valor": _valor_em_reais(cartao.text.split("\n")[-1]), "selecionado": caixa.is_selected()})
    return cupons


def selecionar_cupom_de_troca(driver, codigo: str, marcado: bool = True):
    """No pagamento, marca (ou desmarca) o cupom de troca pelo código e aguarda o resumo recalcular."""
    for cartao in driver.find_elements(By.CSS_SELECTOR, "label.exchange-card"):
        if codigo in cartao.text:
            destacar_elemento(driver, cartao, classe_foco=CLASSE_FOCO_ACAO)
            pausar(0.5)
            caixa = cartao.find_element(By.CSS_SELECTOR, "input[name='exchangeCouponIds']")
            if caixa.is_selected() != marcado:
                driver.execute_script("arguments[0].click();", caixa)
            _aguardar_recalculo(driver)
            return
    raise AssertionError(f"Cupom de troca '{codigo}' não está disponível no pagamento.")


def escolher_resposta_da_operadora(driver, aprovar: bool = True):
    """Ferramenta de demonstração do pagamento: define se a operadora do cartão aprova ou reprova."""
    selecionar_id(driver, "simulateGatewayResult", "APPROVED" if aprovar else "REJECTED", espera=0.8)


def finalizar_compra(driver):
    """No pagamento, clica em 'Finalizar Compra'."""
    clicar_id(driver, "btn-finish-order", espera=2.0)


def obter_pedido_finalizado(driver) -> dict:
    """
    Tela exibida logo depois de finalizar a compra: {numero, status, titulo}.
    Devolve {} se a compra não foi registrada (a tela continua no pagamento).
    """
    if "/order/success" not in driver.current_url:
        return {}
    numero = int(driver.find_element(By.ID, "order-id").text.strip())
    titulo = driver.find_element(By.ID, "order-result-title").text.strip()
    status = obter_texto_id(driver, "order-status").strip().upper()
    pausar(1.2)
    return {"numero": numero, "status": status, "titulo": titulo}


# ----------------------------- Pedidos do cliente ----------------------------

def obter_status_do_pedido(driver, numero_pedido: int) -> str:
    """Em 'Meus pedidos': status do pedido, em maiúsculas. Vazio se o pedido não estiver na tela."""
    return _texto_se_existir(driver, f"order-status-{numero_pedido}").upper()


def texto_do_pedido(driver, numero_pedido: int) -> str:
    """Em 'Meus pedidos': todo o texto do cartão do pedido (itens, entrega, total, status dos itens)."""
    return _texto_se_existir(driver, f"order-card-{numero_pedido}")


def tentar_solicitar_troca_bloqueada(driver, numero_pedido: int):
    """Em 'Meus pedidos': clica em 'Solicitar troca' de um pedido que ainda não foi entregue."""
    clicar_id(driver, f"btn-exchange-blocked-{numero_pedido}", espera=1.5)


def pedido_permite_troca(driver, numero_pedido: int) -> bool:
    """Em 'Meus pedidos': diz se o pedido oferece o botão 'Trocar pedido inteiro' (só pedidos ENTREGUE)."""
    return elemento_existe(driver, f"btn-exchange-full-{numero_pedido}")


def solicitar_troca_do_pedido_inteiro(driver, numero_pedido: int):
    """Em 'Meus pedidos': clica em 'Trocar pedido inteiro'."""
    clicar_id(driver, f"btn-exchange-full-{numero_pedido}", espera=1.5)


def solicitar_troca_do_item(driver, numero_pedido: int, titulo_do_livro: str, quantidade: int = 1):
    """Em 'Meus pedidos': informa a quantidade e clica em 'Trocar este item' no livro indicado."""
    botao = driver.find_element(
        By.XPATH,
        f"//*[@id='order-card-{numero_pedido}']//li[contains(., \"{titulo_do_livro}\")]"
        "//button[starts-with(@id, 'btn-exchange-item-')]")
    id_item = botao.get_attribute("id").replace("btn-exchange-item-", "")
    preencher_id(driver, f"exchange-qty-{id_item}", str(quantidade), espera=0.6)
    clicar_id(driver, f"btn-exchange-item-{id_item}", espera=1.5)


def obter_mensagem_da_troca(driver, tipo: str = "success") -> str:
    """Em 'Meus pedidos': mensagem exibida depois de pedir uma troca. Tipos: success, error. Vazio se não houver."""
    return _texto_se_existir(driver, f"exchange-{tipo}-alert")


def obter_notificacao_de_troca_autorizada(driver) -> str:
    """Em 'Meus pedidos': texto do aviso 'Troca autorizada'. Vazio se não houver aviso."""
    return _texto_se_existir(driver, "exchange-authorized-notification")


def cupons_de_troca_do_cliente(driver) -> list[dict]:
    """Em 'Meus pedidos': cupons de troca do cliente, lista de {codigo, valor, disponivel}."""
    cupons = []
    for item in _buscar_sem_espera(driver, By.CSS_SELECTOR, "#customer-coupons-list li"):
        cupons.append({"codigo": item.find_element(By.CSS_SELECTOR, ".coupon-code").text.strip(),
                       "valor": _valor_em_reais(item.find_element(By.CSS_SELECTOR, ".coupon-value").text),
                       "disponivel": "DISPON" in item.text.upper()})
    return cupons


def destacar_cupom_do_cliente(driver, codigo: str) -> bool:
    """Em 'Meus pedidos': destaca o cupom com o código informado. Devolve False se ele não estiver na lista."""
    for item in _buscar_sem_espera(driver, By.CSS_SELECTOR, "#customer-coupons-list li"):
        if codigo in item.text:
            destacar_elemento(driver, item, classe_foco=CLASSE_FOCO_VALIDACAO)
            pausar(1.5)
            return True
    return False


# ----------------------------- Administrador: pedidos e trocas ---------------

def obter_status_do_pedido_no_admin(driver, numero_pedido: int) -> str:
    """Em 'Pedidos e trocas': status do pedido, em maiúsculas. Vazio se o pedido não estiver na tela."""
    return _texto_se_existir(driver, f"admin-order-status-{numero_pedido}").upper()


def texto_do_pedido_no_admin(driver, numero_pedido: int) -> str:
    """Em 'Pedidos e trocas': texto da linha do pedido (data, cliente, itens, total, status). Vazio se não estiver na tela."""
    return _texto_se_existir(driver, f"admin-order-row-{numero_pedido}")


def obter_mensagem_do_admin(driver, tipo: str = "success") -> str:
    """Em 'Pedidos e trocas': mensagem exibida depois de uma ação. Tipos: success, error. Vazio se não houver."""
    return _texto_se_existir(driver, f"admin-{tipo}-alert")


def despachar_pedido(driver, numero_pedido: int):
    """Em 'Pedidos e trocas': clica em 'Despachar' no pedido APROVADA (passa para EM TRANSPORTE)."""
    clicar_id(driver, f"btn-dispatch-{numero_pedido}", espera=1.5)


def confirmar_entrega_do_pedido(driver, numero_pedido: int):
    """Em 'Pedidos e trocas': clica em 'Confirmar Entrega' no pedido EM TRANSPORTE (passa para ENTREGUE)."""
    clicar_id(driver, f"btn-deliver-{numero_pedido}", espera=1.5)


def pedido_pode_ser_despachado(driver, numero_pedido: int) -> bool:
    """Em 'Pedidos e trocas': diz se o pedido oferece o botão 'Despachar'."""
    return elemento_existe(driver, f"btn-dispatch-{numero_pedido}")


def filtrar_trocas_em_troca(driver):
    """Em 'Pedidos e trocas': clica no filtro 'EM TROCA' das solicitações de troca."""
    clicar_id(driver, "filter-em-troca", espera=1.5)


def trocas_listadas_no_admin(driver) -> list[dict]:
    """Solicitações de troca visíveis: lista de {troca, pedido, cliente, itens, valor, status}, da mais nova para a mais antiga."""
    trocas = []
    for linha in _buscar_sem_espera(driver, By.CSS_SELECTOR, "tr[id^='admin-exchange-row-']"):
        celulas = [c.text.strip() for c in linha.find_elements(By.TAG_NAME, "td")]
        trocas.append({"troca": int(linha.get_attribute("id").replace("admin-exchange-row-", "")),
                       "pedido": int(celulas[1].replace("#", "")), "cliente": celulas[2],
                       "itens": celulas[3], "valor": _valor_em_reais(celulas[4]), "status": celulas[5].upper()})
    return trocas


def obter_troca_do_pedido(driver, numero_pedido: int) -> dict:
    """Solicitação de troca mais recente do pedido, com a linha destacada. Devolve {} se não estiver na tela."""
    for troca in trocas_listadas_no_admin(driver):
        if troca["pedido"] == numero_pedido:
            focar_id(driver, f"admin-exchange-row-{troca['troca']}", espera=1.2)
            return troca
    return {}


def autorizar_troca(driver, id_troca: int):
    """Em 'Pedidos e trocas': clica em 'Autorizar Troca' (passa para TROCA AUTORIZADA)."""
    clicar_id(driver, f"btn-authorize-exchange-{id_troca}", espera=1.5)


def confirmar_recebimento_da_troca(driver, id_troca: int, devolver_ao_estoque: bool = True):
    """Em 'Pedidos e trocas': marca 'Devolver ao estoque' e clica em 'Confirmar Recebimento' (passa para TROCADO)."""
    marcar_id(driver, f"return-stock-{id_troca}", devolver_ao_estoque, espera=0.8)
    clicar_id(driver, f"btn-confirm-receipt-{id_troca}", espera=1.5)


# ----------------------------- Preparações (dados do próprio cenário) --------

def comprar_no_cartao(driver, itens: list[tuple], aprovar: bool = True) -> dict:
    """
    Faz uma compra simples com o cliente em uso: esvazia o carrinho, adiciona os itens
    [(id_do_livro, quantidade), ...], paga tudo no primeiro cartão e finaliza.
    Devolve o pedido {numero, status, titulo}.
    """
    esvaziar_carrinho(driver)
    for id_livro, quantidade in itens:
        adicionar_livro_ao_carrinho(driver, id_livro, quantidade)
    ir_para_o_pagamento(driver)
    pagar_restante_no_cartao(driver)
    if not aprovar:
        escolher_resposta_da_operadora(driver, aprovar=False)
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, "A compra de preparação não foi registrada: " + (obter_mensagem(driver, "error") or "sem mensagem")
    return pedido


def entregar_pedido(driver, numero_pedido: int):
    """Como administrador, despacha o pedido e confirma a entrega (APROVADA -> EM TRANSPORTE -> ENTREGUE)."""
    abrir_pedidos_do_administrador(driver)
    despachar_pedido(driver, numero_pedido)
    confirmar_entrega_do_pedido(driver, numero_pedido)
    status = obter_status_do_pedido_no_admin(driver, numero_pedido)
    assert status == "ENTREGUE", f"O pedido #{numero_pedido} deveria estar ENTREGUE, mas está '{status}'"


def criar_pedido_entregue(driver, itens: list[tuple]) -> int:
    """Compra os itens com o cliente em uso e entrega o pedido pelo administrador. Devolve o número do pedido."""
    pedido = comprar_no_cartao(driver, itens)
    assert pedido["status"] == "APROVADA", f"A compra de preparação ficou '{pedido['status']}'"
    entregar_pedido(driver, pedido["numero"])
    return pedido["numero"]


def gerar_cupom_de_troca(driver, id_livro: int, quantidade: int = 1) -> dict:
    """
    Gera um cupom de troca para o cliente em uso pelo fluxo real do sistema: compra, entrega,
    troca do pedido inteiro, autorização e confirmação do recebimento. Devolve {codigo, valor}.
    """
    numero = criar_pedido_entregue(driver, [(id_livro, quantidade)])
    abrir_meus_pedidos(driver)
    solicitar_troca_do_pedido_inteiro(driver, numero)
    abrir_pedidos_do_administrador(driver)
    troca = obter_troca_do_pedido(driver, numero)
    assert troca, f"A troca do pedido #{numero} não apareceu para o administrador."
    autorizar_troca(driver, troca["troca"])
    confirmar_recebimento_da_troca(driver, troca["troca"])
    abrir_meus_pedidos(driver)
    cupons = [c for c in cupons_de_troca_do_cliente(driver) if c["codigo"].startswith(f"TROCA-{numero}-")]
    assert cupons, f"O cupom da troca do pedido #{numero} não foi emitido."
    return {"codigo": cupons[0]["codigo"], "valor": cupons[0]["valor"]}


def garantir_cupom_de_troca(driver, valor_minimo: float, id_livro: int, quantidade: int = 1,
                            valor_maximo: float = None, prefixo: str = "") -> dict:
    """
    Devolve um cupom de troca DISPONÍVEL do cliente em uso com valor entre o mínimo e o máximo
    (o de menor valor que servir) e código começando pelo prefixo ('TROCA-' = emitido em uma troca).
    Se não houver, gera um pelo fluxo real de troca do livro informado.
    """
    abrir_meus_pedidos(driver)
    servem = [c for c in cupons_de_troca_do_cliente(driver)
              if c["disponivel"] and c["codigo"].startswith(prefixo)
              and c["valor"] >= valor_minimo and (valor_maximo is None or c["valor"] <= valor_maximo)]
    if servem:
        cupom = min(servem, key=lambda c: c["valor"])
        destacar_cupom_do_cliente(driver, cupom["codigo"])
        return {"codigo": cupom["codigo"], "valor": cupom["valor"], "gerado_agora": False}
    cupom = gerar_cupom_de_troca(driver, id_livro, quantidade)
    cupom["gerado_agora"] = True
    return cupom
