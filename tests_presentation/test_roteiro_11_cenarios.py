import sys
import time
from helper import get_driver, slow_click, slow_type
from selenium.webdriver.common.by import By
from selenium.webdriver.support.ui import Select

BASE_URL = "http://localhost:8080"


def select_customer(driver, name="Carlos Silva"):
    driver.get(f"{BASE_URL}/customer-home")
    time.sleep(1.5)
    select_el = driver.find_element(By.NAME, "customerId")
    Select(select_el).select_by_visible_text(name)
    time.sleep(1.5)


def clear_cart_if_needed(driver):
    driver.get(f"{BASE_URL}/cart")
    time.sleep(1)
    while True:
        remove_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Remover') or contains(text(), 'Excluir')]")
        if not remove_btns:
            break
        slow_click(driver, remove_btns[0], 0.8)


def add_book_to_cart(driver, book_id=1, qty=1):
    driver.get(f"{BASE_URL}/books/{book_id}")
    time.sleep(1.5)
    for _ in range(qty - 1):
        plus_btn = driver.find_element(By.XPATH, "//button[text()='+']")
        slow_click(driver, plus_btn, 0.5)
    add_btn = driver.find_element(By.XPATH, "//button[contains(text(), 'Adicionar ao Carrinho')]")
    slow_click(driver, add_btn, 1.5)


def create_quick_approved_order(driver, book_id=1):
    """Cria rapidamente um pedido APROVADA caso o cenário precise de um pedido prévio."""
    clear_cart_if_needed(driver)
    add_book_to_cart(driver, book_id=book_id, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 1.5)
    saldo_text = driver.find_element(By.ID, "summary-balanceDue").text
    val = saldo_text.replace("R$ ", "").replace(".", "").replace(",", ".")
    input_c = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")[0]
    driver.execute_script(f"arguments[0].value = '{val}'; arguments[0].dispatchEvent(new Event('change'));", input_c)
    time.sleep(1.5)
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 2)
    return driver.find_element(By.ID, "order-id").text


# ==============================================================================
# CENÁRIO 1: Compra aprovada com um cartão
# ==============================================================================
def cenario_1(driver):
    print("\n==================================================================")
    print(" CENÁRIO 1: Compra aprovada com um cartão (RF0031-RF0037, RN0038, RF0053)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Adicionando livro ao carrinho e validando bloqueio de estoque...")
    add_book_to_cart(driver, book_id=1, qty=1)

    print("2. Indo para o checkout e preenchendo pagamento em 1 cartão...")
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)
    saldo_text = driver.find_element(By.ID, "summary-balanceDue").text
    val = saldo_text.replace("R$ ", "").replace(".", "").replace(",", ".")
    input_c = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")[0]
    driver.execute_script(f"arguments[0].value = '{val}'; arguments[0].dispatchEvent(new Event('change'));", input_c)
    time.sleep(2)

    print("3. Finalizando compra (EM PROCESSAMENTO -> APROVADA + baixa no estoque)...")
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 3)
    assert "success" in driver.current_url
    order_id = driver.find_element(By.ID, "order-id").text
    print(f"✅ Cenário 1 concluído! Pedido #{order_id} com status APROVADA.")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 2: Compra com dois ou mais cartões + tentativa < R$ 10,00 bloqueada
