"""
ENTREGA 10 - CENÁRIO 10:
Fluxo completo da troca: o cliente solicita, o administrador visualiza as trocas EM TROCA e autoriza,
o cliente recebe a notificação, o administrador confirma o recebimento (TROCADO), o cupom de troca
é emitido para o cliente e o livro volta ao estoque.
Requisitos: RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046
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
    abrir_livro,
    obter_estoque_do_livro,
    criar_pedido_entregue,
    abrir_meus_pedidos,
    obter_status_do_pedido,
    solicitar_troca_do_item,
    obter_mensagem_da_troca,
    obter_notificacao_de_troca_autorizada,
    cupons_de_troca_do_cliente,
    destacar_cupom_do_cliente,
    abrir_pedidos_do_administrador,
    filtrar_trocas_em_troca,
    trocas_listadas_no_admin,
    obter_troca_do_pedido,
    autorizar_troca,
    confirmar_recebimento_da_troca,
    obter_mensagem_do_admin,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1      # CLI001 Carlos Silva
LIVRO_ID = 2        # 1984
QUANTIDADE = 1      # unidades compradas e devolvidas na troca
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 10: Fluxo completo da troca (RF0041 a RF0045, RF0054, RN0042, RN0046)")

    passo("1. Preparando: um pedido ENTREGUE do cliente")
    entrar_como_cliente(driver, CLIENTE_ID)
    livro = abrir_livro(driver, LIVRO_ID)
    numero = criar_pedido_entregue(driver, [(LIVRO_ID, QUANTIDADE)])
    estoque_apos_venda = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Pedido #{numero} entregue | estoque de '{livro['titulo']}': {livro['estoque']} -> {estoque_apos_venda}")
    assert estoque_apos_venda == livro["estoque"] - QUANTIDADE

    passo("2. Cliente solicita a troca do livro em 'Meus pedidos'")
    abrir_meus_pedidos(driver)
    solicitar_troca_do_item(driver, numero, livro["titulo"], QUANTIDADE)
    mensagem = obter_mensagem_da_troca(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "EM TROCA" in mensagem, f"Erro: '{obter_mensagem_da_troca(driver, 'error')}'"
    assert obter_status_do_pedido(driver, numero) == "EM TROCA"

    passo("3. Administrador visualiza as solicitações com status EM TROCA")
    abrir_pedidos_do_administrador(driver)
    filtrar_trocas_em_troca(driver)
    listadas = trocas_listadas_no_admin(driver)
    assert listadas and all(t["status"] == "EM TROCA" for t in listadas), "O filtro EM TROCA trouxe outros status"
    troca = obter_troca_do_pedido(driver, numero)
    assert troca, f"A troca do pedido #{numero} não aparece no filtro EM TROCA"
    id_troca = troca["troca"]
    print(f"   -> Troca #{id_troca} do pedido #{numero}: {troca['itens']!r}, cupom previsto {reais(troca['valor'])}")

    passo("4. Administrador autoriza a troca: status TROCA AUTORIZADA")
    autorizar_troca(driver, id_troca)
    print(f"   -> Mensagem: {obter_mensagem_do_admin(driver, 'success')}")
    troca = obter_troca_do_pedido(driver, numero)
    assert troca["status"] == "TROCA AUTORIZADA", f"Esperava TROCA AUTORIZADA, obteve '{troca['status']}'"

    passo("5. Cliente recebe a notificação de troca autorizada")
    abrir_meus_pedidos(driver)
    notificacao = obter_notificacao_de_troca_autorizada(driver)
    print(f"   -> Notificação: {notificacao!r}")
    assert f"pedido #{numero}" in notificacao, "A notificação da troca autorizada não cita o pedido"
    assert obter_status_do_pedido(driver, numero) == "TROCA AUTORIZADA"

    passo("6. Administrador confirma o recebimento, devolvendo o livro ao estoque: status TROCADO")
    abrir_pedidos_do_administrador(driver)
    confirmar_recebimento_da_troca(driver, id_troca, devolver_ao_estoque=True)
    mensagem = obter_mensagem_do_admin(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    troca = obter_troca_do_pedido(driver, numero)
    assert troca["status"] == "TROCADO", f"Esperava TROCADO, obteve '{troca['status']}'"

    passo("7. Cliente encontra o cupom de troca emitido, com o valor do livro devolvido")
    abrir_meus_pedidos(driver)
    assert obter_status_do_pedido(driver, numero) == "TROCADO"
    assert obter_notificacao_de_troca_autorizada(driver).count(f"pedido #{numero}") == 0
    cupons = [c for c in cupons_de_troca_do_cliente(driver) if c["codigo"].startswith(f"TROCA-{numero}-")]
    assert cupons, f"O cupom de troca do pedido #{numero} não foi emitido"
    cupom = cupons[0]
    destacar_cupom_do_cliente(driver, cupom["codigo"])
    print(f"   -> Cupom {cupom['codigo']} de {reais(cupom['valor'])}")
    assert cupom["codigo"] in mensagem, "O cupom informado ao administrador não é o do cliente"
    assert cupom["disponivel"] and cupom["valor"] == livro["preco"] * QUANTIDADE

    passo("8. Validando a reentrada do livro no estoque")
    estoque_final = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque depois da venda: {estoque_apos_venda} | depois da troca: {estoque_final}")
    assert estoque_final == estoque_apos_venda + QUANTIDADE, "O livro trocado não voltou ao estoque"

    concluir_cenario(f"Troca #{id_troca} concluída: cupom {cupom['codigo']} emitido e estoque reposto.")


if __name__ == "__main__":
    executar_cenario(rodar)
