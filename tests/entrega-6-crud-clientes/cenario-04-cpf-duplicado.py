"""
ENTREGA 6 - CENÁRIO 04:
Tentativa de cadastrar um cliente com o CPF de um cliente que já existe.
Requisitos: RN0026
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    gerar_email,
    cadastrar_cliente,
    obter_mensagem,
    filtrar_clientes,
    obter_clientes_listados,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
CPF_JA_CADASTRADO = "20603897479"  # Ana Paula Souza (CLI002), da carga inicial
NOME = "Cliente Duplicado"
ERRO_ESPERADO = "CPF ou e-mail já cadastrado"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 04: CPF duplicado (RN0026)")
    passo(f"1. Tentando cadastrar '{NOME}' com o CPF {CPF_JA_CADASTRADO}, que já existe")
    cadastrar_cliente(driver, {"nome": NOME, "cpf": CPF_JA_CADASTRADO, "email": gerar_email("duplicado")})

    passo("2. Validando a mensagem de erro")
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert ERRO_ESPERADO in erro, f"Esperava '{ERRO_ESPERADO}', obteve: '{erro}'"

    passo("3. Validando que continua existindo só um cliente com esse CPF")
    filtrar_clientes(driver, cpf=CPF_JA_CADASTRADO)
    listados = obter_clientes_listados(driver)
    print(f"   -> Clientes com o CPF: {[c['nome'] for c in listados]}")
    assert len(listados) == 1 and listados[0]["nome"] != NOME

    concluir_cenario("Cadastro com CPF duplicado foi recusado.")


if __name__ == "__main__":
    executar_cenario(rodar)
