"""
ENTREGA 10 - CENÁRIO 05:
Compra REPROVADA: a operadora recusa o pagamento, o pedido fica REPROVADA, os itens são
desbloqueados (saem do carrinho) e o estoque não recebe baixa.
Requisitos: RF0053, RN0028, RN0037, RN0038
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    entrar_como_cliente,
    esvaziar_carrinho,
    adicionar_livro_ao_carrinho,
    obter_estoque_do_livro,
    abrir_carrinho,
    itens_do_carrinho,
    ir_para_o_pagamento,
    pagar_restante_no_cartao,
    escolher_resposta_da_operadora,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    obter_status_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1      # CLI001 Carlos Silva
LIVRO_ID = 7        # Assassinato no Expresso do Oriente
QUANTIDADE = 2
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 05: Compra REPROVADA sem baixa de estoque (RN0037, RN0038, RN0028, RF0053)")

    passo("1. Entrando como cliente e adicionando o livro ao carrinho")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)
    print(f"   -> '{livro['titulo']}': estoque disponível antes da compra = {livro['estoque']}")

    passo("2. Com o livro no carrinho, as unidades ficam bloqueadas para outros clientes")
    bloqueado = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque disponível com o item no carrinho: {bloqueado}")
    assert bloqueado == livro["estoque"] - QUANTIDADE, "O item do carrinho não foi bloqueado no estoque"

    passo("3. Pagando no cartão com a operadora configurada para REPROVAR")
    abrir_carrinho(driver)
    ir_para_o_pagamento(driver)
    pagar_restante_no_cartao(driver)
    escolher_resposta_da_operadora(driver, aprovar=False)
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"O pedido não foi registrado: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']}: {pedido['titulo']} ({pedido['status']})")
    assert pedido["status"] == "REPROVADA", f"Esperava REPROVADA, obteve '{pedido['status']}'"

    passo("4. Validando que os itens foram desbloqueados e o estoque não teve baixa")
    estoque_depois = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque antes: {livro['estoque']} | depois da reprovação: {estoque_depois}")
    assert estoque_depois == livro["estoque"], "O estoque mudou em uma compra reprovada"
    abrir_carrinho(driver)
    assert itens_do_carrinho(driver) == {}, "Os itens da compra reprovada continuam reservados no carrinho"

    passo("5. Validando o status em 'Meus pedidos'")
    abrir_meus_pedidos(driver)
    status = obter_status_do_pedido(driver, pedido["numero"])
    assert status == "REPROVADA", f"Em 'Meus pedidos' o status é '{status}'"

    concluir_cenario(f"Pedido #{pedido['numero']} REPROVADA; estoque mantido em {estoque_depois} unidades.")


if __name__ == "__main__":
    executar_cenario(rodar)