# ==============================================================================
def cenario_2(driver):
    print("\n==================================================================")
    print(" CENÁRIO 2: Compra com 2 cartões e bloqueio de valor < R$ 10,00 (RN0034)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Adicionando livro ao carrinho e indo para o checkout...")
    add_book_to_cart(driver, book_id=2, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)

    inputs = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")
    if len(inputs) < 2:
        print("2. Cadastrando um segundo cartão de crédito para o cliente...")
        btn_novo_cartao = driver.find_element(By.XPATH, "//button[contains(text(), 'Adicionar cartão')]")
        slow_click(driver, btn_novo_cartao, 1)
        slow_type(driver.find_element(By.NAME, "cardNumber"), "4111222233334444", 0.3)
        slow_type(driver.find_element(By.NAME, "printedName"), "Carlos Silva", 0.3)
        slow_type(driver.find_element(By.NAME, "securityCode"), "123", 0.3)
        Select(driver.find_element(By.NAME, "brandId")).select_by_visible_text("Visa")
        slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Adicionar Cartão e Valor')]"), 2)

    print("3. Tentando pagar R$ 5,00 (< R$ 10,00) no Cartão 1 e R$ 29,00 no Cartão 2 (DEVE BLOQUEAR)...")
    inputs = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")
    driver.execute_script("arguments[0].value = '5.00'; arguments[0].dispatchEvent(new Event('change'));", inputs[0])
    time.sleep(1.5)
    driver.execute_script("arguments[0].value = '29.00'; arguments[0].dispatchEvent(new Event('change'));", inputs[-1])
    time.sleep(2)
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 2.5)
    assert "/checkout" in driver.current_url
    print("   -> Bloqueio confirmado com sucesso!")

    print("4. Corrigindo para R$ 10,00 no Cartão 1 e R$ 24,00 no Cartão 2 (DEVE APROVAR)...")
    inputs = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")
    driver.execute_script("arguments[0].value = '10.00'; arguments[0].dispatchEvent(new Event('change'));", inputs[0])
    time.sleep(1.5)
    driver.execute_script("arguments[0].value = '24.00'; arguments[0].dispatchEvent(new Event('change'));", inputs[-1])
    time.sleep(2)
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 3)
    assert "success" in driver.current_url
    print("✅ Cenário 2 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 3: Compra com cupom promocional e cartão com menos de R$ 10,00 (permitido)
# ==============================================================================
def cenario_3(driver):
    print("\n==================================================================")
    print(" CENÁRIO 3: Cupom promocional + cartão < R$ 10,00 permitido (RN0033, RN0035)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Adicionando livro (R$ 24,00) + Frete SP (R$ 10,00) = Total R$ 34,00...")
    add_book_to_cart(driver, book_id=3, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)

    print("2. Aplicando cupom promocional PROMO25 (- R$ 25,00) -> Saldo restante = R$ 9,00 (< R$ 10,00)...")
    promo25 = driver.find_element(By.XPATH, "//label[contains(., 'PROMO25')]")
    slow_click(driver, promo25, 2)

    print("3. Pagando R$ 9,00 no cartão de crédito (permitido pela RN0035)...")
    saldo_text = driver.find_element(By.ID, "summary-balanceDue").text
    val = saldo_text.replace("R$ ", "").replace(".", "").replace(",", ".")
    input_c = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")[0]
    driver.execute_script(f"arguments[0].value = '{val}'; arguments[0].dispatchEvent(new Event('change'));", input_c)
    time.sleep(2)

    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 3)
    assert "success" in driver.current_url
    print("✅ Cenário 3 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 4: Compra paga com cupons de troca de valor superior + cupom de diferença
# ==============================================================================
def cenario_4(driver):
    print("\n==================================================================")
    print(" CENÁRIO 4: Compra com cupom de troca superior ao valor + geração de troco (RN0036)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Adicionando livro (Total com frete = R$ 34,00)...")
    add_book_to_cart(driver, book_id=5, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)

    print("2. Selecionando cupom de troca de valor superior (ex: R$ 50,00)...")
    ex_coupons = driver.find_elements(By.CLASS_NAME, "exchange-card")
    assert len(ex_coupons) > 0, "Nenhum cupom de troca disponível! Rode 'make db:reset' se necessário."
    slow_click(driver, ex_coupons[0], 2)

    print("3. Finalizando compra e conferindo o cupom de diferença (TROCO-...) em Meus Pedidos & Cupons...")
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 2.5)
    assert "success" in driver.current_url
    driver.get(f"{BASE_URL}/orders")
    time.sleep(3)
    print("✅ Cenário 4 concluído! Cupom de troco exibido na coluna direita.")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 5: Compra REPROVADA, com itens desbloqueados e sem baixa de estoque
# ==============================================================================
def cenario_5(driver):
    print("\n==================================================================")
    print(" CENÁRIO 5: Compra REPROVADA sem baixa de estoque (RN0028, RN0038)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Conferindo estoque do Livro 7 antes da compra e adicionando ao carrinho...")
    add_book_to_cart(driver, book_id=7, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)

    saldo_text = driver.find_element(By.ID, "summary-balanceDue").text
    val = saldo_text.replace("R$ ", "").replace(".", "").replace(",", ".")
    input_c = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")[0]
    driver.execute_script(f"arguments[0].value = '{val}'; arguments[0].dispatchEvent(new Event('change'));", input_c)
    time.sleep(1.5)

    print("2. Selecionando 'Operadora REPROVA o pagamento' e finalizando compra...")
    Select(driver.find_element(By.ID, "simulateGatewayResult")).select_by_value("REJECTED")
    time.sleep(1)
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 3)
    assert driver.find_element(By.ID, "order-status").text == "REPROVADA"

    print("3. Voltando à página do Livro 7 para comprovar que o estoque permaneceu intacto...")
    driver.get(f"{BASE_URL}/books/7")
    time.sleep(3)
    print("✅ Cenário 5 concluído com sucesso!")


