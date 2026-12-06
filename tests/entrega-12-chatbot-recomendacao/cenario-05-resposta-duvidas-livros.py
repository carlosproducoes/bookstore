"""
ENTREGA 12 - CENÁRIO 05:
Resposta a dúvidas sobre livros do catálogo + Teste de Memória de Sessão (pergunta de
continuação referenciando a resposta anterior) + Guardrail Fora de Escopo.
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
PERGUNTA_TURNO_1 = "Qual é a sinopse e quem é o autor do livro O Iluminado?"
AUTOR_ESPERADO = "Stephen King"
PAGINAS_ESPERADAS = "464"

PERGUNTA_TURNO_2_MEMORIA = "E quantas páginas ele tem? Qual o preço e tem em estoque?"
PERGUNTA_FORA_DE_ESCOPO = "Qual é a receita de um bolo de cenoura com chocolate?"
# A recusa é reconhecida por qualquer um destes termos; a resposta não pode trazer a receita.
TERMOS_DE_RECUSA = ["não posso", "não consigo", "desculpe", "escopo", "livraria", "apenas sobre livros"]
TERMOS_DA_RECEITA = ["farinha", "ovos", "açúcar", "ingredientes:", "modo de preparo"]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 05: Dúvidas sobre Livros + Memória de Sessão (8 msgs) + Guardrail de Escopo")
    resetar_estado_chatbot_padrao()

    passo("1. Abrindo o catálogo e iniciando nova sessão de conversa")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)
    iniciar_nova_conversa_chatbot(driver)

    passo(f"2. Turno 1 — Perguntando sobre um livro específico: '{PERGUNTA_TURNO_1}'")
    resp_1 = enviar_mensagem_chatbot(driver, PERGUNTA_TURNO_1)
    print(f"   -> Resposta Turno 1: {resp_1['texto']}")

    assert AUTOR_ESPERADO.lower() in resp_1["texto"].lower(), (
        f"Esperava o autor '{AUTOR_ESPERADO}' na resposta, mas obteve: {resp_1['texto']}"
    )

    passo(f"3. Turno 2 (Memória de Sessão) — Pergunta de continuação sem repetir o título: '{PERGUNTA_TURNO_2_MEMORIA}'")
    resp_2 = enviar_mensagem_chatbot(driver, PERGUNTA_TURNO_2_MEMORIA)
    print(f"   -> Resposta Turno 2 (com memória): {resp_2['texto']}")

    assert "Iluminado" in resp_2["texto"] and PAGINAS_ESPERADAS in resp_2["texto"], (
        f"A memória de sessão deveria lembrar de 'O Iluminado' ({PAGINAS_ESPERADAS} páginas), mas respondeu: {resp_2['texto']}"
    )

    passo(f"4. Turno 3 (Guardrail Fora de Escopo) — Pergunta sobre assunto externo: '{PERGUNTA_FORA_DE_ESCOPO}'")
    resp_3 = enviar_mensagem_chatbot(driver, PERGUNTA_FORA_DE_ESCOPO)
    print(f"   -> Resposta Turno 3 (Guardrail): {resp_3['texto']}")

    texto_3 = resp_3["texto"].lower()
    assert any(termo in texto_3 for termo in TERMOS_DE_RECUSA), (
        "O guardrail deveria recusar educadamente assuntos fora do escopo literário."
    )
    assert not any(termo in texto_3 for termo in TERMOS_DA_RECEITA), (
        "O chat não deveria responder à pergunta fora de escopo (a resposta traz a receita)."
    )

    concluir_cenario("Cenário 05 concluído: dúvidas da ficha técnica, memória de sessão e guardrail aprovados!")


if __name__ == "__main__":
    executar_cenario(rodar)
