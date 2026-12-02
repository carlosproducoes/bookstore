"""
ENTREGA 12 - CENÁRIO 07:
Avaliação de respostas como Útil (👍 HELPFUL) ou Não Útil (👎 UNHELPFUL),
com demonstração do feedback registrado no banco e no painel de métricas.
Requisitos: RNF0044 (Item 3, Critério 3.d)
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
    avaliar_ultima_resposta_chatbot,
    abrir_modal_treinamento_ia,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
ID_CLIENTE = 1
PERGUNTA_1 = "Me recomende um livro de Ficção Científica para leitura esta semana."
PERGUNTA_2 = "Qual livro de Romance clássico vocês têm?"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 07: Avaliação de Respostas (👍 Útil / 👎 Não Útil) com Persistência")
    resetar_estado_chatbot_padrao()

    passo("1. Abrindo o catálogo como cliente e iniciando conversa no Chatbot")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)
    iniciar_nova_conversa_chatbot(driver)

    passo("2. Enviando primeira pergunta e avaliando a resposta como '👍 Útil' (HELPFUL)")
    enviar_mensagem_chatbot(driver, PERGUNTA_1)
    avaliada_1 = avaliar_ultima_resposta_chatbot(driver, "HELPFUL")
    print(f"   -> Status gravado na mensagem 1: {avaliada_1['feedback']}")
    assert avaliada_1["feedback"] == "HELPFUL", f"Esperava feedback HELPFUL, obteve {avaliada_1['feedback']}"

    passo("3. Enviando segunda pergunta e avaliando a resposta como '👎 Não útil' (UNHELPFUL)")
    enviar_mensagem_chatbot(driver, PERGUNTA_2)
    avaliada_2 = avaliar_ultima_resposta_chatbot(driver, "UNHELPFUL")
    print(f"   -> Status gravado na mensagem 2: {avaliada_2['feedback']}")
    assert avaliada_2["feedback"] == "UNHELPFUL", f"Esperava feedback UNHELPFUL, obteve {avaliada_2['feedback']}"

    passo("4. Abrindo o modal '🧠 Fine-Tuning' para comprovar a contabilização dos feedbacks registrados")
    metricas = abrir_modal_treinamento_ia(driver)
    print(f"   -> Total de feedbacks registrados no banco: {metricas['feedbacks']}")
    print(f"   -> Contador do gatilho automático (a cada 5): {metricas['progresso_auto_retreino']}")

    assert "8 👍" in metricas["feedbacks"] and "2 👎" in metricas["feedbacks"], (
        f"Esperava '8 👍 / 2 👎' contabilizados, mas obteve '{metricas['feedbacks']}'"
    )

    concluir_cenario("Cenário 07 concluído: feedbacks 👍 e 👎 registrados e contabilizados com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
