"""
ENTREGA 11 - CENÁRIO 05:
Compra com status diferente de ENTREGUE não contabilizada no gráfico.
Requisitos: RF0055 (Critério 3.d: somente compras ENTREGUE entram no cálculo)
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
    abrir_pagina,
    obter_texto_id,
    pausar,
    abrir_tela_analise_vendas,
    definir_periodo,
    selecionar_categorias,
    consultar_grafico,
    obter_total_categoria,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Em Junho/2026 existem na base:
# - Pedido #15 (ENTREGUE, Ficção Científica, R$ 300,00)       -> DEVE entrar
# - Pedido #16 (APROVADA, Ficção Científica, R$ 200,00)       -> NÃO deve entrar
# - Pedido #17 (REPROVADA, Fantasia, R$ 150,00)               -> NÃO deve entrar
# - Pedido #18 (EM TRANSPORTE, Fantasia, R$ 200,00)           -> NÃO deve entrar
# ==============================================================================
DATA_INICIO = "2026-06-01"
DATA_FIM = "2026-06-30"
CATEGORIAS = [1, 2]  # 1 = Ficção Científica, 2 = Fantasia

TOTAL_ESPERADO_FICCAO_JUNHO = 300.00
TOTAL_ESPERADO_FANTASIA_JUNHO = 0.00
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 05: Compras com status diferente de ENTREGUE não contabilizadas")
    garantir_pedido_18_em_transporte()

    passo("1. Abrindo a lista de pedidos (/admin/orders) para evidenciar os pedidos de Junho/2026 != ENTREGUE")
    abrir_pagina(driver, "/admin/orders", espera=1.8)

    status_16 = obter_texto_id(driver, "admin-order-status-16")
    status_17 = obter_texto_id(driver, "admin-order-status-17")
    status_18 = obter_texto_id(driver, "admin-order-status-18")
    print(f"   -> Pedido #16: {status_16} (Ficção Científica, R$ 200,00)")
    print(f"   -> Pedido #17: {status_17} (Fantasia, R$ 150,00)")
    print(f"   -> Pedido #18: {status_18} (Fantasia, R$ 200,00)")

    assert status_16 == "APROVADA"
    assert status_17 == "REPROVADA"
    assert status_18 == "EM TRANSPORTE"
    pausar(2.0)

    passo(f"2. Consultando o gráfico em Junho/2026 ({DATA_INICIO} a {DATA_FIM}) para Ficção Científica e Fantasia")
    abrir_tela_analise_vendas(driver)
    definir_periodo(driver, DATA_INICIO, DATA_FIM)
    selecionar_categorias(driver, CATEGORIAS)
    consultar_grafico(driver)

    total_ficcao = obter_total_categoria(driver, 1)
    total_fantasia = obter_total_categoria(driver, 2)

    print(f"   -> Ficção Científica contabilizado: R$ {total_ficcao:.2f} (Apenas Pedido #15 ENTREGUE)")
    print(f"   -> Fantasia contabilizado: R$ {total_fantasia:.2f} (Pedidos #17 e #18 ignorados)")

    assert total_ficcao == TOTAL_ESPERADO_FICCAO_JUNHO, (
        f"Esperado R$ {TOTAL_ESPERADO_FICCAO_JUNHO:.2f} para Ficção, obtido R$ {total_ficcao:.2f}"
    )
    assert total_fantasia == TOTAL_ESPERADO_FANTASIA_JUNHO, (
        f"Esperado R$ {TOTAL_ESPERADO_FANTASIA_JUNHO:.2f} para Fantasia, obtido R$ {total_fantasia:.2f}"
    )

    concluir_cenario("Cenário 05 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
