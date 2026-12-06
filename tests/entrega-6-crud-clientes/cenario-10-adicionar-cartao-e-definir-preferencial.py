"""
ENTREGA 6 - CENÁRIO 10:
Cadastro de dois cartões de crédito para o cliente e troca do cartão preferencial.
O cartão com número inválido é recusado.
Requisitos: RF0027, RN0024, RN0025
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
    preencher_id,
    selecionar_texto_id,
    marcar_id,
    obter_mensagem,
    texto_da_linha,
    clicar_botao_da_linha,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# Os números são de teste (válidos pelo dígito verificador, sem cartão real).
# ==============================================================================
NOME = "Diego Teste Cartao"
NOME_IMPRESSO = "DIEGO T CARTAO"
CARTAO_1 = {"numero": "5555555555554444", "bandeira": "Mastercard", "codigo": "123"}
CARTAO_2 = {"numero": "4111111111111111", "bandeira": "Visa", "codigo": "456"}
NUMERO_INVALIDO = "1234567890123456"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 10: Adicionar cartões e definir o preferencial (RF0027, RN0024, RN0025)")
    def cartao_na_lista(final):
        """Texto do cartão na lista, em maiúsculas e sem o texto do botão 'Definir como preferencial'."""
        return texto_da_linha(driver, final).upper().replace("DEFINIR COMO PREFERENCIAL", "")

    def cadastrar_cartao(codigo_cliente, numero, bandeira, codigo_seguranca, preferencial):
        abrir_pagina(driver, f"/admin/customers/{codigo_cliente}/cards")
        clicar_id(driver, "btn-new-card", espera=1.2)
        preencher_id(driver, "card-number", numero)
        selecionar_texto_id(driver, "card-brand", bandeira)
        preencher_id(driver, "card-printed-name", NOME_IMPRESSO)
        preencher_id(driver, "card-security-code", codigo_seguranca)
        marcar_id(driver, "preferred1", preferencial)
        clicar_id(driver, "btn-save-card", espera=1.5)

    passo(f"1. Preparando: cadastrando o cliente '{NOME}'")
    cliente = criar_cliente_de_teste(driver, NOME)
    codigo = cliente["codigo"]
    print(f"   -> Cliente {codigo}")

    passo(f"2. Tentando cadastrar um cartão com número inválido ({NUMERO_INVALIDO}) (RN0024)")
    cadastrar_cartao(codigo, NUMERO_INVALIDO, CARTAO_1["bandeira"], "123", True)
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert "Número de cartão inválido" in erro, f"Esperava erro de número inválido, obteve: '{erro}'"

    passo(f"3. Cadastrando o cartão {CARTAO_1['bandeira']} como preferencial (RN0025: bandeira cadastrada)")
    cadastrar_cartao(codigo, CARTAO_1["numero"], CARTAO_1["bandeira"], CARTAO_1["codigo"], True)
    final_1 = CARTAO_1["numero"][-4:]
    linha = cartao_na_lista(final_1)
    print(f"   -> {linha!r}")
    assert CARTAO_1["bandeira"].upper() in linha and "PREFERENCIAL" in linha, f"Erro: '{obter_mensagem(driver, 'error')}'"

    passo(f"4. Cadastrando o cartão {CARTAO_2['bandeira']}, sem marcar como preferencial")
    cadastrar_cartao(codigo, CARTAO_2["numero"], CARTAO_2["bandeira"], CARTAO_2["codigo"], False)
    final_2 = CARTAO_2["numero"][-4:]
    linha = cartao_na_lista(final_2)
    assert CARTAO_2["bandeira"].upper() in linha and "PREFERENCIAL" not in linha

    passo(f"5. Definindo o cartão final {final_2} como preferencial")
    clicar_botao_da_linha(driver, final_2, "Definir como preferencial")

    passo("6. Validando que só o segundo cartão ficou como preferencial")
    assert "PREFERENCIAL" in cartao_na_lista(final_2), "O segundo cartão não ficou preferencial"
    assert "PREFERENCIAL" not in cartao_na_lista(final_1), "O primeiro cartão continua preferencial"

    concluir_cenario("Dois cartões cadastrados e o preferencial trocado.")


if __name__ == "__main__":
    executar_cenario(rodar)