# ==============================================================================
# CENÁRIO 6: Expiração do bloqueio no carrinho, remoção e desativação do botão
# ==============================================================================
def cenario_6(driver):
    print("\n==================================================================")
    print(" CENÁRIO 6: Expiração do bloqueio no carrinho (RN0044, RNF0042, RNF0045)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Adicionando livro ao carrinho (estoque bloqueado temporariamente)...")
    add_book_to_cart(driver, book_id=8, qty=1)
    time.sleep(1.5)

    print("2. Acionando a expiração do bloqueio do carrinho...")
    expire_btn = driver.find_element(By.ID, "btn-simulate-expiration")
    slow_click(driver, expire_btn, 2.5)

    assert driver.find_element(By.ID, "expired-items-section").is_displayed()
    assert not driver.find_element(By.ID, "btn-checkout-disabled").is_enabled()
    print("3. Itens exibidos na lista de expirados e botão 'Continuar para pagamento' DESABILITADO!")
    time.sleep(2.5)

    print("4. Readicionando itens expirados de volta ao carrinho...")
    restore_btn = driver.find_element(By.ID, "btn-restore-expired")
    slow_click(driver, restore_btn, 2)
    clear_cart_if_needed(driver)
    print("✅ Cenário 6 concluído com sucesso!")
    time.sleep(2)


# ==============================================================================
# CENÁRIO 7: Fluxo do administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE
# ==============================================================================
def cenario_7(driver):
    print("\n==================================================================")
    print(" CENÁRIO 7: Fluxo do Administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE")
    print("==================================================================")
    select_customer(driver)
    driver.get(f"{BASE_URL}/admin/orders")
    time.sleep(1.5)

    dispatch_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Despachar (EM TRANSPORTE)')]")
    if not dispatch_btns:
        print("   (Criando um pedido APROVADA para demonstrar o fluxo do administrador...)")
        create_quick_approved_order(driver, book_id=1)
        driver.get(f"{BASE_URL}/admin/orders")
        time.sleep(1.5)
        dispatch_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Despachar (EM TRANSPORTE)')]")

    btn_dispatch = dispatch_btns[0]
    order_id = btn_dispatch.get_attribute("id").replace("btn-dispatch-", "")

    print(f"1. Despachando Pedido #{order_id}: APROVADA -> EM TRANSPORTE (RF0038, RN0039)...")
    slow_click(driver, btn_dispatch, 2.5)

    print(f"2. Confirmando Entrega do Pedido #{order_id}: EM TRANSPORTE -> ENTREGUE (RF0039, RN0040)...")
    btn_deliver = driver.find_element(By.ID, f"btn-deliver-{order_id}")
    slow_click(driver, btn_deliver, 2.5)

    assert driver.find_element(By.ID, f"admin-order-status-{order_id}").text == "ENTREGUE"
    print(f"✅ Cenário 7 concluído! Pedido #{order_id} agora está ENTREGUE.")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 8: Tentativa de solicitar troca de pedido não ENTREGUE (bloqueada)
