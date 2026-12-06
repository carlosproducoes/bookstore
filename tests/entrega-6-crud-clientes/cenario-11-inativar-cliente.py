"""
ENTREGA 6 - CENÁRIO 11:
Inativação do cadastro: o cliente não é apagado, continua na consulta com o status INATIVO.
Requisitos: RF0023
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    criar_cliente_de_teste,
    abrir_detalhes_do_cliente,
    confirmar_id,
    obter_mensagem,
    filtrar_clientes,
    obter_clientes_listados,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME = "Fernanda Teste Inativacao"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 11: Inativar cliente (RF0023)")
    passo(f"1. Preparando: cadastrando o cliente '{NOME}'")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']} (ATIVO)")

    passo("2. Abrindo os detalhes e clicando em 'Inativar cliente' (dois cliques para confirmar)")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    confirmar_id(driver, "btn-inactivate-customer")
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "inativado" in mensagem, f"Obteve: '{mensagem}' / erro: '{obter_mensagem(driver, 'error')}'"

    passo("3. Validando que o cliente continua na consulta, com o status INATIVO")
    filtrar_clientes(driver, cpf=cliente["cpf"])
    listados = obter_clientes_listados(driver)
    print(f"   -> {[(c['codigo'], c['status']) for c in listados]}")
    assert len(listados) == 1 and listados[0]["status"] == "INATIVO"

    passo("4. Validando o filtro por status INATIVO")
    filtrar_clientes(driver, cpf=cliente["cpf"], status="INATIVO")
    assert len(obter_clientes_listados(driver)) == 1
    filtrar_clientes(driver, cpf=cliente["cpf"], status="ATIVO")
    assert obter_clientes_listados(driver) == []

    concluir_cenario(f"Cliente {cliente['codigo']} inativado e mantido no cadastro.")


if __name__ == "__main__":
    executar_cenario(rodar)
