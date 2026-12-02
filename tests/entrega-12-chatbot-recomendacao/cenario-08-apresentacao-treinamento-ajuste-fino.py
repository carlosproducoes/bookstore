"""
ENTREGA 12 - CENÁRIO 08:
Apresentação do Treinamento / Ajuste Fino Contínuo: dados utilizados (vendas ENTREGUE +
feedbacks RLHF + preferências), exportação do dataset SFT (fine_tuning_dataset.jsonl) e
comprovação de que um feedback negativo seguido de retreino altera a recomendação do modelo.
Requisitos: RNF0044 (Item 3, Critério 3.c)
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
    executar_retreinamento_ia_no_modal,
    fechar_modal_treinamento_ia,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
ID_CLIENTE = 1  # Carlos Silva
PERGUNTA_RECOMENDACAO = "Recomende o melhor livro para o meu perfil neste momento."
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 08: Treinamento / Fine-Tuning Contínuo Incorporando Novos Feedbacks")
    resetar_estado_chatbot_padrao()

    passo("1. Obtendo a recomendação inicial para Carlos Silva antes do novo feedback")
    abrir_catalogo_como_cliente(driver, ID_CLIENTE)
    iniciar_nova_conversa_chatbot(driver)
    resp_antes = enviar_mensagem_chatbot(driver, PERGUNTA_RECOMENDACAO)
    livro_antes = resp_antes["titulos_recomendados"][0]
    print(f"   -> Recomendação ANTES do feedback/retreino: {resp_antes['titulos_recomendados']}")

    passo(f"2. Avaliando a recomendação de '{livro_antes}' como '👎 Não útil' (penalização RLHF)")
    avaliar_ultima_resposta_chatbot(driver, "UNHELPFUL")

    passo("3. Abrindo o painel '🧠 Fine-Tuning', inspecionando o dataset SFT (.jsonl) e consolidando os novos dados")
    metricas_antes = abrir_modal_treinamento_ia(driver)
    print(f"   -> Versão anterior: {metricas_antes['versao']} | Exemplos: {metricas_antes['exemplos_sft']}")

    metricas_depois = executar_retreinamento_ia_no_modal(driver)
    print(f"   -> Nova versão consolidada: {metricas_depois['versao']}")
    print(f"   -> Exemplos no fine_tuning_dataset.jsonl: {metricas_depois['exemplos_sft']}")

    assert metricas_depois["versao"] != metricas_antes["versao"], (
        "O ciclo de consolidação deveria incrementar a versão do dataset/modelo."
    )
    assert "[CATÁLOGO ATIVO]" in metricas_depois["previa_jsonl"] and "[DADOS DO CLIENTE]" in metricas_depois["previa_jsonl"], (
        "A prévia do fine_tuning_dataset.jsonl deve conter os blocos estruturados [DADOS DO CLIENTE] e [CATÁLOGO ATIVO]."
    )

    passo("4. Fechando o modal e pedindo nova recomendação para comprovar que o livro rejeitado não é mais sugerido")
    fechar_modal_treinamento_ia(driver)
    resp_depois = enviar_mensagem_chatbot(driver, PERGUNTA_RECOMENDACAO)
    livro_depois = resp_depois["titulos_recomendados"][0]
    print(f"   -> Recomendação DEPOIS da atualização: {resp_depois['titulos_recomendados']}")

    assert livro_depois != livro_antes, (
        f"Após rejeitar '{livro_antes}' com 👎, o sistema deveria recomendar outro livro do catálogo, mas manteve '{livro_depois}'"
    )

    concluir_cenario(
        f"Cenário 08 concluído: após feedback 👎 e Fine-Tuning, a recomendação principal mudou de '{livro_antes}' para '{livro_depois}'!"
    )


if __name__ == "__main__":
    executar_cenario(rodar)
