"""
ENTREGA 8 - CENÁRIO 03:
Compra de um cliente sem cartão: durante o pagamento ele cadastra um novo endereço de entrega e um
novo cartão, marcando para salvar no perfil. Depois da compra, os dois constam no cadastro do cliente.
Requisitos: RF0034, RF0035, RF0036, RN0023, RN0024, RN0025
"""
import sys
from pathlib import Path
sys.path.insert(0, str(Path(__file__).resolve().parents[2]))

from tests.base import (
    executar_cenario,
    titulo_cenario,
    passo,
    concluir_cenario,
    reais,
    criar_cliente_de_teste,
    entrar_como_cliente_pelo_nome,
    esvaziar_carrinho,
    adicionar_livro_ao_carrinho,
    ir_para_o_pagamento,
    enderecos_de_entrega_no_pagamento,
    cartoes_do_pagamento,
    elemento_existe,
    obter_resumo_do_pagamento,
    cadastrar_endereco_no_pagamento,
    cadastrar_cartao_no_pagamento,
    obter_mensagem,
    obter_erros_dos_campos,
    finalizar_compra,
    obter_pedido_finalizado,
    abrir_meus_pedidos,
    texto_do_pedido,
    abrir_pagina,
    linha_da_tabela_contem,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# O cenário cadastra um cliente novo a cada execução (sem cartão), por isso pode ser repetido.
# O número do cartão é de teste (válido pelo dígito verificador, sem cartão real).
# ==============================================================================
NOME = "Paula Teste Compra"
LIVRO_ID = 10                   # Percy Jackson e o Ladrão de Raios
NOVO_ENDERECO = {
    "identificacao": "Casa de Praia", "cep": "20040002", "estado": "RJ", "cidade": "Rio de Janeiro",
    "bairro": "Centro", "tipo_logradouro": "AVENUE", "tipo_residencia": "APARTMENT",
    "logradouro": "Avenida Rio Branco", "numero": "250",
}
FRETE_ESPERADO = 20.00          # entrega fora de SP
NOVO_CARTAO = {"numero": "5555555555554444", "bandeira": "Mastercard", "nome": "PAULA T COMPRA", "codigo": "321"}
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 03: Compra com novo endereço e novo cartão salvos no perfil (RF0035, RF0036, RN0023, RN0024)")

    passo(f"1. Preparando: cadastrando o cliente '{NOME}' (sem cartão de crédito)")
    cliente = criar_cliente_de_teste(driver, NOME)
    print(f"   -> Cliente {cliente['codigo']}")

    passo("2. Entrando como o novo cliente e levando um livro para o pagamento")
    entrar_como_cliente_pelo_nome(driver, NOME)
    esvaziar_carrinho(driver)
    livro = adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    enderecos_antes = enderecos_de_entrega_no_pagamento(driver)
    frete_antes = obter_resumo_do_pagamento(driver)["frete"]
    print(f"   -> Endereços de entrega no perfil: {len(enderecos_antes)} | frete {reais(frete_antes)}")
    assert cartoes_do_pagamento(driver) == [] and elemento_existe(driver, "checkout-no-cards"), \
        "O cliente novo não deveria ter cartão"

    passo(f"3. Cadastrando o novo endereço de entrega '{NOVO_ENDERECO['identificacao']}', salvando no perfil")
    cadastrar_endereco_no_pagamento(driver, NOVO_ENDERECO, salvar_no_perfil=True)
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem.splitlines()[-1] if mensagem else ''}")
    assert "Endereço de entrega cadastrado" in mensagem, f"Erros: {obter_erros_dos_campos(driver)}"
    enderecos = enderecos_de_entrega_no_pagamento(driver)
    assert len(enderecos) == len(enderecos_antes) + 1
    escolhido = [e for e in enderecos if e["selecionado"]]
    assert escolhido and NOVO_ENDERECO["identificacao"] in escolhido[0]["texto"], "O novo endereço não ficou selecionado"
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Frete recalculado para {NOVO_ENDERECO['estado']}: {reais(resumo['frete'])}")
    assert resumo["frete"] == FRETE_ESPERADO, f"Frete esperado {reais(FRETE_ESPERADO)}, obteve {reais(resumo['frete'])}"

    passo(f"4. Cadastrando o novo cartão {NOVO_CARTAO['bandeira']} com o total da compra, salvando no perfil")
    cadastrar_cartao_no_pagamento(driver, NOVO_CARTAO, salvar_no_perfil=True)
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem.splitlines()[-1] if mensagem else ''}")
    assert "Cartão adicionado" in mensagem, f"Erros: {obter_erros_dos_campos(driver)}"
    final = NOVO_CARTAO["numero"][-4:]
    cartoes = cartoes_do_pagamento(driver)
    assert len(cartoes) == 1 and final in cartoes[0]["texto"], f"Cartões na tela: {cartoes}"
    resumo = obter_resumo_do_pagamento(driver)
    assert resumo["nos_cartoes"] == resumo["total_a_pagar"] and resumo["falta_distribuir"] == 0

    passo("5. Finalizando a compra")
    finalizar_compra(driver)
    pedido = obter_pedido_finalizado(driver)
    assert pedido, f"A compra não foi registrada: '{obter_mensagem(driver, 'error')}'"
    print(f"   -> Pedido #{pedido['numero']} registrado ({pedido['status']})")
    abrir_meus_pedidos(driver)
    texto = texto_do_pedido(driver, pedido["numero"])
    assert livro["titulo"] in texto and f"Entrega: {NOVO_ENDERECO['identificacao']}" in texto

    passo("6. Validando no cadastro do cliente que o endereço foi incorporado ao perfil")
    abrir_pagina(driver, f"/admin/customers/{cliente['codigo']}/addresses?role=ADMIN")
    assert linha_da_tabela_contem(driver, NOVO_ENDERECO["identificacao"]), "O novo endereço não está no perfil"

    passo("7. Validando no cadastro do cliente que o cartão foi incorporado ao perfil")
    abrir_pagina(driver, f"/admin/customers/{cliente['codigo']}/cards?role=ADMIN")
    assert linha_da_tabela_contem(driver, final), "O novo cartão não está no perfil"

    concluir_cenario(f"Pedido #{pedido['numero']}: endereço e cartão cadastrados na compra e salvos no perfil de {cliente['codigo']}.")


if __name__ == "__main__":
    executar_cenario(rodar)
