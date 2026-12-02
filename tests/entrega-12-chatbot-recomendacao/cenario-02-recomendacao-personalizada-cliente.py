"""
ENTREGA 12 - CENÁRIO 02:
Recomendação personalizada para um cliente, coerente com seu histórico de compras
(pedidos ENTREGUE) e preferências declaradas (category_customer).
Requisitos: RNF0044 (Item 1, Critérios 3.a, 3.e)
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
    iniciar_nova_conversa_chatbot,
    enviar_mensagem_chatbot,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Cliente 1 = Carlos Silva (Histórico ENTREGUE e Preferência em Ficção Científica)
# ==============================================================================
ID_CLIENTE = 1
NOME_CLIENTE_ESPERADO = "Carlos Silva"
PERGUNTA_RECOMENDACAO = "Recomende um livro personalizado para mim com base no meu histórico de compras e preferências."
LIVROS_FICCAO_ESPERADOS = ["Eu, Robô", "Duna", "Fundação", "Fundação e Império", "1984"]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 02: Recomendação Personalizada Coerente com Histórico e Preferências")
    resetar_estado_chatbot_padrao()

    passo(f"1. Acessando o sistema como cliente '{NOME_CLIENTE_ESPERADO}' (ID={ID_CLIENTE})")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)

    passo("2. Iniciando nova sessão no Chatbot e solicitando recomendação personalizada")
    iniciar_nova_conversa_chatbot(driver)
    resposta = enviar_mensagem_chatbot(driver, PERGUNTA_RECOMENDACAO)

    print(f"   -> Texto da recomendação: {resposta['texto']}")
    print(f"   -> Livros recomendados nos cards: {resposta['titulos_recomendados']}")

    assert len(resposta["titulos_recomendados"]) >= 1, "O chatbot deveria retornar ao menos 1 card de livro recomendado."
    livro_principal = resposta["titulos_recomendados"][0]
    assert livro_principal in LIVROS_FICCAO_ESPERADOS, (
        f"Esperava recomendação de Ficção Científica {LIVROS_FICCAO_ESPERADOS}, mas obteve '{livro_principal}'"
    )

    concluir_cenario(f"Cenário 02 concluído: recomendação '{livro_principal}' personalizada para {NOME_CLIENTE_ESPERADO}!")


if __name__ == "__main__":
    executar_cenario(rodar)
