"""
ENTREGA 10 - CENÁRIO 06:
Expiração do bloqueio no carrinho: os itens saem da reserva, voltam ao estoque, aparecem na lista
'Reserva expirada' e o botão de compra fica desabilitado até o cliente readicionar os itens.
Requisitos: RN0044, RN0045, RNF0042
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
    obter_texto_id,
    focar_id,
    clicar_id,
    elemento_existe,
    simular_expiracao_da_reserva,
    obter_aviso_do_carrinho,
    botao_de_compra_esta_habilitado,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# O prazo da reserva vem do parâmetro do sistema CART_EXPIRATION_MINUTES (15 minutos na carga).
# O cenário usa o botão de demonstração "Simular expiração da reserva" para não esperar o prazo.
# ==============================================================================
CLIENTE_ID = 1      # CLI001 Carlos Silva
LIVRO_ID = 8        # Cem Anos de Solidão
QUANTIDADE = 2
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 06: Expiração do bloqueio no carrinho (RN0044, RN0045, RNF0042)")

    passo("1. Entrando como cliente e adicionando o livro ao carrinho")
    entrar_como_cliente(driver, CLIENTE_ID)
    esvaziar_carrinho(driver)
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID, QUANTIDADE)
    print(f"   -> '{livro['titulo']}': estoque disponível antes = {livro['estoque']}")
    tempo = obter_texto_id(driver, "cart-reservation-timer")
    print(f"   -> Tempo restante da reserva: {tempo}")
    assert botao_de_compra_esta_habilitado(driver), "O botão de compra deveria estar habilitado"

    passo("2. Validando o bloqueio temporário das unidades no estoque")
    bloqueado = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque disponível com o item reservado: {bloqueado}")
    assert bloqueado == livro["estoque"] - QUANTIDADE, "O item do carrinho não foi bloqueado no estoque"

    passo("3. Simulando o fim do prazo da reserva")
    abrir_carrinho(driver)
    simular_expiracao_da_reserva(driver)
    aviso = obter_aviso_do_carrinho(driver, "warning")
    print(f"   -> Aviso: {aviso}")
    assert "expirou" in aviso, f"Esperava aviso de expiração, obteve: '{aviso}'"

    passo("4. Validando: itens na lista 'Reserva expirada' e botão de compra desabilitado")
    assert itens_do_carrinho(driver) == {}, "Os itens expirados continuam como reservados"
    expirados = focar_id(driver, "expired-items-section").text
    assert livro["titulo"] in expirados, "O livro não aparece na lista de itens com reserva expirada"
    assert not elemento_existe(driver, "btn-checkout"), "O botão de compra continua disponível"
    assert not botao_de_compra_esta_habilitado(driver), "O botão de compra deveria estar desabilitado"

    passo("5. Validando que as unidades voltaram ao estoque")
    liberado = obter_estoque_do_livro(driver, LIVRO_ID)
    print(f"   -> Estoque disponível depois da expiração: {liberado}")
    assert liberado == livro["estoque"], "As unidades não foram desbloqueadas"

    passo("6. Readicionando os itens expirados: a compra volta a ser permitida")
    abrir_carrinho(driver)
    clicar_id(driver, "btn-restore-expired", espera=1.5)
    assert itens_do_carrinho(driver) == {LIVRO_ID: QUANTIDADE}, f"Carrinho: {itens_do_carrinho(driver)}"
    assert botao_de_compra_esta_habilitado(driver), "O botão de compra deveria voltar a ficar habilitado"

    passo("7. Limpando o carrinho para não deixar unidades bloqueadas")
    esvaziar_carrinho(driver)

    concluir_cenario("Reserva expirada: itens retirados, estoque liberado e compra desabilitada até readicionar.")


if __name__ == "__main__":
    executar_cenario(rodar)
