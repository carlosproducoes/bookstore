"""
ENTREGA 10 - CENÁRIO 07:
Fluxo do administrador: um pedido APROVADA é despachado (EM TRANSPORTE) e depois tem a entrega
confirmada (ENTREGUE). O cliente vê o novo status em 'Meus pedidos'.
Requisitos: RF0039, RF0040, RN0039, RN0040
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
    comprar_no_cartao,
    abrir_pedidos_do_administrador,
    obter_status_do_pedido_no_admin,
    pedido_pode_ser_despachado,
    despachar_pedido,
    confirmar_entrega_do_pedido,
    obter_mensagem_do_admin,
    abrir_meus_pedidos,
    obter_status_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1      # CLI001 Carlos Silva
LIVRO_ID = 9        # Orgulho e Preconceito
QUANTIDADE = 1
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 07: Administrador: APROVADA -> EM TRANSPORTE -> ENTREGUE (RF0039, RF0040, RN0039, RN0040)")

    passo("1. Preparando: o cliente faz uma compra aprovada")
    entrar_como_cliente(driver, CLIENTE_ID)
    pedido = comprar_no_cartao(driver, [(LIVRO_ID, QUANTIDADE)])
    numero = pedido["numero"]
    print(f"   -> Pedido #{numero} com status {pedido['status']}")
    assert pedido["status"] == "APROVADA"

    passo(f"2. Administrador consulta os pedidos e encontra o pedido #{numero} APROVADA")
    abrir_pedidos_do_administrador(driver)
    assert obter_status_do_pedido_no_admin(driver, numero) == "APROVADA"
    assert pedido_pode_ser_despachado(driver, numero), "O pedido aprovado não oferece 'Despachar'"

    passo("3. Despachando o pedido: o status passa para EM TRANSPORTE")
    despachar_pedido(driver, numero)
    print(f"   -> Mensagem: {obter_mensagem_do_admin(driver, 'success')}")
    status = obter_status_do_pedido_no_admin(driver, numero)
    assert status == "EM TRANSPORTE", f"Esperava EM TRANSPORTE, obteve '{status}'"

    passo("4. Confirmando a entrega: o status passa para ENTREGUE")
    confirmar_entrega_do_pedido(driver, numero)
    print(f"   -> Mensagem: {obter_mensagem_do_admin(driver, 'success')}")
    status = obter_status_do_pedido_no_admin(driver, numero)
    assert status == "ENTREGUE", f"Esperava ENTREGUE, obteve '{status}'"

    passo("5. O cliente vê o pedido como ENTREGUE em 'Meus pedidos'")
    abrir_meus_pedidos(driver)
    status = obter_status_do_pedido(driver, numero)
    assert status == "ENTREGUE", f"Em 'Meus pedidos' o status é '{status}'"

    concluir_cenario(f"Pedido #{numero}: APROVADA -> EM TRANSPORTE -> ENTREGUE.")


if __name__ == "__main__":
    executar_cenario(rodar)
