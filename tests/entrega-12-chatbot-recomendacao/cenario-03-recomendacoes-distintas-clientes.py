"""
ENTREGA 12 - CENÁRIO 03:
Recomendações diferentes para dois clientes com históricos de compras e preferências distintos.
Requisitos: RNF0044 (Item 1, Critério 5)
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    resetar_estado_chatbot_padrao,
    abrir_catalogo_como_cliente,
    selecionar_cliente_simulacao,
    iniciar_nova_conversa_chatbot,
    enviar_mensagem_chatbot,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Cliente 1 = Carlos Silva (Ficção Científica) | Cliente 2 = Ana Paula Souza (Fantasia / Romance)
# ==============================================================================
ID_CLIENTE_A = 1  # Carlos Silva
ID_CLIENTE_B = 2  # Ana Paula Souza
PERGUNTA_PADRAO = "Quais livros você recomenda especificamente para o meu perfil e histórico?"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 03: Recomendações Distintas para Dois Clientes com Perfis Diferentes")
    resetar_estado_chatbot_padrao()

    passo(f"1. Consultando recomendação personalizada para o Cliente A (ID={ID_CLIENTE_A} - Carlos Silva)")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE_A)
    iniciar_nova_conversa_chatbot(driver)
    resp_a = enviar_mensagem_chatbot(driver, PERGUNTA_PADRAO)
    livros_a = resp_a["titulos_recomendados"]
    print(f"   -> Livros recomendados para Cliente A (Carlos Silva): {livros_a}")

    passo(f"2. Alternando perfil para o Cliente B (ID={ID_CLIENTE_B} - Ana Paula Souza) e iniciando Nova Conversa")
    selecionar_cliente_simulacao(driver, ID_CLIENTE_B)
    iniciar_nova_conversa_chatbot(driver)
    resp_b = enviar_mensagem_chatbot(driver, PERGUNTA_PADRAO)
    livros_b = resp_b["titulos_recomendados"]
    print(f"   -> Livros recomendados para Cliente B (Ana Paula Souza): {livros_b}")

    assert len(livros_a) >= 1 and len(livros_b) >= 1, "Ambos os clientes devem receber recomendações."
    assert livros_a[0] != livros_b[0], (
        f"As recomendações principais deveriam ser distintas para perfis diferentes, mas ambas foram '{livros_a[0]}'"
    )

    concluir_cenario(
        f"Cenário 03 concluído: Cliente A recebeu '{livros_a[0]}' e Cliente B recebeu '{livros_b[0]}'!"
    )


if __name__ == "__main__":
    executar_cenario(rodar)
