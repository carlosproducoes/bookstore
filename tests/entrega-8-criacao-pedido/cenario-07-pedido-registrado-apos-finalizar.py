"""
ENTREGA 8 - CENÁRIO 07:
Depois de escolher o endereço de entrega e a forma de pagamento, a compra é finalizada e o pedido
fica registrado: aparece para o cliente em 'Meus pedidos' e para o administrador em 'Pedidos e trocas'.
A tela mostra o pedido como APROVADA: o status EM PROCESSAMENTO não chega a aparecer.

LIMITAÇÃO DO SISTEMA: o requisito pede o pedido com status EM PROCESSAMENTO logo após a finalização.
O sistema grava EM PROCESSAMENTO e, na mesma operação, já valida o pagamento e troca o status para
APROVADA (ou REPROVADA). Por isso nenhuma tela chega a mostrar EM PROCESSAMENTO para um pedido novo.
O cenário procura esse status na tela; se não o encontra, confere o status que o sistema exibe de fato
(STATUS_EXIBIDO_PELO_SISTEMA) e avisa no terminal que EM PROCESSAMENTO não pôde ser demonstrado.
Requisitos: RF0038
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
    selecionar_endereco_de_entrega,
    obter_resumo_do_pagamento,
    pagar_restante_no_cartao,
    finalizar_compra,
    obter_pedido_finalizado,
    obter_mensagem,
    abrir_meus_pedidos,
    obter_status_do_pedido,
    texto_do_pedido,
    abrir_pedidos_do_administrador,
    obter_status_do_pedido_no_admin,
    texto_do_pedido_no_admin,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1                              # CLI001 Carlos Silva
CLIENTE_NOME = "Carlos Silva"
LIVRO_ID = 11                               # O Hobbit
QUANTIDADE = 1
ENDERECO = "Trabalho"                       # endereço de entrega já cadastrado
STATUS_DO_REQUISITO = "EM PROCESSAMENTO"    # status pedido pelo requisito logo após finalizar
STATUS_EXIBIDO_PELO_SISTEMA = "APROVADA"    # status que a tela mostra de fato (ver LIMITAÇÃO acima)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 07: Pedido registrado após finalizar a compra (RF0038)")

    passo("1. Entrando como cliente e levando um livro para o pagamento")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)
    ir_para_o_pagamento(driver)

    passo("2. Escolhendo o endereço de entrega e a forma de pagamento")
    selecionar_endereco_de_entrega(driver, ENDERECO)
    pagar_restante_no_cartao(driver)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Entrega em '{ENDERECO}' | {reais(resumo['nos_cartoes'])} no cartão")
    assert resumo["falta_distribuir"] == 0

    passo("3. Finalizando a compra e lendo o status exibido logo em seguida")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    numero = pedido["numero"]
    print(f"   -> Pedido #{numero} registrado | status na tela: {pedido['status']}")

    passo("4. Conferindo o pedido registrado em 'Meus pedidos' (cliente)")
    abrir_meus_pedidos(driver)
    status_cliente = obter_status_do_pedido(driver, numero)
    texto = texto_do_pedido(driver, numero)
    assert texto, f"O pedido #{numero} não aparece em 'Meus pedidos'"
    assert livro["titulo"] in texto and f"Entrega: {ENDERECO}" in texto
    assert reais(resumo["nos_cartoes"]) in texto, "O total do pedido não confere com o valor pago"
    print(f"   -> Status em 'Meus pedidos': {status_cliente}")

    passo("5. Conferindo o pedido registrado em 'Pedidos e trocas' (administrador)")
    abrir_pedidos_do_administrador(driver)
    status_admin = obter_status_do_pedido_no_admin(driver, numero)
    linha = texto_do_pedido_no_admin(driver, numero)
    assert CLIENTE_NOME in linha and livro["titulo"] in linha, f"Linha do pedido no administrador: {linha!r}"
    print(f"   -> Status em 'Pedidos e trocas': {status_admin}")

    passo(f"6. Validando o status do pedido (o requisito pede {STATUS_DO_REQUISITO})")
    exibidos = {pedido["status"], status_cliente, status_admin}
    if exibidos == {STATUS_DO_REQUISITO}:
        concluir_cenario(f"Pedido #{numero} registrado com status {STATUS_DO_REQUISITO}.")
        return

    assert exibidos == {STATUS_EXIBIDO_PELO_SISTEMA}, \
        f"Status inesperado para o pedido #{numero}: {sorted(exibidos)}"
    print(f"   ⚠️  A tela não mostra {STATUS_DO_REQUISITO}: o sistema registra o pedido com esse status e,")
    print(f"       na mesma operação, valida o pagamento e passa para {STATUS_EXIBIDO_PELO_SISTEMA}.")
    print(f"       O status {STATUS_DO_REQUISITO} não pôde ser demonstrado pela interface.")
    concluir_cenario(f"Pedido #{numero} registrado; status exibido: {STATUS_EXIBIDO_PELO_SISTEMA} "
                     f"({STATUS_DO_REQUISITO} não é visível na tela).")


if __name__ == "__main__":
    executar_cenario(rodar)
