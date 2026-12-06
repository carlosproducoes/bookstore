"""
ENTREGA 6 - CENÁRIO 13:
O cadastro do cliente mostra todas as transações (pedidos) que ele já realizou.
Requisitos: RF0025
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    abrir_detalhes_do_cliente,
    focar_id,
    obter_pedidos_do_cliente,
    criar_cliente_de_teste,
    texto_da_pagina,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CODIGO_CLIENTE = "CLI001"       # cliente da carga inicial, com pedidos
MINIMO_DE_PEDIDOS = 1
NOME_SEM_PEDIDOS = "Igor Teste Sem Pedidos"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 13: Consultar transações do cliente (RF0025)")
    passo(f"1. Abrindo os detalhes do cliente {CODIGO_CLIENTE}")
    abrir_detalhes_do_cliente(driver, CODIGO_CLIENTE)
    focar_id(driver, "sec-pedidos")

    passo("2. Validando a lista de pedidos do cliente: número, status e total")
    pedidos = obter_pedidos_do_cliente(driver)
    print(f"   -> {len(pedidos)} pedido(s). Primeiros: {pedidos[:3]}")
    assert len(pedidos) >= MINIMO_DE_PEDIDOS, "O cliente não tem pedidos listados"
    for pedido in pedidos:
        assert pedido["numero"].startswith("#") and pedido["status"] and pedido["total"].startswith("R$"), pedido

    passo("3. Validando um cliente novo, sem transações")
    cliente = criar_cliente_de_teste(driver, NOME_SEM_PEDIDOS)
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    focar_id(driver, "sec-pedidos")
    assert obter_pedidos_do_cliente(driver) == []

    concluir_cenario(f"Transações do cliente {CODIGO_CLIENTE} consultadas no cadastro.")


if __name__ == "__main__":
    executar_cenario(rodar)
