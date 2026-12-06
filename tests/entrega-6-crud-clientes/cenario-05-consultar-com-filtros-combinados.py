"""
ENTREGA 6 - CENÁRIO 05:
Consulta de clientes por um filtro isolado e por filtros combinados (nome, e-mail e status).
Requisitos: RF0024
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    filtrar_clientes,
    obter_clientes_listados,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Clientes da carga inicial.
# ==============================================================================
FILTRO_NOME = "Ana"
FILTRO_CPF = "20603897479"            # Ana Paula Souza
CODIGO_ESPERADO = "CLI002"
FILTRO_EMAIL = "ana.souza"
FILTRO_STATUS = "ATIVO"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 05: Consultar clientes com filtros (RF0024)")
    passo(f"1. Filtrando só pelo nome '{FILTRO_NOME}'")
    filtrar_clientes(driver, nome=FILTRO_NOME)
    listados = obter_clientes_listados(driver)
    print(f"   -> {len(listados)} cliente(s): {[c['nome'] for c in listados]}")
    assert listados, "Nenhum cliente encontrado pelo nome"
    assert all(FILTRO_NOME.lower() in c["nome"].lower() for c in listados), "Há cliente fora do filtro de nome"

    passo(f"2. Filtrando só pelo CPF {FILTRO_CPF}")
    filtrar_clientes(driver, cpf=FILTRO_CPF)
    listados = obter_clientes_listados(driver)
    print(f"   -> {len(listados)} cliente(s): {[c['codigo'] for c in listados]}")
    assert [c["codigo"] for c in listados] == [CODIGO_ESPERADO]

    passo(f"3. Combinando nome '{FILTRO_NOME}', e-mail '{FILTRO_EMAIL}' e status {FILTRO_STATUS}")
    filtrar_clientes(driver, nome=FILTRO_NOME, email=FILTRO_EMAIL, status=FILTRO_STATUS)
    listados = obter_clientes_listados(driver)
    print(f"   -> {len(listados)} cliente(s): {[(c['codigo'], c['status']) for c in listados]}")
    assert [c["codigo"] for c in listados] == [CODIGO_ESPERADO]
    assert listados[0]["status"] == FILTRO_STATUS

    passo("4. Combinando o mesmo nome com o status INATIVO: nenhum resultado")
    filtrar_clientes(driver, nome=FILTRO_NOME, email=FILTRO_EMAIL, status="INATIVO")
    listados = obter_clientes_listados(driver)
    print(f"   -> {len(listados)} cliente(s)")
    assert listados == []

    concluir_cenario("Filtros isolados e combinados devolveram os clientes esperados.")


if __name__ == "__main__":
    executar_cenario(rodar)
