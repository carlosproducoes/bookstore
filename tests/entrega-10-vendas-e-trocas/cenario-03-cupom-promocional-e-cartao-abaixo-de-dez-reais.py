"""
ENTREGA 10 - CENÁRIO 03:
Compra com cupom promocional e cartão. O cupom cobre quase tudo e o cartão paga o restante,
que fica abaixo de R$ 10,00 (permitido só quando há cupom). Apenas um cupom promocional por compra.
Requisitos: RF0037, RN0033, RN0035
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
    selecionar_cupom_promocional,
    cupons_promocionais_no_pagamento,
    cartoes_do_pagamento,
    pagar_restante_no_cartao,
    obter_erro_do_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Cupons promocionais da carga: BEMVINDO10 (R$ 10), LIVRO20 (R$ 20), PROMO25 (R$ 25).
# ==============================================================================
CLIENTE_ID = 1            # CLI001 Carlos Silva
LIVRO_ID = 3              # Dom Casmurro (R$ 24,00 + frete SP R$ 10,00 = R$ 34,00)
OUTRO_CUPOM = "BEMVINDO10"  # marcado antes, para mostrar que só um cupom promocional vale
CUPOM = "PROMO25"         # desconto de R$ 25,00 -> sobra R$ 9,00 para o cartão
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 03: Cupom promocional + cartão com menos de R$ 10,00 (RF0037, RN0033, RN0035)")

    passo("1. Entrando como cliente e levando um livro para o pagamento")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    print(f"   -> Total da compra: {reais(total)}")

    passo(f"2. Marcando o cupom {OUTRO_CUPOM} e depois o {CUPOM}: só um cupom promocional vale por compra")
    selecionar_cupom_promocional(driver, OUTRO_CUPOM)
    selecionar_cupom_promocional(driver, CUPOM)
    cupons = cupons_promocionais_no_pagamento(driver)
    marcados = [c for c in cupons if c["selecionado"]]
    assert [c["codigo"] for c in marcados] == [CUPOM], f"Cupons marcados: {marcados}"
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Desconto {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])}")
    assert resumo["descontos"] == marcados[0]["valor"], "O desconto não é o de um único cupom promocional"
    assert resumo["total_a_pagar"] == total - marcados[0]["valor"]
    assert 0 < resumo["total_a_pagar"] < 10, "Ajuste o livro/cupom: o restante precisa ficar abaixo de R$ 10,00"

    passo(f"3. Pagando o restante ({reais(resumo['total_a_pagar'])}, menos de R$ 10,00) no cartão")
    cartao = cartoes_do_pagamento(driver)[0]["id"]
    pagar_restante_no_cartao(driver, cartao)
    erro_campo = obter_erro_do_cartao(driver, cartao)
    assert erro_campo == "", f"O valor abaixo de R$ 10,00 deveria ser aceito com cupom, mas a tela avisou: '{erro_campo}'"
    assert obter_resumo_do_pagamento(driver)["falta_distribuir"] == 0

    passo("4. Finalizando a compra")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} com status {pedido['status']}")
    assert pedido["status"] == "APROVADA"

    concluir_cenario(f"Pedido #{pedido['numero']}: cupom {CUPOM} + {reais(resumo['total_a_pagar'])} no cartão.")


if __name__ == "__main__":
    executar_cenario(rodar)
