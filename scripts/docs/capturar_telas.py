"""
Captura as telas usadas nos slides, em Chrome headless (Selenium).

Uso: python scripts/docs/capturar_telas.py <conjunto>      conjuntos: prototipo, clientes, sistema

Cada conjunto é uma lista de (arquivo de saída, endereço, ações antes da foto). As imagens
vão para docs/entregas/fontes/slides/img/ em 1440x810 (16:9, a proporção do slide).
O protótipo carrega Tailwind, jQuery, Chart.js e as capas por CDN: precisa de internet.
"""
import sys
import time
from pathlib import Path

from selenium import webdriver

RAIZ = Path(__file__).resolve().parents[2]
DESTINO = RAIZ / "docs" / "entregas" / "fontes" / "slides" / "img"
LARGURA, ALTURA = 1440, 810

PROTOTIPO = (RAIZ / "prototipo").as_uri() + "/"
SISTEMA = "http://localhost:8080"  # o sistema precisa estar no ar (make up)

# Ações: código JavaScript executado depois de a página carregar (abrir o chat, rolar etc.).
ABRIR_CHAT = "$('#chatBtn').click(); $('#msg').val('Quero uma ficção científica'); $('#send').click();"

ABRIR_ANALISE = "document.querySelector('canvas').scrollIntoView({block: 'center'});"
ABRIR_CHAT_DO_SISTEMA = "document.getElementById('chat-toggle-btn').click();"

CONJUNTOS = {
    "prototipo": [
        ("entrega-02-01-selecao-de-perfil.png", PROTOTIPO + "index.html", None),
        ("entrega-02-02-catalogo.png", PROTOTIPO + "cliente/home.html", None),
        ("entrega-02-03-chatbot.png", PROTOTIPO + "cliente/home.html", ABRIR_CHAT),
        ("entrega-02-04-carrinho.png", PROTOTIPO + "cliente/carrinho.html", None),
        ("entrega-02-05-checkout.png", PROTOTIPO + "cliente/pagamento.html", None),
        ("entrega-02-06-pedido-do-cliente.png", PROTOTIPO + "cliente/pedido-detalhes.html?id=PED1001", None),
        ("entrega-02-07-troca.png", PROTOTIPO + "cliente/troca.html?order=PED1001&book=L002", None),
        ("entrega-02-08-cupons.png", PROTOTIPO + "cliente/cupons.html", None),
        ("entrega-02-09-cadastro-de-cliente.png", PROTOTIPO + "admin/cadastrar-cliente.html", None),
        ("entrega-02-10-clientes.png", PROTOTIPO + "admin/clientes.html", None),
        ("entrega-02-11-detalhes-do-cliente.png", PROTOTIPO + "admin/cliente-detalhes.html?id=C001", None),
        ("entrega-02-12-pedido-adm.png", PROTOTIPO + "admin/pedido-detalhes.html?id=PED1002", None),
        ("entrega-02-13-trocas-adm.png", PROTOTIPO + "admin/trocas.html", None),
        ("entrega-02-14-dashboard.png", PROTOTIPO + "admin/dashboard.html", None),
    ],
    "sistema": [
        ("entrega-13-01-catalogo.png", SISTEMA + "/customer-home", None),
    ],
    "pedido": [
        ("entrega-08-01-pedidos-do-cliente.png", SISTEMA + "/orders?role=CUSTOMER", None),
    ],
    "vendas": [
        ("entrega-10-01-pedidos-e-trocas.png", SISTEMA + "/admin/orders?role=ADMIN", None),
    ],
    "analise": [
        ("entrega-11-01-analise-de-vendas.png",
         SISTEMA + "/admin/analytics/sales?role=ADMIN&startDate=2025-11-10&endDate=2026-03-15", ABRIR_ANALISE),
    ],
    "chat": [
        ("entrega-12-01-chat.png", SISTEMA + "/customer-home?role=CUSTOMER", ABRIR_CHAT_DO_SISTEMA),
    ],
    "clientes": [
        ("entrega-06-01-consulta-de-clientes.png", SISTEMA + "/admin/customers", None),
        ("entrega-06-02-cadastro-de-cliente.png", SISTEMA + "/admin/customers/new", None),
        ("entrega-06-03-detalhes-do-cliente.png", SISTEMA + "/admin/customers/CLI001", None),
        ("entrega-06-04-edicao-de-cliente.png", SISTEMA + "/admin/customers/CLI001/edit", None),
        ("entrega-06-05-enderecos.png", SISTEMA + "/admin/customers/CLI001/addresses", None),
        ("entrega-06-06-cartoes.png", SISTEMA + "/admin/customers/CLI001/cards", None),
    ],
}


def abrir_navegador():
    opcoes = webdriver.ChromeOptions()
    opcoes.add_argument("--headless=new")
    opcoes.add_argument(f"--window-size={LARGURA},{ALTURA}")
    opcoes.add_argument("--hide-scrollbars")
    opcoes.add_argument("--allow-file-access-from-files")
    navegador = webdriver.Chrome(options=opcoes)
    # garante a área útil exata, sem a moldura da janela
    navegador.execute_cdp_cmd("Emulation.setDeviceMetricsOverride", {
        "width": LARGURA, "height": ALTURA, "deviceScaleFactor": 2, "mobile": False})
    return navegador


def esperar_imagens(navegador, limite=10):
    """Espera as imagens da página terminarem de carregar (capas vindas da internet)."""
    fim = time.time() + limite
    while time.time() < fim:
        if navegador.execute_script("return Array.from(document.images).every(i => i.complete)"):
            return
        time.sleep(0.3)


def capturar(conjunto):
    DESTINO.mkdir(parents=True, exist_ok=True)
    navegador = abrir_navegador()
    try:
        for arquivo, endereco, acoes in CONJUNTOS[conjunto]:
            navegador.get(endereco)
            time.sleep(1.5)  # Tailwind por CDN aplica os estilos depois do carregamento
            if acoes:
                navegador.execute_script(acoes)
                time.sleep(2.5)
            esperar_imagens(navegador)
            navegador.save_screenshot(str(DESTINO / arquivo))
            print(f"✅ {(DESTINO / arquivo).relative_to(RAIZ)}")
    finally:
        navegador.quit()


if __name__ == "__main__":
    if len(sys.argv) != 2 or sys.argv[1] not in CONJUNTOS:
        sys.exit(__doc__)
    capturar(sys.argv[1])
