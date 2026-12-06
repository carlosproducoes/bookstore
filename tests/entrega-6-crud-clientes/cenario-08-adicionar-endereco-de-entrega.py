"""
ENTREGA 6 - CENÁRIO 08:
Inclusão de mais um endereço de entrega para o cliente, identificado por uma frase curta,
sem alterar os outros dados. O endereço incompleto é recusado.
Requisitos: RF0026, RN0023, RNF0034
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
    abrir_pagina,
    clicar_id,
    preencher_endereco,
    preencher_id,
    selecionar_id,
    obter_mensagem,
    obter_erros_dos_campos,
    linha_da_tabela_contem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME = "Bruno Teste Endereco"
ENDERECO_NOVO = {
    "identificacao": "Casa da praia", "cep": "11700000", "estado": "SP", "cidade": "Praia Grande",
    "bairro": "Boqueirão", "tipo_logradouro": "AVENUE", "tipo_residencia": "APARTMENT",
    "logradouro": "Avenida Castelo Branco", "numero": "500",
}
TIPO = "DELIVERY"  # RESIDENTIAL | DELIVERY | BILLING
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 08: Adicionar endereço de entrega (RF0026, RN0023, RNF0034)")
    passo(f"1. Preparando: cadastrando o cliente '{NOME}'")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']}")

    passo("2. Abrindo os endereços do cliente e tentando salvar um endereço em branco (RN0023)")
    abrir_pagina(driver, f"/admin/customers/{cliente['codigo']}/addresses")
    clicar_id(driver, "btn-new-address", espera=1.2)
    clicar_id(driver, "btn-save-address", espera=1.5)
    erros = obter_erros_dos_campos(driver) or [obter_mensagem(driver, "error")]
    print(f"   -> Erros: {erros}")
    assert any(erros), "O endereço em branco não foi recusado"

    passo(f"3. Cadastrando o endereço de entrega '{ENDERECO_NOVO['identificacao']}'")
    abrir_pagina(driver, f"/admin/customers/{cliente['codigo']}/addresses")
    clicar_id(driver, "btn-new-address", espera=1.2)
    selecionar_id(driver, "address-type", TIPO)
    preencher_endereco(driver, "address", ENDERECO_NOVO)
    preencher_id(driver, "address-notes", "Portaria 24 horas")
    clicar_id(driver, "btn-save-address", espera=1.5)

    passo("4. Validando o endereço novo na lista de endereços do cliente")
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert linha_da_tabela_contem(driver, ENDERECO_NOVO["identificacao"]), (
        f"Endereço não listado. Erro: '{obter_mensagem(driver, 'error')}'")

    concluir_cenario("Endereço de entrega adicionado sem alterar os demais dados do cliente.")


if __name__ == "__main__":
    executar_cenario(rodar)
