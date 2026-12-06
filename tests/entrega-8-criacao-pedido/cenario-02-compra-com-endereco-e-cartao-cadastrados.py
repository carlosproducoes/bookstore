"""
ENTREGA 8 - CENÁRIO 02:
Compra iniciada pelo carrinho, com endereço de entrega e cartão de crédito já cadastrados no perfil
do cliente. O frete é calculado pelo endereço escolhido.
Requisitos: RF0033, RF0034, RF0035, RF0036, RF0038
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
    enderecos_de_entrega_no_pagamento,
    selecionar_endereco_de_entrega,
    obter_resumo_do_pagamento,
    cartoes_do_pagamento,
    pagar_restante_no_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    texto_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Critério de frete adotado pelo grupo: R$ 10,00 para entrega em SP e R$ 20,00 para os outros estados.
# ==============================================================================
CLIENTE_ID = 1                  # CLI001 Carlos Silva
LIVRO_ID = 6                    # O Iluminado
QUANTIDADE = 1
ENDERECO = "Trabalho"           # identificação do endereço de entrega já cadastrado (São Paulo/SP)
FRETE_ESPERADO = 10.00
FINAL_DO_CARTAO = "8685"        # cartão Visa já cadastrado
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 02: Compra com endereço e cartão já cadastrados (RF0033, RF0034, RF0035, RF0036)")

    passo("1. Entrando como cliente e colocando o livro no carrinho")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)

    passo("2. Iniciando a compra a partir do carrinho")
    ir_para_o_pagamento(driver)

    passo(f"3. Escolhendo o endereço de entrega já cadastrado '{ENDERECO}'")
    enderecos = enderecos_de_entrega_no_pagamento(driver)
    print(f"   -> Endereços do perfil: {[e['texto'].splitlines()[0] for e in enderecos]}")
    selecionar_endereco_de_entrega(driver, ENDERECO)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Subtotal {reais(resumo['subtotal'])} + frete {reais(resumo['frete'])} = {reais(resumo['total_a_pagar'])}")
    assert resumo["frete"] == FRETE_ESPERADO, f"Frete esperado {reais(FRETE_ESPERADO)}, obteve {reais(resumo['frete'])}"
    assert resumo["total_a_pagar"] == livro["preco"] * QUANTIDADE + FRETE_ESPERADO

    passo(f"4. Pagando com o cartão já cadastrado de final {FINAL_DO_CARTAO}")
    cartoes = [c for c in cartoes_do_pagamento(driver) if FINAL_DO_CARTAO in c["texto"]]
    assert cartoes, f"O cartão de final {FINAL_DO_CARTAO} não está no perfil do cliente"
    pagar_restante_no_cartao(driver, cartoes[0]["id"])
    assert obter_resumo_do_pagamento(driver)["falta_distribuir"] == 0

    passo("5. Finalizando a compra")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} registrado ({pedido['status']})")

    passo("6. Validando o pedido em 'Meus pedidos': livro, endereço e total")
    abrir_meus_pedidos(driver)
    texto = texto_do_pedido(driver, pedido["numero"])
    assert texto, f"O pedido #{pedido['numero']} não aparece em 'Meus pedidos'"
    assert livro["titulo"] in texto and f"Entrega: {ENDERECO}" in texto
    assert reais(resumo["total_a_pagar"]) in texto, "O total do pedido não confere com o do pagamento"

    concluir_cenario(f"Pedido #{pedido['numero']} feito com endereço '{ENDERECO}' e cartão final {FINAL_DO_CARTAO}.")


if __name__ == "__main__":
    executar_cenario(rodar)
