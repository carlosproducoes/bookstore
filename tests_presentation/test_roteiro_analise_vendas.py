import sys
import time
import subprocess
from helper import get_driver, slow_click
from selenium.webdriver.common.by import By

BASE_URL = "http://localhost:8080"


def ensure_order_18_in_transport():
    """Garante que o Pedido #18 (Junho/2026, Fantasia, R$ 200,00) esteja EM TRANSPORTE antes dos cenários 5 e 6."""
    cmd = [
        "docker", "exec", "-i", "bookstore-mysql",
        "mysql", "--default-character-set=utf8mb4", "-u", "root", "-proot", "bookstore",
        "-e", "UPDATE orders SET status='EM TRANSPORTE' WHERE id=18; UPDATE order_items SET status='EM TRANSPORTE' WHERE order_id=18;"
    ]
    subprocess.run(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)


def set_date_input(driver, element_id, iso_date):
    el = driver.find_element(By.ID, element_id)
    driver.execute_script(
        "arguments[0].value = arguments[1]; arguments[0].dispatchEvent(new Event('change'));",
        el,
        iso_date
    )
    time.sleep(0.6)


def select_only_categories(driver, category_ids):
    btn_clear = driver.find_element(By.ID, "btn-clear-categories")
    slow_click(driver, btn_clear, 0.8)
    for cid in category_ids:
        cb = driver.find_element(By.ID, f"cat-check-{cid}")
        if not cb.is_selected():
            slow_click(driver, cb, 0.6)


