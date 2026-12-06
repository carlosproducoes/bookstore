"""
ENTREGA 8 - CENÁRIO 05:
Pagamento com cartão de crédito e cupom. Sem cupom, R$ 9,00 em um cartão é recusado; com o cupom
promocional cobrindo o máximo possível, os mesmos R$ 9,00 restantes são aceitos no cartão.
Requisitos: RF0037, RN0033, RN0034, RN0035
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
    selecionar_cupom_promocional,
    cupons_promocionais_no_pagamento,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Cupons promocionais da carga: BEMVINDO10 (R$ 10), LIVRO20 (R$ 20), PROMO25 (R$ 25).
# ==============================================================================
CLIENTE_ID = 1          # CLI001 Carlos Silva (tem dois cartões cadastrados)
LIVRO_ID = 3            # Dom Casmurro (R$ 24,00 + frete SP R$ 10,00 = R$ 34,00)
CUPOM = "PROMO25"       # desconto de R$ 25,00 -> sobra R$ 9,00 para o cartão
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 05: Cartão + cupom com menos de R$ 10,00 no cartão (RF0037, RN0033, RN0035)")

    passo("1. Entrando como cliente e levando um livro para o pagamento")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    cupom = [c for c in cupons_promocionais_no_pagamento(driver) if c["codigo"] == CUPOM]
    assert cupom, f"O cupom promocional {CUPOM} não está disponível"
    restante = total - cupom[0]["valor"]
    print(f"   -> Total {reais(total)} | cupom {CUPOM} de {reais(cupom[0]['valor'])} | restante {reais(restante)}")
    assert 0 < restante < 10, "Ajuste o livro/cupom: o restante precisa ficar abaixo de R$ 10,00"
    cartoes = cartoes_do_pagamento(driver)
    assert len(cartoes) >= 2, "O cliente precisa ter dois cartões cadastrados"
    cartao_1, cartao_2 = cartoes[0]["id"], cartoes[1]["id"]

    passo(f"2. Sem cupom: {reais(restante)} no 1º cartão e {reais(total - restante)} no 2º é recusado")
    informar_valor_no_cartao(driver, cartao_1, restante)
    informar_valor_no_cartao(driver, cartao_2, total - restante)
    erro_campo = obter_erro_do_cartao(driver, cartao_1)
    print(f"   -> Aviso junto ao 1º cartão: {erro_campo}")
    assert "mínimo R$ 10,00" in erro_campo, f"Esperava aviso de valor mínimo, obteve: '{erro_campo}'"

    passo(f"3. Trocando o 2º cartão pelo cupom promocional {CUPOM}")
    informar_valor_no_cartao(driver, cartao_2, 0)
    selecionar_cupom_promocional(driver, CUPOM)
    marcados = [c["codigo"] for c in cupons_promocionais_no_pagamento(driver) if c["selecionado"]]
    assert marcados == [CUPOM], f"Só um cupom promocional pode valer por compra; marcados: {marcados}"
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Descontos {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])} "
          f"| nos cartões {reais(resumo['nos_cartoes'])}")
    assert resumo["descontos"] == cupom[0]["valor"] and resumo["total_a_pagar"] == restante

    passo(f"4. Com o cupom, os {reais(restante)} no cartão passam a ser aceitos")
    erro_campo = obter_erro_do_cartao(driver, cartao_1)
    assert erro_campo == "", f"O valor abaixo de R$ 10,00 deveria ser aceito com cupom, mas a tela avisou: '{erro_campo}'"
    assert resumo["nos_cartoes"] == restante and resumo["falta_distribuir"] == 0

    passo("5. Finalizando a compra")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} registrado ({pedido['status']})")

    concluir_cenario(f"Pedido #{pedido['numero']}: cupom {CUPOM} + {reais(restante)} no cartão.")


if __name__ == "__main__":
    executar_cenario(rodar)
