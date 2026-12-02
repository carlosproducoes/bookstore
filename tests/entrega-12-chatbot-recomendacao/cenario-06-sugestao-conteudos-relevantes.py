"""
ENTREGA 12 - CENÁRIO 06:
Sugestão de conteúdos relevantes e trilhas de leitura pelo chatbot.
Requisitos: RNF0044 (Item 2)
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
# ==============================================================================
ID_CLIENTE = 2  # Ana Paula Souza
LIVRO_BASE = "O Senhor dos Anéis: A Sociedade do Anel"
PERGUNTA_CONTEUDO_RELEVANTE = (
    f"Gostei muito de {LIVRO_BASE}. Que outros conteúdos relevantes ou trilha de leitura semelhante você sugere?"
)
SUGESTOES_RELACIONADAS_ESPERADAS = ["O Hobbit", "Percy Jackson e o Ladrão de Raios"]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 06: Sugestão de Conteúdos Relevantes e Trilha de Leitura")
    resetar_estado_chatbot_padrao()

    passo("1. Abrindo o catálogo como cliente e iniciando conversa limpa no Chatbot")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)
    iniciar_nova_conversa_chatbot(driver)

    passo(f"2. Solicitando sugestão de conteúdos complementares a partir de '{LIVRO_BASE}'")
    resposta = enviar_mensagem_chatbot(driver, PERGUNTA_CONTEUDO_RELEVANTE)

    print(f"   -> Resposta de trilha de leitura: {resposta['texto']}")
    print(f"   -> Obras complementares sugeridas: {resposta['titulos_recomendados']}")

    encontrou_relacionado = any(
        titulo in resposta["titulos_recomendados"] or titulo in resposta["texto"]
        for titulo in SUGESTOES_RELACIONADAS_ESPERADAS
    )
    assert encontrou_relacionado, (
        f"Esperava sugestão de conteúdo relacionado entre {SUGESTOES_RELACIONADAS_ESPERADAS}, "
        f"mas obteve {resposta['titulos_recomendados']}"
    )

    concluir_cenario("Cenário 06 concluído: trilha de conteúdos relevantes sugerida com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
