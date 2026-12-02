"""
Motor base para os testes automatizados visuais (Selenium).
Fornece funções em português claro e aplica destaque visual (borda azul + rolagem suave)
em todos os elementos interagidos durante a apresentação.
"""
import os
import subprocess
import time
from pathlib import Path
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
    clicar_id(driver, f"{prefixo}{msg_id}", espera=1.2)
    return obter_ultima_resposta_chatbot(driver)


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

