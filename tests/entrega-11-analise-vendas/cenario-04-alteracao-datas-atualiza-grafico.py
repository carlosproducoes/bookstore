"""
ENTREGA 11 - CENÁRIO 04:
Alteração da data de início ou de fim resultando em um novo resultado no gráfico.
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
    obter_meses_no_eixo_x,
    obter_total_geral,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CATEGORIAS = [1, 2]  # Ficção Científica e Fantasia

# 1ª Consulta (Semestre completo: Jan a Jun/2026)
PERIODO_1_INICIO = "2026-01-01"
PERIODO_1_FIM = "2026-06-30"
TOTAL_ESPERADO_PERIODO_1 = 2698.20

# 2ª Consulta (Recorte menor: Mar a Mai/2026)
PERIODO_2_INICIO = "2026-03-01"
PERIODO_2_FIM = "2026-05-31"
MESES_ESPERADOS_PERIODO_2 = ["03/2026", "04/2026", "05/2026"]
TOTAL_ESPERADO_PERIODO_2 = 1083.50
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 04: Alteração da data de início/fim atualizando o gráfico")
    garantir_pedido_18_em_transporte()

    passo(f"1. Consultando período inicial ({PERIODO_1_INICIO} a {PERIODO_1_FIM})")
    abrir_tela_analise_vendas(driver)
    definir_periodo(driver, PERIODO_1_INICIO, PERIODO_1_FIM)
    selecionar_categorias(driver, CATEGORIAS)
    consultar_grafico(driver)

    meses_antes = obter_meses_no_eixo_x(driver)
    total_antes = obter_total_geral(driver)
    print(f"   -> Meses exibidos: {meses_antes} | Total = R$ {total_antes:.2f}")
    assert total_antes == TOTAL_ESPERADO_PERIODO_1

    passo(f"2. Alterando as datas para {PERIODO_2_INICIO} até {PERIODO_2_FIM} e consultando novamente")
    definir_periodo(driver, PERIODO_2_INICIO, PERIODO_2_FIM)
    consultar_grafico(driver)

    meses_depois = obter_meses_no_eixo_x(driver)
    total_depois = obter_total_geral(driver)
    print(f"   -> Novos meses no gráfico: {meses_depois} | Novo Total = R$ {total_depois:.2f}")

    assert meses_depois == MESES_ESPERADOS_PERIODO_2, (
        f"Esperado {MESES_ESPERADOS_PERIODO_2}, obtido {meses_depois}"
    )
    assert total_depois == TOTAL_ESPERADO_PERIODO_2, (
        f"Esperado R$ {TOTAL_ESPERADO_PERIODO_2:.2f}, obtido R$ {total_depois:.2f}"
    )

    concluir_cenario("Cenário 04 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
