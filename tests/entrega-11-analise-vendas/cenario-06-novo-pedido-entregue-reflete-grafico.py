"""
ENTREGA 11 - CENÁRIO 06:
Compra que passa a ENTREGUE dentro do período refletida na consulta seguinte.
Requisitos: RF0055, RF0039, RN0040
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
    clicar_id,
    focar_id,
    pausar,
    obter_texto_id,
    abrir_tela_analise_vendas,
    definir_periodo,
    selecionar_categorias,
    consultar_grafico,
    obter_valores_mensais_no_grafico,
    obter_total_categoria,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Pedido #18: Data 20/06/2026 | Categoria: Fantasia (ID=2) | Valor: R$ 200,00
# ==============================================================================
DATA_INICIO = "2026-01-01"
DATA_FIM = "2026-06-30"
CATEGORIAS = [1, 2]  # 1 = Ficção Científica, 2 = Fantasia
ID_CATEGORIA_PEDIDO = 2  # Fantasia
ID_PEDIDO_EM_TRANSPORTE = 18

VALOR_JUNHO_ANTES_ENTREGA = 0
VALOR_JUNHO_APOS_ENTREGA = 200
TOTAL_FANTASIA_APOS_ENTREGA = 1491.80
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 06: Compra que passa a ENTREGUE refletida na consulta seguinte")
    garantir_pedido_18_em_transporte()

    try:
        passo(f"1. Consultando o gráfico ANTES da entrega do Pedido #{ID_PEDIDO_EM_TRANSPORTE}")
        abrir_tela_analise_vendas(driver)
        definir_periodo(driver, DATA_INICIO, DATA_FIM)
        selecionar_categorias(driver, CATEGORIAS)
        consultar_grafico(driver)

        valores_fantasia_antes = obter_valores_mensais_no_grafico(driver, ID_CATEGORIA_PEDIDO)
        valor_junho_antes = valores_fantasia_antes[5]
        print(f"   -> Fantasia em 06/2026 ANTES da entrega: R$ {valor_junho_antes:.2f}")
        assert valor_junho_antes == VALOR_JUNHO_ANTES_ENTREGA
        pausar(2.0)

        passo(f"2. Abrindo /admin/orders e evidenciando a linha do Pedido #{ID_PEDIDO_EM_TRANSPORTE} com status 'EM TRANSPORTE'")
        abrir_pagina(driver, "/admin/orders", espera=1.5)
        focar_id(driver, f"admin-order-row-{ID_PEDIDO_EM_TRANSPORTE}", espera=2.5)

        passo(f"3. Clicando no botão 'Confirmar Entrega (ENTREGUE)' do Pedido #{ID_PEDIDO_EM_TRANSPORTE}")
        clicar_id(driver, f"btn-deliver-{ID_PEDIDO_EM_TRANSPORTE}", espera=2.5)

        passo(f"4. Evidenciando na tela o novo status 'ENTREGUE' do Pedido #{ID_PEDIDO_EM_TRANSPORTE}")
        status_el = focar_id(driver, f"admin-order-status-{ID_PEDIDO_EM_TRANSPORTE}", espera=2.5)
        novo_status = status_el.text
        print(f"   -> Novo status do Pedido #{ID_PEDIDO_EM_TRANSPORTE}: {novo_status}")
        assert novo_status == "ENTREGUE"
        pausar(2.0)

        passo("5. Retornando ao gráfico para verificar a atualização imediata na consulta seguinte")
        clicar_id(driver, "btn-admin-sales-analytics", espera=2.5)
        focar_id(driver, "salesLineChart", espera=2.0)

        valores_fantasia_depois = obter_valores_mensais_no_grafico(driver, ID_CATEGORIA_PEDIDO)
        valor_junho_depois = valores_fantasia_depois[5]
        total_fantasia_depois = obter_total_categoria(driver, ID_CATEGORIA_PEDIDO)

        print(f"   -> Fantasia em 06/2026 APÓS a entrega: R$ {valor_junho_depois:.2f}")
        print(f"   -> Novo Total acumulado de Fantasia: R$ {total_fantasia_depois:.2f}")

        assert valor_junho_depois == VALOR_JUNHO_APOS_ENTREGA
        assert total_fantasia_depois == TOTAL_FANTASIA_APOS_ENTREGA

        concluir_cenario("Cenário 06 concluído com sucesso!")
    finally:
        # Restaura o Pedido #18 para EM TRANSPORTE caso queira rodar o teste novamente depois
        garantir_pedido_18_em_transporte()


if __name__ == "__main__":
    executar_cenario(rodar)
