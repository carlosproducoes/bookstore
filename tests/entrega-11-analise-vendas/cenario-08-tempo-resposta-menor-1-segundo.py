"""
ENTREGA 11 - CENÁRIO 08:
Tempo de resposta da consulta de até 1 segundo.
Requisitos: RNF0011 (Toda consulta de usuário deve ter resposta em no máximo 1 segundo / 1000 ms)
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    abrir_tela_analise_vendas,
    definir_periodo,
    selecionar_todas_as_categorias,
    consultar_grafico,
    obter_tempo_resposta_ms,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
DATA_INICIO = "2026-01-01"
DATA_FIM = "2026-06-30"
LIMITE_MAXIMO_MS = 1000  # 1 segundo = 1000 ms (RNF0011)
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 08: Tempo de resposta da consulta de até 1 segundo (RNF0011)")

    passo("1. Abrindo o painel e selecionando TODAS as categorias no período completo")
    abrir_tela_analise_vendas(driver)
    definir_periodo(driver, DATA_INICIO, DATA_FIM)
    selecionar_todas_as_categorias(driver)

    passo("2. Executando a consulta e aferindo o tempo de resposta em milissegundos")
    consultar_grafico(driver, espera=1.2)

    tempo_ms = obter_tempo_resposta_ms(driver)
    print(f"   -> Tempo de resposta da consulta: {tempo_ms} ms (Limite RNF0011: <= {LIMITE_MAXIMO_MS} ms)")

    assert tempo_ms <= LIMITE_MAXIMO_MS, (
        f"Tempo da consulta ({tempo_ms} ms) ultrapassou o limite de {LIMITE_MAXIMO_MS} ms!"
    )

    concluir_cenario("Cenário 08 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
