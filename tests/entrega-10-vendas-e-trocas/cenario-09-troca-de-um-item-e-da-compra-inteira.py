"""
ENTREGA 10 - CENÁRIO 09:
Em um pedido ENTREGUE o cliente troca só um item; em outro, troca a compra inteira.
Cada solicitação gera um pedido de troca com status EM TROCA.
Requisitos: RF0041, RN0041, RN0043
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
    criar_pedido_entregue,
    abrir_meus_pedidos,
    obter_status_do_pedido,
    solicitar_troca_do_item,
    solicitar_troca_do_pedido_inteiro,
    obter_mensagem_da_troca,
    abrir_pedidos_do_administrador,
    obter_troca_do_pedido,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1          # CLI001 Carlos Silva
LIVRO_TROCADO = 4       # A Hora da Estrela  (item trocado no 1º pedido)
LIVRO_MANTIDO = 6       # O Iluminado        (item que fica com o cliente no 1º pedido)
LIVROS_DO_PEDIDO_INTEIRO = [10, 12]   # Percy Jackson e A Revolução dos Bichos (2º pedido, trocado inteiro)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 09: Troca de um item e troca da compra inteira (RF0041, RN0041)")

    passo("1. Preparando: dois pedidos ENTREGUE do cliente, com dois livros cada")
    entrar_como_cliente(driver, CLIENTE_ID)
    trocado = abrir_livro(driver, LIVRO_TROCADO)
    mantido = abrir_livro(driver, LIVRO_MANTIDO)
    livros_inteiro = [abrir_livro(driver, id_livro) for id_livro in LIVROS_DO_PEDIDO_INTEIRO]
    pedido_item = criar_pedido_entregue(driver, [(LIVRO_TROCADO, 1), (LIVRO_MANTIDO, 1)])
    pedido_inteiro = criar_pedido_entregue(driver, [(l["id"], 1) for l in livros_inteiro])
    print(f"   -> Pedidos #{pedido_item} e #{pedido_inteiro} entregues")

    passo(f"2. No pedido #{pedido_item}, solicitando a troca só do livro '{trocado['titulo']}'")
    abrir_meus_pedidos(driver)
    solicitar_troca_do_item(driver, pedido_item, trocado["titulo"], quantidade=1)
    mensagem = obter_mensagem_da_troca(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "EM TROCA" in mensagem, f"Erro: '{obter_mensagem_da_troca(driver, 'error')}'"

    passo(f"3. No pedido #{pedido_inteiro}, solicitando a troca da compra inteira")
    solicitar_troca_do_pedido_inteiro(driver, pedido_inteiro)
    mensagem = obter_mensagem_da_troca(driver, "success")
    assert "EM TROCA" in mensagem, f"Erro: '{obter_mensagem_da_troca(driver, 'error')}'"
    status = obter_status_do_pedido(driver, pedido_inteiro)
    assert status == "EM TROCA", f"O pedido trocado inteiro deveria estar EM TROCA, está '{status}'"

    passo("4. Administrador: a troca de um item traz só o livro escolhido")
    abrir_pedidos_do_administrador(driver)
    troca_item = obter_troca_do_pedido(driver, pedido_item)
    assert troca_item, f"A troca do pedido #{pedido_item} não apareceu para o administrador"
    print(f"   -> Troca #{troca_item['troca']}: {troca_item['itens']!r}, {reais(troca_item['valor'])}, {troca_item['status']}")
    assert troca_item["status"] == "EM TROCA"
    assert trocado["titulo"] in troca_item["itens"] and mantido["titulo"] not in troca_item["itens"]
    assert troca_item["valor"] == trocado["preco"]

    passo("5. Administrador: a troca da compra inteira traz todos os livros do pedido")
    troca_inteira = obter_troca_do_pedido(driver, pedido_inteiro)
    assert troca_inteira, f"A troca do pedido #{pedido_inteiro} não apareceu para o administrador"
    print(f"   -> Troca #{troca_inteira['troca']}: {troca_inteira['itens']!r}, {reais(troca_inteira['valor'])}, {troca_inteira['status']}")
    assert troca_inteira["status"] == "EM TROCA"
    assert all(l["titulo"] in troca_inteira["itens"] for l in livros_inteiro)
    assert troca_inteira["valor"] == sum(l["preco"] for l in livros_inteiro)

    concluir_cenario(f"Troca de um item (pedido #{pedido_item}) e da compra inteira (pedido #{pedido_inteiro}) registradas EM TROCA.")


if __name__ == "__main__":
    executar_cenario(rodar)
