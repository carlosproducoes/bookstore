"""
ENTREGA 6 - CENÁRIO 09:
Todo cliente precisa ter ao menos um endereço de cobrança: o sistema recusa a exclusão
do único endereço de cobrança.
Requisitos: RN0021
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
    confirmar_botao_da_linha,
    obter_mensagem,
    linha_da_tabela_contem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# ==============================================================================
NOME = "Carla Teste Cobranca"
TIPO_DO_ENDERECO = "Cobrança"
ERRO_ESPERADO = "O cliente deve manter ao menos um endereço"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 09: Não excluir o único endereço de cobrança (RN0021)")
    passo(f"1. Preparando: cadastrando o cliente '{NOME}' (um endereço de cada tipo)")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']}")

    passo("2. Abrindo os endereços e tentando excluir o único endereço de cobrança")
    abrir_pagina(driver, f"/admin/customers/{cliente['codigo']}/addresses")
    confirmar_botao_da_linha(driver, TIPO_DO_ENDERECO, "Excluir")

    passo("3. Validando a mensagem de erro e que o endereço continua na lista")
    erro = obter_mensagem(driver, "error")
    print(f"   -> Mensagem: {erro}")
    assert ERRO_ESPERADO in erro, f"Esperava '{ERRO_ESPERADO}', obteve: '{erro}'"
    assert linha_da_tabela_contem(driver, TIPO_DO_ENDERECO), "O endereço de cobrança foi excluído"

    concluir_cenario("A exclusão do único endereço de cobrança foi recusada.")


if __name__ == "__main__":
    executar_cenario(rodar)
