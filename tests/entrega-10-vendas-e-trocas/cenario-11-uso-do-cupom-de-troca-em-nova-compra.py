"""
ENTREGA 10 - CENÁRIO 11:
Uso, em uma nova compra, do cupom de troca gerado em uma troca. O cupom abate o total,
o restante é pago no cartão e o cupom passa a constar como utilizado.
Requisitos: RF0037, RF0045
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
    pagar_restante_no_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    cupons_de_troca_do_cliente,
    destacar_cupom_do_cliente,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# O cenário usa um cupom emitido em uma troca (código TROCA-...), como o do cenário 10.
# Se o cliente não tiver nenhum disponível até VALOR_MAXIMO_DO_CUPOM, o cenário gera um,
# trocando LIVRO_DA_TROCA. Por isso pode ser repetido sem resetar o banco.
# ==============================================================================
CLIENTE_ID = 1                  # CLI001 Carlos Silva
LIVRO_ID = 9                    # Orgulho e Preconceito (R$ 24,00 + frete SP R$ 10,00 = R$ 34,00)
VALOR_MAXIMO_DO_CUPOM = 30.00   # menor que a compra, para sobrar valor no cartão
LIVRO_DA_TROCA = 2              # livro trocado para gerar o cupom, se preciso (R$ 24,00)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 11: Uso do cupom de troca gerado em uma nova compra (RF0045, RF0037)")

    passo("1. Preparando: cupom emitido em uma troca, disponível em 'Meus pedidos'")
    entrar_como_cliente(driver, CLIENTE_ID)
    cupom = garantir_cupom_de_troca(driver, 0.01, LIVRO_DA_TROCA, 1,
                                    valor_maximo=VALOR_MAXIMO_DO_CUPOM, prefixo="TROCA-")
    origem = "gerado agora por uma troca" if cupom["gerado_agora"] else "gerado em uma troca anterior"
    print(f"   -> Cupom {cupom['codigo']} de {reais(cupom['valor'])} ({origem})")

    passo("2. Levando um livro para o pagamento")
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    print(f"   -> Total da compra: {reais(total)}")
    assert cupom["valor"] < total, "Ajuste as configurações: o cupom precisa valer menos que a compra"

    passo(f"3. Marcando o cupom de troca {cupom['codigo']}")
    selecionar_cupom_de_troca(driver, cupom["codigo"])
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Descontos {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])}")
    assert resumo["descontos"] == cupom["valor"]
    assert abs(resumo["total_a_pagar"] - (total - cupom["valor"])) < 0.005

    passo(f"4. Pagando o restante ({reais(resumo['total_a_pagar'])}) no cartão e finalizando")
    pagar_restante_no_cartao(driver)
    assert obter_resumo_do_pagamento(driver)["falta_distribuir"] == 0
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} com status {pedido['status']}")
    assert pedido["status"] == "APROVADA"

    passo("5. Validando que o cupom passou a constar como utilizado")
    abrir_meus_pedidos(driver)
    usado = [c for c in cupons_de_troca_do_cliente(driver) if c["codigo"] == cupom["codigo"]]
    destacar_cupom_do_cliente(driver, cupom["codigo"])
    assert usado and not usado[0]["disponivel"], "O cupom usado continua disponível"

    concluir_cenario(f"Pedido #{pedido['numero']}: cupom {cupom['codigo']} ({reais(cupom['valor'])}) "
                     f"+ {reais(resumo['total_a_pagar'])} no cartão.")


if __name__ == "__main__":
    executar_cenario(rodar)
