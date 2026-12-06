"""
ENTREGA 10 - CENÁRIO 01:
Compra aprovada com um cartão: o livro vai para o carrinho, o cliente paga o total (itens + frete)
em um cartão já cadastrado, a operadora aprova e o estoque recebe a baixa.
Requisitos: RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    reais,
    entrar_como_cliente,
    esvaziar_carrinho,
    adicionar_livro_ao_carrinho,
    obter_estoque_do_livro,
    abrir_carrinho,
    itens_do_carrinho,
    ir_para_o_pagamento,
    obter_resumo_do_pagamento,
    pagar_restante_no_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    obter_status_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1          # CLI001 Carlos Silva (tem dois cartões e endereço de entrega em SP)
LIVRO_ID = 1            # O Senhor dos Anéis: A Sociedade do Anel
QUANTIDADE = 1
STATUS_ESPERADO = "APROVADA"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 01: Compra aprovada com um cartão (RF0033, RF0036, RF0038, RN0038, RF0053)")

    passo("1. Entrando como cliente e esvaziando o carrinho")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)

    passo(f"2. Adicionando {QUANTIDADE} unidade(s) do livro {LIVRO_ID} ao carrinho")
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)
    print(f"   -> '{livro['titulo']}', {reais(livro['preco'])}, estoque antes: {livro['estoque']}")
    assert itens_do_carrinho(driver) == {LIVRO_ID: QUANTIDADE}, f"Carrinho: {itens_do_carrinho(driver)}"

    passo("3. Indo para o pagamento e conferindo o total (itens + frete)")
    ir_para_o_pagamento(driver)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Subtotal {reais(resumo['subtotal'])} + frete {reais(resumo['frete'])} = {reais(resumo['total_a_pagar'])}")
    assert resumo["subtotal"] == livro["preco"] * QUANTIDADE
    assert resumo["frete"] > 0, "O frete não foi calculado"
    assert resumo["total_a_pagar"] == resumo["subtotal"] + resumo["frete"]

    passo("4. Pagando o total em um único cartão já cadastrado")
    valor = pagar_restante_no_cartao(driver)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> {reais(valor)} no cartão; falta distribuir {reais(resumo['falta_distribuir'])}")
    assert resumo["falta_distribuir"] == 0

    passo("5. Finalizando a compra (a operadora aprova o pagamento)")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} com status {pedido['status']}")
    assert pedido["status"] == STATUS_ESPERADO, f"Esperava {STATUS_ESPERADO}, obteve '{pedido['status']}'"

    passo("6. Validando a baixa no estoque do livro vendido")
    estoque_depois = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque antes: {livro['estoque']} | depois: {estoque_depois}")
    assert estoque_depois == livro["estoque"] - QUANTIDADE, "O estoque não recebeu a baixa da venda"

    passo("7. Validando o pedido em 'Meus pedidos'")
    abrir_meus_pedidos(driver)
    status = obter_status_do_pedido(driver, pedido["numero"])
    assert status == STATUS_ESPERADO, f"Em 'Meus pedidos' o status é '{status}'"

    concluir_cenario(f"Pedido #{pedido['numero']} {STATUS_ESPERADO} com um cartão e estoque baixado.")


if __name__ == "__main__":
    executar_cenario(rodar)
