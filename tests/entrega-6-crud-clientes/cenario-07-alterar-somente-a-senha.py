"""
ENTREGA 6 - CENÁRIO 07:
Alteração só da senha, em formulário próprio, sem mexer nos outros dados cadastrais.
A regra de senha forte vale também aqui.
Requisitos: RF0028, RNF0031, RNF0032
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
    focar_id,
    preencher_id,
    clicar_id,
    obter_mensagem,
    texto_da_pagina,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME = "Helena Teste Senha"
SENHA_FRACA = "12345678"
SENHA_NOVA = "NovaSenha#2026"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 07: Alterar somente a senha (RF0028, RNF0031, RNF0032)")
    passo(f"1. Preparando: cadastrando o cliente '{NOME}'")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']}")

    passo(f"2. Tentando trocar a senha por uma senha fraca ('{SENHA_FRACA}')")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    focar_id(driver, "sec-senha")
    preencher_id(driver, "password", SENHA_FRACA)
    preencher_id(driver, "confirmation", SENHA_FRACA)
    clicar_id(driver, "btn-save-password", espera=1.5)
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert "A senha deve ter 8 caracteres" in erro, f"Esperava erro de senha fraca, obteve: '{erro}'"

    passo("3. Trocando por uma senha forte, com a confirmação igual")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    preencher_id(driver, "password", SENHA_NOVA)
    preencher_id(driver, "confirmation", SENHA_NOVA)
    clicar_id(driver, "btn-save-password", espera=1.5)
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "Senha alterada" in mensagem, f"Obteve: '{mensagem}' / erro: '{obter_mensagem(driver, 'error')}'"

    passo("4. Validando que os outros dados do cliente não mudaram")
    abrir_detalhes_do_cliente(driver, cliente["codigo"])
    texto = texto_da_pagina(driver)
    assert NOME in texto and cliente["email"] in texto

    concluir_cenario("Senha alterada sem alterar os demais dados cadastrais.")


if __name__ == "__main__":
    executar_cenario(rodar)
