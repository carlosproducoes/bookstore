"""
ENTREGA 11 - CENÁRIO 01:
Consulta de uma categoria em um período válido, com valores mensais iguais
à soma das vendas ENTREGUE registradas na base.
Requisitos: RF0055, RNF0043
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
    obter_valores_mensais_no_grafico,
    obter_total_categoria,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Categorias: 1=Ficção Científica | 2=Fantasia | 3=Romance Policial | 8=Romance
# ==============================================================================
DATA_INICIO = "2026-01-01"
DATA_FIM = "2026-06-30"
ID_CATEGORIA = 1  # Ficção Científica

VALORES_MENSAIS_ESPERADOS = [282.40, 225.60, 348.40, 0, 250, 300]
TOTAL_CATEGORIA_ESPERADO = 1406.40
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 01: Consulta de 1 categoria em período válido (soma ENTREGUE)")

    passo("1. Abrindo o painel administrativo de Análise de Vendas")
    abrir_tela_analise_vendas(driver)

    passo(f"2. Informando período ({DATA_INICIO} a {DATA_FIM}) e selecionando a categoria ID={ID_CATEGORIA}")
    definir_periodo(driver, DATA_INICIO, DATA_FIM)
    selecionar_categorias(driver, [ID_CATEGORIA])

    passo("3. Consultando histórico de vendas e validando valores mensais no gráfico")
    consultar_grafico(driver)

    valores_mensais = obter_valores_mensais_no_grafico(driver, ID_CATEGORIA)
    total_categoria = obter_total_categoria(driver, ID_CATEGORIA)

    print(f"   -> Valores mensais plotados no gráfico: {valores_mensais}")
    print(f"   -> Soma total da categoria no período: R$ {total_categoria:.2f}")

    assert valores_mensais == VALORES_MENSAIS_ESPERADOS, (
        f"Esperado {VALORES_MENSAIS_ESPERADOS}, mas obteve {valores_mensais}"
    )
    assert total_categoria == TOTAL_CATEGORIA_ESPERADO, (
        f"Esperado R$ {TOTAL_CATEGORIA_ESPERADO:.2f}, mas obteve R$ {total_categoria:.2f}"
    )

    concluir_cenario("Cenário 01 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
