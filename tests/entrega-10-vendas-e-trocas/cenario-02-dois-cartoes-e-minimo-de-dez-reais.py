"""
ENTREGA 10 - CENÁRIO 02:
Compra paga com dois cartões. A tentativa de pagar menos de R$ 10,00 em um deles é bloqueada;
com pelo menos R$ 10,00 em cada cartão a compra é aprovada.
Requisitos: RF0036, RN0034, RN0038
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
    ir_para_o_pagamento,
    obter_resumo_do_pagamento,
    cartoes_do_pagamento,
    informar_valor_no_cartao,
    obter_erro_do_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1               # CLI001 Carlos Silva (tem dois cartões cadastrados)
LIVRO_ID = 2                 # 1984
VALOR_ABAIXO_DO_MINIMO = 5.00   # tentativa bloqueada no 1º cartão
VALOR_NO_PRIMEIRO_CARTAO = 10.00  # valor aceito no 1º cartão (o 2º recebe o restante)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 02: Dois cartões e bloqueio de valor abaixo de R$ 10,00 (RF0036, RN0034)")

    passo("1. Entrando como cliente e levando um livro para o pagamento")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    cartoes = cartoes_do_pagamento(driver)
    print(f"   -> Total a pagar: {reais(total)} | cartões: {[c['texto'] for c in cartoes]}")
    assert len(cartoes) >= 2, "O cliente precisa ter dois cartões cadastrados"
    cartao_1, cartao_2 = cartoes[0]["id"], cartoes[1]["id"]

    passo(f"2. Tentando pagar {reais(VALOR_ABAIXO_DO_MINIMO)} no 1º cartão e {reais(total - VALOR_ABAIXO_DO_MINIMO)} no 2º")
    informar_valor_no_cartao(driver, cartao_1, VALOR_ABAIXO_DO_MINIMO)
    informar_valor_no_cartao(driver, cartao_2, total - VALOR_ABAIXO_DO_MINIMO)
    erro_campo = obter_erro_do_cartao(driver, cartao_1)
    print(f"   -> Aviso junto ao cartão: {erro_campo}")
    assert "mínimo R$ 10,00" in erro_campo, f"Esperava aviso de valor mínimo, obteve: '{erro_campo}'"

    passo("3. Clicando em 'Finalizar Compra': a compra deve ser bloqueada")
    finalizar_compra(driver)
    assert not obter_pedido_finalizado(driver), "A compra foi registrada com menos de R$ 10,00 em um cartão!"
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro.splitlines()[-1] if erro else ''}")
    assert "R$ 10,00" in erro, f"Esperava erro de valor mínimo por cartão, obteve: '{erro}'"

    passo(f"4. Corrigindo: {reais(VALOR_NO_PRIMEIRO_CARTAO)} no 1º cartão e {reais(total - VALOR_NO_PRIMEIRO_CARTAO)} no 2º")
    informar_valor_no_cartao(driver, cartao_1, VALOR_NO_PRIMEIRO_CARTAO)
    informar_valor_no_cartao(driver, cartao_2, total - VALOR_NO_PRIMEIRO_CARTAO)
    assert obter_erro_do_cartao(driver, cartao_1) == "" and obter_erro_do_cartao(driver, cartao_2) == ""
    resumo = obter_resumo_do_pagamento(driver)
    assert resumo["falta_distribuir"] == 0 and resumo["nos_cartoes"] == total

    passo("5. Finalizando a compra com os dois cartões")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} com status {pedido['status']}")
    assert pedido["status"] == "APROVADA"

    concluir_cenario(f"Pedido #{pedido['numero']} pago com dois cartões; valor abaixo de R$ 10,00 foi bloqueado.")


if __name__ == "__main__":
    executar_cenario(rodar)
