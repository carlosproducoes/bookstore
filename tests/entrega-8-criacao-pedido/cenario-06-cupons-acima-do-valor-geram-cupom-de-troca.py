"""
ENTREGA 8 - CENÁRIO 06:
Compra paga com cupom de troca de valor maior que o da compra: o cartão não é usado e o sistema
emite um novo cupom de troca com a diferença. (Não cobre o bloqueio de cupons desnecessários.)
Requisitos: RF0037, RN0036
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
    garantir_cupom_de_troca,
    esvaziar_carrinho,
    adicionar_livro_ao_carrinho,
    ir_para_o_pagamento,
    obter_resumo_do_pagamento,
    selecionar_cupom_de_troca,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    cupons_de_troca_do_cliente,
    destacar_cupom_do_cliente,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# O cenário usa um cupom de troca disponível do cliente com valor a partir de VALOR_MINIMO_DO_CUPOM.
# Se não houver, ele mesmo gera um pelo fluxo de troca do sistema (compra, entrega, troca e
# recebimento de LIVRO_DA_TROCA). Por isso pode ser repetido sem resetar o banco.
# ==============================================================================
CLIENTE_ID = 1                  # CLI001 Carlos Silva
LIVRO_ID = 12                   # A Revolução dos Bichos (R$ 21,00 + frete SP R$ 10,00 = R$ 31,00)
VALOR_MINIMO_DO_CUPOM = 40.00   # precisa ser maior que o total da compra
LIVRO_DA_TROCA = 11             # livro trocado para gerar o cupom, se preciso
QUANTIDADE_DA_TROCA = 2         # 2 x R$ 24,00 = cupom de R$ 48,00
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 06: Cupons acima do valor da compra geram cupom de troca da diferença (RF0037, RN0036)")

    passo(f"1. Preparando: cupom de troca disponível de pelo menos {reais(VALOR_MINIMO_DO_CUPOM)}")
    entrar_como_cliente(driver, CLIENTE_ID)
    cupom = garantir_cupom_de_troca(driver, VALOR_MINIMO_DO_CUPOM, LIVRO_DA_TROCA, QUANTIDADE_DA_TROCA)
    origem = "gerado agora por uma troca" if cupom["gerado_agora"] else "já disponível"
    print(f"   -> Cupom {cupom['codigo']} de {reais(cupom['valor'])} ({origem})")

    passo("2. Levando um livro para o pagamento")
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    print(f"   -> Total da compra: {reais(total)}")
    assert cupom["valor"] > total, "O cupom precisa valer mais que a compra (ajuste as configurações)"

    passo(f"3. Marcando o cupom de troca {cupom['codigo']}: nada sobra para o cartão")
    selecionar_cupom_de_troca(driver, cupom["codigo"])
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Descontos {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])}")
    assert resumo["descontos"] == cupom["valor"]
    assert resumo["total_a_pagar"] == 0 and resumo["falta_distribuir"] == 0

    passo("4. Finalizando a compra só com o cupom")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} registrado ({pedido['status']})")

    passo("5. Validando em 'Meus pedidos' o cupom de troca emitido para a diferença")
    abrir_meus_pedidos(driver)
    cupons = cupons_de_troca_do_cliente(driver)
    usado = [c for c in cupons if c["codigo"] == cupom["codigo"]]
    assert usado and not usado[0]["disponivel"], "O cupom usado deveria aparecer como 'Utilizado'"
    diferenca = [c for c in cupons if c["codigo"].startswith(f"TROCO-{pedido['numero']}-")]
    assert diferenca, f"Não foi emitido cupom da diferença para o pedido #{pedido['numero']}"
    destacar_cupom_do_cliente(driver, diferenca[0]["codigo"])
    print(f"   -> Novo cupom {diferenca[0]['codigo']} de {reais(diferenca[0]['valor'])}")
    assert diferenca[0]["disponivel"], "O cupom da diferença deveria estar disponível"
    assert abs(diferenca[0]["valor"] - (cupom["valor"] - total)) < 0.005, \
        f"Esperava cupom de {reais(cupom['valor'] - total)}, obteve {reais(diferenca[0]['valor'])}"

    concluir_cenario(f"Compra de {reais(total)} paga com cupom de {reais(cupom['valor'])}; "
                     f"cupom de troca de {reais(diferenca[0]['valor'])} emitido para a diferença.")


if __name__ == "__main__":
    executar_cenario(rodar)
