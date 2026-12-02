"""
ENTREGA 12 - CENÁRIO 01:
Demonstração da integração com a IA generativa escolhida (Ollama Fine-Tuned bookstation-v1
+ Fallback resiliente Gemini 2.5 Flash) e justificativa da escolha.
Requisitos: RNF0044 (Item 1, Critério 3.b)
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
    abrir_chatbot,
    abrir_modal_treinamento_ia,
    fechar_modal_treinamento_ia,
    iniciar_nova_conversa_chatbot,
    enviar_mensagem_chatbot,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
ID_CLIENTE = 1  # Carlos Silva
PERGUNTA_SAUDACAO = "Olá! Quero uma recomendação inicial de leitura do catálogo."
MODELO_ESPERADO_PREFIXO = "bookstation-v1"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 01: Integração com IA Generativa (Ollama bookstation-v1 + Fallback Gemini)")
    resetar_estado_chatbot_padrao()

    passo("1. Abrindo o catálogo da Livraria LES no perfil Cliente")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)

    passo("2. Abrindo o Assistente Literário IA e o painel de arquitetura/justificativa do modelo")
    abrir_chatbot(driver)
    metricas = abrir_modal_treinamento_ia(driver)

    print(f"   -> Versão ativa do dataset/modelo: {metricas['versao']}")
    print(f"   -> Vendas ENTREGUE incorporadas: {metricas['vendas']}")
    print(f"   -> Feedbacks consolidados: {metricas['feedbacks']}")
    print(f"   -> Dataset SFT gerado (.jsonl): {metricas['exemplos_sft']}")

    assert MODELO_ESPERADO_PREFIXO in metricas["versao"], (
        f"Esperava prefixo '{MODELO_ESPERADO_PREFIXO}' na versão do modelo, mas obteve '{metricas['versao']}'"
    )

    passo("3. Fechando o modal técnico e testando comunicação real com o motor de IA no chat")
    fechar_modal_treinamento_ia(driver)
    iniciar_nova_conversa_chatbot(driver)
    resposta = enviar_mensagem_chatbot(driver, PERGUNTA_SAUDACAO)

    print(f"   -> Motor que respondeu: {resposta['motor']}")
    print(f"   -> Resposta gerada: {resposta['texto'][:160]}...")
    print(f"   -> Livros exibidos em cards: {resposta['titulos_recomendados']}")

    assert len(resposta["texto"]) > 20, "A resposta da IA generativa não pode estar vazia."
    assert any(m in resposta["motor"] for m in ["Ollama", "Gemini"]), (
        f"Motor inesperado no badge da resposta: {resposta['motor']}"
    )

    concluir_cenario("Cenário 01 concluído: integração com IA Generativa demonstrada com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
