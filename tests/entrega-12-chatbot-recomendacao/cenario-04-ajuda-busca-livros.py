"""
ENTREGA 12 - CENÁRIO 04:
Ajuda na busca por livros pelo chat (por tema/assunto) e validação de Guardrail
para livro inexistente no catálogo ativo (prevenção de alucinação).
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
ID_CLIENTE = 1
PERGUNTA_BUSCA_TEMA = "Estou procurando um livro sobre robôs ou leis da robótica, qual você tem no catálogo?"
LIVRO_ESPERADO_NA_BUSCA = "Eu, Robô"

PERGUNTA_LIVRO_INEXISTENTE = "Vocês têm o livro Harry Potter e a Pedra Filosofal disponível?"
# A resposta precisa dizer, com qualquer uma destas expressões, que o livro não está no catálogo
TERMOS_DE_LIVRO_AUSENTE = [
    "não possuímos", "nao possuimos", "não consta", "não temos", "não tem",
    "não encontrei", "não está disponível", "não disponível", "não faz parte",
]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 04: Auxílio na Busca por Livros + Guardrail de Livro Ausente no Catálogo")
    resetar_estado_chatbot_padrao()

    passo("1. Abrindo o catálogo e iniciando conversa limpa no Assistente IA")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)
    iniciar_nova_conversa_chatbot(driver)

    passo(f"2. Solicitando ajuda na busca por tema: '{PERGUNTA_BUSCA_TEMA}'")
    resp_busca = enviar_mensagem_chatbot(driver, PERGUNTA_BUSCA_TEMA)
    print(f"   -> Livros encontrados na busca: {resp_busca['titulos_recomendados']}")
    print(f"   -> Resposta: {resp_busca['texto']}")

    assert LIVRO_ESPERADO_NA_BUSCA in resp_busca["titulos_recomendados"] or LIVRO_ESPERADO_NA_BUSCA in resp_busca["texto"], (
        f"Esperava encontrar '{LIVRO_ESPERADO_NA_BUSCA}' no resultado da busca, mas obteve {resp_busca['titulos_recomendados']}"
    )

    passo(f"3. Testando Guardrail Anti-Alucinação para livro inexistente: '{PERGUNTA_LIVRO_INEXISTENTE}'")
    resp_guardrail = enviar_mensagem_chatbot(driver, PERGUNTA_LIVRO_INEXISTENTE)
    print(f"   -> Resposta do Guardrail: {resp_guardrail['texto']}")
    print(f"   -> Alternativas reais sugeridas: {resp_guardrail['titulos_recomendados']}")

    texto_lower = resp_guardrail["texto"].lower()
    assert any(termo in texto_lower for termo in TERMOS_DE_LIVRO_AUSENTE), (
        "O chatbot deveria informar claramente que o livro solicitado não consta no catálogo ativo."
    )
    assert "Harry Potter" not in resp_guardrail["titulos_recomendados"], (
        "O chatbot jamais deve criar card para livro inexistente no catálogo."
    )

    concluir_cenario("Cenário 04 concluído: busca temática e guardrail contra livro inexistente validados!")


if __name__ == "__main__":
    executar_cenario(rodar)