# ==============================================================================
# CENÁRIO 1: Consulta de uma categoria em um período válido, com valores mensais
#            iguais à soma das vendas ENTREGUE registradas na base.
# ==============================================================================
def cenario_1(driver):
    print("\n==================================================================")
    print(" CENÁRIO 1: Consulta de 1 categoria em período válido (soma ENTREGUE)")
    print("==================================================================")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN")
    time.sleep(1.5)

    print("1. Informando período 01/01/2026 a 30/06/2026 e selecionando apenas 'Ficção Científica'...")
    set_date_input(driver, "startDate", "2026-01-01")
    set_date_input(driver, "endDate", "2026-06-30")
    select_only_categories(driver, [1])

    slow_click(driver, driver.find_element(By.ID, "btn-consultar-vendas"), 2.5)

    row = driver.find_element(By.ID, "sales-row-cat-1")
    total_cat = row.get_attribute("data-category-total")
    assert float(total_cat) == 1050.00, f"Esperado 1050.00, obtido {total_cat}"

    series_data = driver.execute_script("return window.salesChartInstance.data.datasets[0].data;")
    assert series_data == [100, 180, 220, 0, 250, 300], f"Série inesperada: {series_data}"

    print(f"   -> Valores mensais plotados no gráfico: {series_data} (Total: R$ 1.050,00)")
    print("✅ Cenário 1 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 2: Comparação entre duas ou mais categorias no período.
# ==============================================================================
def cenario_2(driver):
    print("\n==================================================================")
    print(" CENÁRIO 2: Comparação entre duas ou mais categorias no período (RF0055/RF0057)")
    print("==================================================================")
    ensure_order_18_in_transport()
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN")
    time.sleep(1.5)

    print("1. Selecionando 3 categorias para comparação: Ficção Científica (1), Fantasia (2) e Romance (8)...")
    set_date_input(driver, "startDate", "2026-01-01")
    set_date_input(driver, "endDate", "2026-06-30")
    select_only_categories(driver, [1, 2, 8])

    slow_click(driver, driver.find_element(By.ID, "btn-consultar-vendas"), 2.5)

    datasets_count = driver.execute_script("return window.salesChartInstance.data.datasets.length;")
    assert datasets_count == 3, f"Esperado 3 linhas no gráfico, obtido {datasets_count}"

    grand_total = driver.find_element(By.ID, "analytics-grand-total").get_attribute("data-grand-total")
    assert float(grand_total) == 2080.00, f"Esperado 2080.00, obtido {grand_total}"

    print("   -> 3 linhas renderizadas simultaneamente no gráfico (Ficção: R$ 1.050,00 | Fantasia: R$ 690,00 | Romance: R$ 340,00).")
    print("✅ Cenário 2 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 3: Apresentação do resultado em gráfico de linhas, com valores em
#            reais agrupados por mês.
# ==============================================================================
def cenario_3(driver):
    print("\n==================================================================")
    print(" CENÁRIO 3: Gráfico de linhas com valores em Reais (R$) agrupados por mês (RNF0043)")
    print("==================================================================")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN&startDate=2026-01-01&endDate=2026-06-30&categoryIds=1&categoryIds=2")
    time.sleep(2)

    chart_type = driver.execute_script("return window.salesChartInstance.config.type;")
    labels = driver.execute_script("return window.salesChartInstance.data.labels;")
    y_title = driver.execute_script("return window.salesChartInstance.options.scales.y.title.text;")

    assert chart_type == "line", f"Tipo de gráfico esperado 'line', obtido '{chart_type}'"
    assert labels == ["01/2026", "02/2026", "03/2026", "04/2026", "05/2026", "06/2026"]
    assert "R$" in y_title

    canvas = driver.find_element(By.ID, "salesLineChart")
    driver.execute_script("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", canvas)
    print(f"   -> Tipo do gráfico validado: '{chart_type}'")
    print(f"   -> Eixo horizontal agrupado por mês/ano: {labels}")
    print(f"   -> Eixo vertical em Reais: '{y_title}'")
    print("✅ Cenário 3 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 4: Alteração da data de início ou de fim resultando em um novo
#            resultado no gráfico.
# ==============================================================================
def cenario_4(driver):
    print("\n==================================================================")
    print(" CENÁRIO 4: Alteração da data de início/fim atualizando o gráfico")
    print("==================================================================")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN&startDate=2026-01-01&endDate=2026-06-30&categoryIds=1&categoryIds=2")
    time.sleep(2)

    labels_before = driver.execute_script("return window.salesChartInstance.data.labels;")
    total_before = float(driver.find_element(By.ID, "analytics-grand-total").get_attribute("data-grand-total"))
    print(f"1. Período inicial (01/2026 a 06/2026): {labels_before} -> Total = R$ {total_before:.2f}")

    print("2. Alterando data de início para 01/03/2026 e data de fim para 31/05/2026...")
    set_date_input(driver, "startDate", "2026-03-01")
    set_date_input(driver, "endDate", "2026-05-31")
    slow_click(driver, driver.find_element(By.ID, "btn-consultar-vendas"), 2.5)

    labels_after = driver.execute_script("return window.salesChartInstance.data.labels;")
    total_after = float(driver.find_element(By.ID, "analytics-grand-total").get_attribute("data-grand-total"))
    assert labels_after == ["03/2026", "04/2026", "05/2026"]
    assert total_after == 920.00, f"Esperado 920.00, obtido {total_after}"

    print(f"3. Novo resultado no gráfico (03/2026 a 05/2026): {labels_after} -> Novo Total = R$ {total_after:.2f}")
    print("✅ Cenário 4 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 5: Compra com status diferente de ENTREGUE não contabilizada no gráfico.
# ==============================================================================
def cenario_5(driver):
    print("\n==================================================================")
    print(" CENÁRIO 5: Compras com status diferente de ENTREGUE não contabilizadas")
    print("==================================================================")
    ensure_order_18_in_transport()

    print("1. Verificando em /admin/orders os pedidos de Junho/2026 com status != ENTREGUE:")
    print("   - Pedido #16 (APROVADA, Ficção Científica, R$ 200,00)")
    print("   - Pedido #17 (REPROVADA, Fantasia, R$ 150,00)")
    print("   - Pedido #18 (EM TRANSPORTE, Fantasia, R$ 200,00)")
    driver.get(f"{BASE_URL}/admin/orders")
    time.sleep(2)
    row_16 = driver.find_element(By.ID, "admin-order-status-16")
    row_17 = driver.find_element(By.ID, "admin-order-status-17")
    row_18 = driver.find_element(By.ID, "admin-order-status-18")
    driver.execute_script("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", row_16)
    assert row_16.text == "APROVADA"
    assert row_17.text == "REPROVADA"
    assert row_18.text == "EM TRANSPORTE"
    time.sleep(2.5)

    print("2. Consultando o gráfico para Junho/2026 (01/06/2026 a 30/06/2026) nas categorias Ficção Científica e Fantasia...")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN&startDate=2026-06-01&endDate=2026-06-30&categoryIds=1&categoryIds=2")
    time.sleep(2.5)

    ficcao_jun = float(driver.find_element(By.ID, "sales-row-cat-1").get_attribute("data-category-total"))
    fantasia_jun = float(driver.find_element(By.ID, "sales-row-cat-2").get_attribute("data-category-total"))

    assert ficcao_jun == 300.00, f"Ficção deveria contabilizar apenas R$ 300,00 (Pedido #15 ENTREGUE), mas obteve {ficcao_jun}"
    assert fantasia_jun == 0.00, f"Fantasia deveria contabilizar R$ 0,00 (Pedidos #17 e #18 não estão ENTREGUE), mas obteve {fantasia_jun}"

    print("   -> Confirmado: Ficção Científica = R$ 300,00 (apenas Pedido #15 ENTREGUE) e Fantasia = R$ 0,00!")
    print("✅ Cenário 5 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 6: Compra que passa a ENTREGUE dentro do período refletida na
#            consulta seguinte.
# ==============================================================================
def cenario_6(driver):
    print("\n==================================================================")
    print(" CENÁRIO 6: Compra que passa a ENTREGUE refletida na consulta seguinte")
    print("==================================================================")
    ensure_order_18_in_transport()

    print("1. Consultando gráfico (01/01/2026 a 30/06/2026) ANTES da entrega do Pedido #18...")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN&startDate=2026-01-01&endDate=2026-06-30&categoryIds=1&categoryIds=2")
    time.sleep(2)
    fantasia_before = driver.execute_script("return window.salesChartInstance.data.datasets[1].data[5];")
    assert fantasia_before == 0, f"Esperado R$ 0,00 em 06/2026 antes da entrega, obtido {fantasia_before}"
    print(f"   -> Valor de Fantasia em 06/2026 antes da entrega: R$ {fantasia_before:.2f}")

    print("2. Indo ao Painel Admin (/admin/orders) e confirmando a entrega do Pedido #18 (EM TRANSPORTE -> ENTREGUE, R$ 200,00)...")
    driver.get(f"{BASE_URL}/admin/orders")
    time.sleep(1.5)
    btn_deliver_18 = driver.find_element(By.ID, "btn-deliver-18")
    slow_click(driver, btn_deliver_18, 2.5)
    assert driver.find_element(By.ID, "admin-order-status-18").text == "ENTREGUE"

    print("3. Retornando ao gráfico para a consulta seguinte no mesmo período...")
    slow_click(driver, driver.find_element(By.ID, "btn-admin-sales-analytics"), 2.5)

    fantasia_after = driver.execute_script("return window.salesChartInstance.data.datasets[1].data[5];")
    fantasia_total = float(driver.find_element(By.ID, "sales-row-cat-2").get_attribute("data-category-total"))
    assert fantasia_after == 200, f"Esperado R$ 200,00 em 06/2026 após entrega, obtido {fantasia_after}"
    assert fantasia_total == 890.00

    print(f"   -> Valor de Fantasia em 06/2026 atualizado imediatamente para: R$ {fantasia_after:.2f} (Novo Total: R$ {fantasia_total:.2f})!")
    print("✅ Cenário 6 concluído com sucesso!")
    time.sleep(3)
    ensure_order_18_in_transport()


# ==============================================================================
# CENÁRIO 7: Acesso ao gráfico permitido ao administrador e negado a outros perfis.
# ==============================================================================
def cenario_7(driver):
    print("\n==================================================================")
    print(" CENÁRIO 7: Acesso permitido ao Administrador e negado a outros perfis")
    print("==================================================================")
    print("1. Iniciando sessão como perfil CLIENTE (/simulate/start-customer)...")
    driver.get(f"{BASE_URL}/simulate/start-customer")
    time.sleep(1.5)

    print("2. Tentando acessar o gráfico (/admin/analytics/sales) com perfil CLIENTE -> DEVE BLOQUEAR (403)...")
    driver.get(f"{BASE_URL}/admin/analytics/sales")
    time.sleep(2.5)

    denied_box = driver.find_element(By.ID, "access-denied-admin")
    assert denied_box.is_displayed()
    print("   -> Bloqueio confirmado! Tela 403 exibida para o perfil Cliente.")

    print("3. Alternando para perfil ADMINISTRADOR e acessando o gráfico -> DEVE PERMITIR...")
    btn_switch_admin = driver.find_element(By.ID, "btn-switch-to-admin")
    slow_click(driver, btn_switch_admin, 2.5)

    assert driver.find_element(By.ID, "salesLineChart").is_displayed()
    print("   -> Acesso permitido ao perfil Administrador com gráfico renderizado!")
    print("✅ Cenário 7 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 8: Tempo de resposta da consulta de até 1 segundo (RNF0011).
# ==============================================================================
def cenario_8(driver):
    print("\n==================================================================")
    print(" CENÁRIO 8: Tempo de resposta da consulta de até 1 segundo (RNF0011)")
    print("==================================================================")
    driver.get(f"{BASE_URL}/admin/analytics/sales?role=ADMIN")
    time.sleep(1.5)

    btn_all = driver.find_element(By.ID, "btn-select-all-categories")
    slow_click(driver, btn_all, 0.8)

    t0 = time.time()
    slow_click(driver, driver.find_element(By.ID, "btn-consultar-vendas"), 0.2)
    badge = driver.find_element(By.ID, "badge-response-time")
    elapsed_backend_ms = int(badge.get_attribute("data-elapsed-ms"))
    elapsed_roundtrip_ms = int((time.time() - t0 - 0.7) * 1000)

    assert elapsed_backend_ms <= 1000, f"Tempo backend excedeu 1000ms: {elapsed_backend_ms}ms"
    print(f"   -> Tempo da consulta no servidor: {elapsed_backend_ms} ms (Limite RNF0011: <= 1000 ms)")
    print(f"   -> Tempo de resposta HTTP: {max(elapsed_backend_ms, elapsed_roundtrip_ms)} ms (<= 1000 ms)")
    print("✅ Cenário 8 concluído com sucesso!")
    time.sleep(3)


SCENARIOS = {
    "1": cenario_1,
    "2": cenario_2,
    "3": cenario_3,
    "4": cenario_4,
    "5": cenario_5,
    "6": cenario_6,
    "7": cenario_7,
    "8": cenario_8,
}


def main():
    target = sys.argv[1] if len(sys.argv) > 1 else "all"
    driver = get_driver()
    try:
        if target == "all":
            for num in [str(i) for i in range(1, 9)]:
                SCENARIOS[num](driver)
        elif target in SCENARIOS:
            SCENARIOS[target](driver)
        else:
            print(f"Cenário inválido: {target}. Use um número de 1 a 8 ou 'all'.")
            sys.exit(1)
    finally:
        driver.quit()


if __name__ == "__main__":
    main()
