"""
ENTREGA 11 - CENÁRIO 07:
Acesso ao gráfico permitido ao administrador e negado a outros perfis.
Requisitos: Critério 3.b / 4.e (Restrição de acesso ao perfil Administrador)
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    abrir_pagina,
    clicar_id,
    elemento_esta_visivel,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
ROTA_INICIAR_COMO_CLIENTE = "/simulate/start-customer"
ROTA_GRAFICO_VENDAS = "/admin/analytics/sales"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 07: Acesso permitido ao Administrador e negado a outros perfis")

    passo("1. Iniciando navegação com perfil CLIENTE")
    abrir_pagina(driver, ROTA_INICIAR_COMO_CLIENTE, espera=1.5)

    passo("2. Tentando acessar a rota do gráfico (/admin/analytics/sales) como CLIENTE (DEVE BLOQUEAR - 403)")
    abrir_pagina(driver, ROTA_GRAFICO_VENDAS, espera=2.2)

    bloqueado = elemento_esta_visivel(driver, "access-denied-admin")
    assert bloqueado, "A tela de bloqueio 403 deveria ser exibida para o perfil Cliente!"
    print("   -> Acesso negado (HTTP 403) exibido corretamente para o perfil Cliente.")

    passo("3. Alternando para o perfil ADMINISTRADOR e acessando o gráfico (DEVE PERMITIR)")
    clicar_id(driver, "btn-switch-to-admin", espera=2.2)

    grafico_visivel = elemento_esta_visivel(driver, "salesLineChart")
    assert grafico_visivel, "O gráfico deveria estar visível para o perfil Administrador!"
    print("   -> Acesso liberado e gráfico renderizado para o perfil Administrador.")

    concluir_cenario("Cenário 07 concluído com sucesso!")


if __name__ == "__main__":
    executar_cenario(rodar)
