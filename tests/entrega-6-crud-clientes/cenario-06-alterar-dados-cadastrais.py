"""
ENTREGA 6 - CENÁRIO 06:
Alteração dos dados cadastrais de um cliente (nome e telefone).
Requisitos: RF0022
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
    clicar_id,
    preencher_nome,
    obter_mensagem,
    texto_da_pagina,
    focar_id,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME_ORIGINAL = "Roberto Teste Alteracao"
NOME_NOVO = "Roberto Alterado da Silva"
DDD_NOVO = "21"
TELEFONE_NOVO = "912345678"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 06: Alterar dados cadastrais (RF0022)")
    passo(f"1. Preparando: cadastrando o cliente '{NOME_ORIGINAL}'")
    cliente = criar_cliente_de_teste(driver, NOME_ORIGINAL)
    print(f"   -> Cliente {cliente['codigo']}")

    passo("2. Abrindo os detalhes e clicando em 'Editar dados'")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    clicar_id(driver, "btn-edit-customer", espera=1.2)

    passo(f"3. Alterando o nome para '{NOME_NOVO}' e o telefone para ({DDD_NOVO}) {TELEFONE_NOVO}")
    preencher_nome(driver, "name", NOME_NOVO)
    preencher_nome(driver, "ddd", DDD_NOVO)
    preencher_nome(driver, "phoneNumber", TELEFONE_NOVO)
    clicar_id(driver, "btn-save-customer", espera=1.5)

    passo("4. Validando a mensagem e os dados novos na tela de detalhes")
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "Dados atualizados" in mensagem, f"Obteve: '{mensagem}' / erro: '{obter_mensagem(driver, 'error')}'"
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    focar_id(driver, "sec-dados")
    texto = texto_da_pagina(driver)
    assert NOME_NOVO in texto, "O nome novo não aparece nos detalhes"
    assert TELEFONE_NOVO[-4:] in texto, "O telefone novo não aparece nos detalhes"
    assert NOME_ORIGINAL not in texto

    concluir_cenario(f"Dados do cliente {cliente['codigo']} alterados.")


if __name__ == "__main__":
    executar_cenario(rodar)
