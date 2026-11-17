"""
ENTREGA 11 - CENÁRIO 03:
Apresentação do resultado em gráfico de linhas, com valores em reais agrupados por mês.
Requisitos: RNF0043 (Gráfico de linhas, agrupamento mensal MM/AAAA e valores em R$)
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
    selecionar_categorias,
    consultar_grafico,
    obter_tipo_grafico,
    obter_meses_no_eixo_x,
    obter_titulo_eixo_vertical,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
DATA_INICIO = "2026-01-01"
DATA_FIM = "2026-06-30"
CATEGORIAS = [1, 2]

TIPO_GRAFICO_ESPERADO = "line"
MESES_ESPERADOS_EIXO_X = ["01/2026", "02/2026", "03/2026", "04/2026", "05/2026", "06/2026"]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 03: Gráfico de linhas com valores em Reais (R$) agrupados por mês (RNF0043)")

    passo("1. Abrindo o painel e consultando as categorias no primeiro semestre de 2026")
    abrir_tela_analise_vendas(driver)
    definir_periodo(driver, DATA_INICIO, DATA_FIM)
    selecionar_categorias(driver, CATEGORIAS)
    consultar_grafico(driver)

    passo("2. Validando tipo do gráfico ('line'), eixo horizontal (MM/AAAA) e eixo vertical (R$)")
    tipo_grafico = obter_tipo_grafico(driver)
    meses_eixo_x = obter_meses_no_eixo_x(driver)
    titulo_eixo_y = obter_titulo_eixo_vertical(driver)

    print(f"   -> Tipo do componente gráfico: '{tipo_grafico}'")
    print(f"   -> Meses agrupados no eixo X: {meses_eixo_x}")
    print(f"   -> Unidade de medida no eixo Y: '{titulo_eixo_y}'")

    assert tipo_grafico == TIPO_GRAFICO_ESPERADO, (
        f"Esperado gráfico do tipo '{TIPO_GRAFICO_ESPERADO}', obtido '{tipo_grafico}'"
    )
    assert meses_eixo_x == MESES_ESPERADOS_EIXO_X, (
        f"Meses esperados {MESES_ESPERADOS_EIXO_X}, obtidos {meses_eixo_x}"
    )
    assert "R$" in titulo_eixo_y, f"O eixo vertical deve indicar valores em Reais (R$): {titulo_eixo_y}"

    concluir_cenario("Cenário 03 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
