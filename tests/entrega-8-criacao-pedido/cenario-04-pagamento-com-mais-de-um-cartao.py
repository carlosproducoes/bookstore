"""
ENTREGA 8 - CENÁRIO 04:
Pagamento dividido em dois cartões de crédito. Cada cartão precisa receber pelo menos R$ 10,00:
a divisão com valor menor é recusada e a divisão válida é aceita.
Requisitos: RF0036, RN0034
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
CLIENTE_ID = 1                      # CLI001 Carlos Silva (tem dois cartões cadastrados)
LIVRO_ID = 1                        # O Senhor dos Anéis: A Sociedade do Anel
QUANTIDADE = 2
VALOR_ABAIXO_DO_MINIMO = 9.99       # tentativa recusada no 2º cartão
VALOR_NO_SEGUNDO_CARTAO = 20.00     # valor aceito no 2º cartão (o 1º recebe o restante)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 04: Pagamento com mais de um cartão e mínimo de R$ 10,00 por cartão (RF0036, RN0034)")

    passo("1. Entrando como cliente e levando os livros para o pagamento")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    cartoes = cartoes_do_pagamento(driver)
    print(f"   -> Total a pagar: {reais(total)} | cartões: {[c['texto'] for c in cartoes]}")
    assert len(cartoes) >= 2, "O cliente precisa ter dois cartões cadastrados"
    cartao_1, cartao_2 = cartoes[0]["id"], cartoes[1]["id"]

    passo(f"2. Dividindo: {reais(total - VALOR_ABAIXO_DO_MINIMO)} no 1º cartão e {reais(VALOR_ABAIXO_DO_MINIMO)} no 2º (abaixo do mínimo)")
    informar_valor_no_cartao(driver, cartao_1, total - VALOR_ABAIXO_DO_MINIMO)
    informar_valor_no_cartao(driver, cartao_2, VALOR_ABAIXO_DO_MINIMO)
    erro_campo = obter_erro_do_cartao(driver, cartao_2)
    print(f"   -> Aviso junto ao 2º cartão: {erro_campo}")
    assert "mínimo R$ 10,00" in erro_campo, f"Esperava aviso de valor mínimo, obteve: '{erro_campo}'"
    finalizar_compra(driver)
    assert not obter_pedido_finalizado(driver), "A compra foi registrada com menos de R$ 10,00 em um cartão!"
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem ao finalizar: {erro.splitlines()[-1] if erro else ''}")
    assert "R$ 10,00" in erro, f"Esperava erro de valor mínimo por cartão, obteve: '{erro}'"

    passo(f"3. Dividindo: {reais(total - VALOR_NO_SEGUNDO_CARTAO)} no 1º cartão e {reais(VALOR_NO_SEGUNDO_CARTAO)} no 2º")
    informar_valor_no_cartao(driver, cartao_1, total - VALOR_NO_SEGUNDO_CARTAO)
    informar_valor_no_cartao(driver, cartao_2, VALOR_NO_SEGUNDO_CARTAO)
    assert obter_erro_do_cartao(driver, cartao_1) == "" and obter_erro_do_cartao(driver, cartao_2) == ""
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Informado nos cartões: {reais(resumo['nos_cartoes'])} | falta distribuir {reais(resumo['falta_distribuir'])}")
    assert resumo["nos_cartoes"] == total and resumo["falta_distribuir"] == 0

    passo("4. Finalizando a compra com os dois cartões")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} registrado ({pedido['status']})")

    concluir_cenario(f"Pedido #{pedido['numero']} de {reais(total)} pago em dois cartões, com pelo menos R$ 10,00 em cada.")


if __name__ == "__main__":
    executar_cenario(rodar)
