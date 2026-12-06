"""
ENTREGA 6 - CENÁRIO 02:
Tentativa de cadastro sem preencher os dados obrigatórios: o sistema não grava e mostra
o erro junto de cada campo.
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
    abrir_cadastro_de_cliente,
    clicar_id,
    obter_erros_dos_campos,
    endereco_atual,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
ERROS_ESPERADOS = [
    "Informe o nome.",
    "Selecione o gênero.",
    "Informe a data de nascimento.",
    "Informe o CPF.",
    "Informe o e-mail.",
    "Selecione o tipo de telefone.",
    "Informe o DDD.",
    "Informe o número do telefone.",
    "Informe a senha.",
]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 02: Cadastro sem dados obrigatórios (RN0026)")
    passo("1. Abrindo o cadastro de cliente e salvando sem preencher nada")
    abrir_cadastro_de_cliente(driver)
    clicar_id(driver, "btn-save-customer", espera=1.5)

    passo("2. Validando que o sistema ficou no formulário e mostrou o erro junto de cada campo")
    erros = obter_erros_dos_campos(driver)
    print(f"   -> {len(erros)} erros exibidos: {erros}")
    for esperado in ERROS_ESPERADOS:
        assert esperado in erros, f"Erro esperado não exibido: '{esperado}'"
    assert "/admin/customers" in endereco_atual(driver)

    concluir_cenario("Cadastro recusado: todos os dados obrigatórios foram exigidos.")


if __name__ == "__main__":
    executar_cenario(rodar)
