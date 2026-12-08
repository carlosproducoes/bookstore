"""
ENTREGA 11 - CENÁRIO 02:
Comparação entre duas ou mais categorias no período.
Requisitos: RF0055
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    garantir_pedido_18_em_transporte,
    abrir_tela_analise_vendas,
    definir_periodo,
    selecionar_categorias,
    consultar_grafico,
    obter_quantidade_linhas_grafico,
    obter_total_geral,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Categorias: 1=Ficção Científica | 2=Fantasia | 3=Romance Policial | 8=Romance
# ==============================================================================
DATA_INICIO = "2026-01-01"
DATA_FIM = "2026-06-30"
CATEGORIAS_PARA_COMPARAR = [1, 2, 8]  # Ficção Científica, Fantasia e Romance

TOTAL_GERAL_ESPERADO = 3235.60
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 02: Comparação entre duas ou mais categorias no período (RF0055)")
    garantir_pedido_18_em_transporte()

    passo("1. Abrindo o painel administrativo de Análise de Vendas")
    abrir_tela_analise_vendas(driver)

    passo(f"2. Selecionando período ({DATA_INICIO} a {DATA_FIM}) e categorias {CATEGORIAS_PARA_COMPARAR}")
    definir_periodo(driver, DATA_INICIO, DATA_FIM)
    selecionar_categorias(driver, CATEGORIAS_PARA_COMPARAR)

    passo("3. Consultando histórico para comparar as curvas no gráfico")
    consultar_grafico(driver)

    qtd_linhas = obter_quantidade_linhas_grafico(driver)
    total_geral = obter_total_geral(driver)

    print(f"   -> Quantidade de curvas simultâneas no gráfico: {qtd_linhas}")
    print(f"   -> Valor total consolidado das categorias: R$ {total_geral:.2f}")

    assert qtd_linhas == len(CATEGORIAS_PARA_COMPARAR), (
        f"Esperado {len(CATEGORIAS_PARA_COMPARAR)} linhas no gráfico, obtido {qtd_linhas}"
    )
    assert total_geral == TOTAL_GERAL_ESPERADO, (
        f"Esperado R$ {TOTAL_GERAL_ESPERADO:.2f}, obtido R$ {total_geral:.2f}"
    )

    concluir_cenario("Cenário 02 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
