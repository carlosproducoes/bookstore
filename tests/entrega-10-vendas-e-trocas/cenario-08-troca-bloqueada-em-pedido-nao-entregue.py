"""
ENTREGA 10 - CENÁRIO 08:
Tentativa de solicitar a troca de um pedido que ainda não está ENTREGUE: o sistema recusa,
o pedido mantém o status e nenhuma solicitação de troca chega ao administrador.
Requisitos: RN0043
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
    abrir_meus_pedidos,
    obter_status_do_pedido,
    pedido_permite_troca,
    tentar_solicitar_troca_bloqueada,
    obter_mensagem_da_troca,
    abrir_pedidos_do_administrador,
    obter_troca_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1      # CLI001 Carlos Silva
LIVRO_ID = 11       # O Hobbit
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 08: Troca bloqueada em pedido que não está ENTREGUE (RN0043)")

    passo("1. Preparando: o cliente faz uma compra aprovada (ainda não entregue)")
    entrar_como_cliente(driver, CLIENTE_ID)
    pedido = comprar_no_cartao(driver, [(LIVRO_ID, 1)])
    numero = pedido["numero"]
    print(f"   -> Pedido #{numero} com status {pedido['status']}")
    assert pedido["status"] == "APROVADA"

    passo(f"2. Em 'Meus pedidos', o pedido #{numero} não oferece 'Trocar pedido inteiro'")
    abrir_meus_pedidos(driver)
    assert obter_status_do_pedido(driver, numero) == "APROVADA"
    assert not pedido_permite_troca(driver, numero), "Pedido não entregue está oferecendo troca"

    passo("3. Tentando solicitar a troca mesmo assim")
    tentar_solicitar_troca_bloqueada(driver, numero)
    erro = obter_mensagem_da_troca(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert "ENTREGUE" in erro, f"Esperava recusa por status diferente de ENTREGUE, obteve: '{erro}'"

    passo("4. Validando que o pedido continua APROVADA e que nenhuma troca foi registrada")
    status = obter_status_do_pedido(driver, numero)
    assert status == "APROVADA", f"O status mudou para '{status}'"
    abrir_pedidos_do_administrador(driver)
    assert not obter_troca_do_pedido(driver, numero), "Foi registrada uma troca para pedido não entregue"

    concluir_cenario(f"Troca do pedido #{numero} recusada: só pedidos ENTREGUE podem ser trocados.")


if __name__ == "__main__":
    executar_cenario(rodar)
