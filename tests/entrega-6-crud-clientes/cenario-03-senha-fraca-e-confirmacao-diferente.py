"""
ENTREGA 6 - CENÁRIO 03:
A senha precisa ter 8 caracteres, letra maiúscula, minúscula e caractere especial, e a
confirmação precisa ser igual. Nos dois casos o cliente não é cadastrado.
Requisitos: RNF0031, RNF0032
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    gerar_cpf,
    gerar_email,
    cadastrar_cliente,
    obter_mensagem,
    obter_codigo_do_cliente,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# A senha forte tem 8+ caracteres, maiúscula, minúscula e caractere especial.
# ==============================================================================
NOME = "Paulo Teste Senha"
SENHA_FRACA = "abc123"
SENHA_FORTE = "Senha@123"
CONFIRMACAO_DIFERENTE = "Senha@124"
ERRO_SENHA_FRACA = "A senha deve ter 8 caracteres"
ERRO_CONFIRMACAO = "As senhas não conferem"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 03: Senha fraca e confirmação diferente (RNF0031, RNF0032)")
    cliente = {"nome": NOME, "cpf": gerar_cpf(), "email": gerar_email("paulo")}

    passo(f"1. Tentando cadastrar com a senha fraca '{SENHA_FRACA}' (RNF0031)")
    cadastrar_cliente(driver, cliente, senha=SENHA_FRACA)
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert ERRO_SENHA_FRACA in erro, f"Esperava erro de senha fraca, obteve: '{erro}'"

    passo("2. Tentando cadastrar com senha forte e confirmação diferente (RNF0032)")
    cadastrar_cliente(driver, cliente, senha=SENHA_FORTE, confirmacao=CONFIRMACAO_DIFERENTE)
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert ERRO_CONFIRMACAO in erro, f"Esperava erro de confirmação, obteve: '{erro}'"

    passo("3. Validando que o cliente não foi cadastrado")
    codigo = obter_codigo_do_cliente(driver, cliente["cpf"])
    assert codigo == "", f"O cliente foi cadastrado mesmo com senha inválida: {codigo}"
    print("   -> Nenhum cliente com esse CPF na consulta")

    concluir_cenario("Senha fraca e confirmação diferente foram recusadas.")


if __name__ == "__main__":
    executar_cenario(rodar)
