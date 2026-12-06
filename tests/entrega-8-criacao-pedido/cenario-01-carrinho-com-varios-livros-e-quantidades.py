"""
ENTREGA 8 - CENÁRIO 01:
Inclusão de mais de um livro no carrinho, com a quantidade definida ao adicionar, alteração da
quantidade na visualização do carrinho e exclusão de um item. A quantidade é limitada ao estoque.
Requisitos: RF0031, RF0032, RN0031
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
    abrir_livro,
    obter_limite_de_quantidade,
    preencher_id,
    clicar_id,
    endereco_atual,
    adicionar_livro_ao_carrinho,
    abrir_carrinho,
    itens_do_carrinho,
    obter_valor_id,
    alterar_quantidade_no_carrinho,
    aumentar_quantidade_no_carrinho,
    remover_livro_do_carrinho,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CLIENTE_ID = 1              # CLI001 Carlos Silva
LIVRO_A = 4                 # A Hora da Estrela
QUANTIDADE_A = 2            # quantidade escolhida ao adicionar o livro A
LIVRO_B = 12                # A Revolução dos Bichos
NOVA_QUANTIDADE_B = 3       # quantidade digitada no carrinho para o livro B
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 01: Carrinho com mais de um livro e alteração de quantidade (RF0031, RF0032, RN0031)")

    passo("1. Entrando como cliente e esvaziando o carrinho")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)

    passo(f"2. Livro {LIVRO_A}: a quantidade não pode passar do estoque disponível")
    livro_a = abrir_livro(driver, LIVRO_A)
    limite = obter_limite_de_quantidade(driver)
    print(f"   -> '{livro_a['titulo']}': {livro_a['estoque']} em estoque | limite do campo: {limite}")
    assert limite == livro_a["estoque"], "O limite de quantidade não é o estoque disponível"
    preencher_id(driver, "qtyInput", str(livro_a["estoque"] + 1), espera=0.8)
    clicar_id(driver, "btn-add-to-cart", espera=1.5)
    assert "/books/" in endereco_atual(driver), "A tela aceitou quantidade maior que o estoque"
    abrir_carrinho(driver)
    assert itens_do_carrinho(driver) == {}, "Entrou no carrinho um item com quantidade acima do estoque"

    passo(f"3. Adicionando {QUANTIDADE_A} unidades do livro {LIVRO_A} (quantidade definida ao adicionar)")
    adicionar_livro_ao_carrinho(driver, LIVRO_A, QUANTIDADE_A)

    passo(f"4. Adicionando 1 unidade do livro {LIVRO_B}")
    livro_b = adicionar_livro_ao_carrinho(driver, LIVRO_B, 1)
    itens = itens_do_carrinho(driver)
    print(f"   -> Carrinho: {itens}")
    assert itens == {LIVRO_A: QUANTIDADE_A, LIVRO_B: 1}, "O carrinho não tem os dois livros"
    subtotal = obter_valor_id(driver, "cart-subtotal")
    assert subtotal == livro_a["preco"] * QUANTIDADE_A + livro_b["preco"]

    passo(f"5. No carrinho, alterando a quantidade do livro {LIVRO_B} para {NOVA_QUANTIDADE_B}")
    alterar_quantidade_no_carrinho(driver, LIVRO_B, NOVA_QUANTIDADE_B)
    assert itens_do_carrinho(driver)[LIVRO_B] == NOVA_QUANTIDADE_B

    passo(f"6. No carrinho, aumentando em 1 a quantidade do livro {LIVRO_A} pelo botão '+'")
    aumentar_quantidade_no_carrinho(driver, LIVRO_A)
    itens = itens_do_carrinho(driver)
    assert itens == {LIVRO_A: QUANTIDADE_A + 1, LIVRO_B: NOVA_QUANTIDADE_B}, f"Carrinho: {itens}"
    subtotal = obter_valor_id(driver, "cart-subtotal")
    esperado = livro_a["preco"] * (QUANTIDADE_A + 1) + livro_b["preco"] * NOVA_QUANTIDADE_B
    print(f"   -> Carrinho: {itens} | subtotal {reais(subtotal)}")
    assert subtotal == esperado, f"Subtotal esperado {reais(esperado)}, obteve {reais(subtotal)}"

    passo(f"7. Excluindo o livro {LIVRO_B} do carrinho")
    remover_livro_do_carrinho(driver, LIVRO_B)
    itens = itens_do_carrinho(driver)
    assert itens == {LIVRO_A: QUANTIDADE_A + 1}, f"Carrinho: {itens}"
    assert obter_valor_id(driver, "cart-subtotal") == livro_a["preco"] * (QUANTIDADE_A + 1)

    passo("8. Limpando o carrinho para não deixar unidades reservadas")
    esvaziar_carrinho(driver)

    concluir_cenario("Carrinho com dois livros: quantidade definida ao adicionar, alterada e item excluído.")


if __name__ == "__main__":
    executar_cenario(rodar)
