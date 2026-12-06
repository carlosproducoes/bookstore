"""
ENTREGA 6 - CENÁRIO 12:
Diferença entre inativar e excluir: só um cliente INATIVO pode ser excluído, e a exclusão
remove o cadastro de vez (ele some da consulta).
Requisitos: RF0023 (distinção entre inativação e exclusão)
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
    elemento_existe,
    obter_mensagem,
    filtrar_clientes,
    obter_clientes_listados,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME = "Gustavo Teste Exclusao"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 12: Excluir cliente (RF0023 (distinção entre inativação e exclusão))")
    passo(f"1. Preparando: cadastrando o cliente '{NOME}' (sem pedidos)")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']} (ATIVO)")

    passo("2. Validando que um cliente ATIVO não tem o botão de excluir, só o de inativar")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    assert elemento_existe(driver, "btn-inactivate-customer")
    assert not elemento_existe(driver, "btn-delete-customer"), "Cliente ATIVO não deveria poder ser excluído"

    passo("3. Inativando o cliente: o cadastro continua existindo")
    confirmar_id(driver, "btn-inactivate-customer")
    filtrar_clientes(driver, cpf=cliente["cpf"])
    assert [c["status"] for c in obter_clientes_listados(driver)] == ["INATIVO"]

    passo("4. Excluindo o cliente INATIVO (dois cliques para confirmar)")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    confirmar_id(driver, "btn-delete-customer")
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "excluído" in mensagem, f"Obteve: '{mensagem}' / erro: '{obter_mensagem(driver, 'error')}'"

    passo("5. Validando que o cliente não aparece mais na consulta")
    filtrar_clientes(driver, cpf=cliente["cpf"])
    listados = obter_clientes_listados(driver)
    print(f"   -> Clientes com o CPF: {len(listados)}")
    assert listados == []

    concluir_cenario("Inativar mantém o cadastro; excluir remove o cadastro.")


if __name__ == "__main__":
    executar_cenario(rodar)