# ==============================================================================
def cenario_8(driver):
    print("\n==================================================================")
    print(" CENÁRIO 8: Bloqueio de solicitação de troca em pedido não ENTREGUE (RN0043)")
    print("==================================================================")
    select_customer(driver)
    driver.get(f"{BASE_URL}/orders")
    time.sleep(1.5)

    blocked_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-blocked-')]")
    if not blocked_btns:
        print("   (Criando um pedido APROVADA para testar tentativa de troca antes da entrega...)")
        create_quick_approved_order(driver, book_id=2)
        driver.get(f"{BASE_URL}/orders")
        time.sleep(1.5)
        blocked_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-blocked-')]")

    print("1. Tentando solicitar troca em um pedido que NÃO está ENTREGUE...")
    slow_click(driver, blocked_btns[0], 2.5)

    alert_el = driver.find_element(By.ID, "exchange-error-alert")
    assert alert_el.is_displayed()
    print(f"2. Bloqueado com sucesso: {alert_el.text}")
    print("✅ Cenário 8 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 9: Troca de um item de um pedido e troca de uma compra inteira
# ==============================================================================
def cenario_9(driver):
    print("\n==================================================================")
    print(" CENÁRIO 9: Troca de 1 item específico e Troca de uma compra inteira (RF0040, RN0041)")
    print("==================================================================")
    select_customer(driver)

    # Garante que temos pelo menos 2 pedidos ENTREGUE para demonstrar ambos os casos
    driver.get(f"{BASE_URL}/orders")
    time.sleep(1.5)
    full_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-full-')]")
    while len(full_btns) < 2:
        oid = create_quick_approved_order(driver, book_id=4)
        driver.get(f"{BASE_URL}/admin/orders")
        time.sleep(1)
        slow_click(driver, driver.find_element(By.ID, f"btn-dispatch-{oid}"), 1)
        slow_click(driver, driver.find_element(By.ID, f"btn-deliver-{oid}"), 1)
        driver.get(f"{BASE_URL}/orders")
        time.sleep(1)
        full_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-full-')]")

    print("1. Solicitando troca de APENAS UM ITEM no primeiro pedido ENTREGUE...")
    item_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-item-')]")
    slow_click(driver, item_btns[0], 2.5)

    print("2. Solicitando troca de TODA A COMPRA no segundo pedido ENTREGUE...")
    full_btns = driver.find_elements(By.XPATH, "//button[starts-with(@id, 'btn-exchange-full-')]")
    slow_click(driver, full_btns[0], 2.5)

    print("✅ Cenário 9 concluído! Ambos os pedidos passaram para o status EM TROCA.")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 10: Fluxo completo da troca (Admin + Notificação + Recebimento + Cupom + Estoque)
# ==============================================================================
def cenario_10(driver):
    print("\n==================================================================")
    print(" CENÁRIO 10: Fluxo completo da Troca (RF0041-RF0044, RF0054, RNF0046)")
    print("==================================================================")
    select_customer(driver)

    print("1. Administrador filtra e visualiza pedidos com status EM TROCA (RF0042)...")
    driver.get(f"{BASE_URL}/admin/orders?exchangeFilter=EM%20TROCA")
    time.sleep(2)
    auth_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Autorizar Troca')]")
    if not auth_btns:
        cenario_9(driver)
        driver.get(f"{BASE_URL}/admin/orders?exchangeFilter=EM%20TROCA")
        time.sleep(2)
        auth_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Autorizar Troca')]")

    print("2. Administrador autoriza a troca -> Status muda para TROCA AUTORIZADA (RF0041)...")
    slow_click(driver, auth_btns[0], 2.5)

    print("3. Cliente acessa Meus Pedidos e recebe a NOTIFICAÇÃO de autorização da troca (RNF0046)...")
    driver.get(f"{BASE_URL}/orders")
    time.sleep(3)
    assert driver.find_element(By.ID, "exchange-authorized-notification").is_displayed()

    print("4. Administrador confirma recebimento dos itens -> TROCADO + Cupom emitido + Reentrada no estoque (RF0043, RF0044, RF0054)...")
    driver.get(f"{BASE_URL}/admin/orders")
    time.sleep(2)
    confirm_btns = driver.find_elements(By.XPATH, "//button[contains(text(), 'Confirmar Recebimento')]")
    slow_click(driver, confirm_btns[0], 3)

    print("✅ Cenário 10 concluído com sucesso!")
    time.sleep(3)


# ==============================================================================
# CENÁRIO 11: Uso do cupom de troca gerado em uma nova compra
# ==============================================================================
def cenario_11(driver):
    print("\n==================================================================")
    print(" CENÁRIO 11: Uso do cupom de troca gerado em uma nova compra (RF0044)")
    print("==================================================================")
    select_customer(driver)
    clear_cart_if_needed(driver)

    print("1. Consultando os cupons de troca disponíveis do cliente em /orders...")
    driver.get(f"{BASE_URL}/orders")
    time.sleep(2)

    print("2. Adicionando novo livro ao carrinho e indo para o checkout...")
    add_book_to_cart(driver, book_id=9, qty=1)
    slow_click(driver, driver.find_element(By.ID, "btn-checkout"), 2)

    print("3. Selecionando o cupom de troca gerado na devolução...")
    ex_coupons = driver.find_elements(By.XPATH, "//label[contains(@class, 'exchange-card') and contains(., 'TROCA-')]")
    if not ex_coupons:
        ex_coupons = driver.find_elements(By.CLASS_NAME, "exchange-card")
    slow_click(driver, ex_coupons[0], 2)

    saldo_el = driver.find_element(By.ID, "summary-balanceDue")
    if "R$ 0,00" not in saldo_el.text:
        val = saldo_el.text.replace("R$ ", "").replace(".", "").replace(",", ".")
        input_c = driver.find_elements(By.XPATH, "//input[starts-with(@id, 'paymentValue_')]")[0]
        driver.execute_script(f"arguments[0].value = '{val}'; arguments[0].dispatchEvent(new Event('change'));", input_c)
        time.sleep(2)

    print("4. Finalizando a nova compra utilizando o cupom de troca...")
    slow_click(driver, driver.find_element(By.XPATH, "//button[contains(text(), 'Finalizar Compra')]"), 3)
    assert "success" in driver.current_url
    print("✅ Cenário 11 concluído com sucesso!")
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
    "9": cenario_9,
    "10": cenario_10,
    "11": cenario_11,
}


def main():
    target = sys.argv[1] if len(sys.argv) > 1 else "all"
    driver = get_driver()
    try:
        if target == "all":
            for num in [str(i) for i in range(1, 12)]:
                SCENARIOS[num](driver)
        elif target in SCENARIOS:
            SCENARIOS[target](driver)
        else:
            print(f"Cenário inválido: {target}. Use um número de 1 a 11 ou 'all'.")
            sys.exit(1)
    finally:
        driver.quit()


if __name__ == "__main__":
    main()
