"""
ENTREGA 8 - CENÁRIO 08:
Bloqueio do uso desnecessário de cupons: quando um cupom de troca sozinho já cobre a compra,
o sistema não aceita um segundo cupom junto com ele, avisa o cliente e mantém só o cupom necessário.
Requisitos: RN0036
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
    entrar_como_cliente,
    garantir_cupom_de_troca,
    esvaziar_carrinho,
    adicionar_livro_ao_carrinho,
    ir_para_o_pagamento,
    obter_resumo_do_pagamento,
    selecionar_cupom_de_troca,
    obter_erro_geral_do_pagamento,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# O cenário usa dois cupons de troca disponíveis do cliente: um MAIOR que a compra e um MENOR.
# Se algum não existir, ele mesmo gera pelo fluxo de troca do sistema (compra, entrega, troca e
# recebimento). A compra não é finalizada, então os cupons continuam disponíveis para repetir.
# ==============================================================================
CLIENTE_ID = 1                       # CLI001 Carlos Silva
LIVRO_ID = 12                        # A Revolução dos Bichos (R$ 21,00 + frete SP R$ 10,00 = R$ 31,00)
VALOR_MINIMO_DO_CUPOM_MAIOR = 40.00  # sozinho, precisa cobrir a compra
LIVRO_DA_TROCA_MAIOR = 11            # livro trocado para gerar o cupom maior, se preciso
QUANTIDADE_DA_TROCA_MAIOR = 2        # 2 x R$ 24,00 = cupom de R$ 48,00
VALOR_MINIMO_DO_CUPOM_MENOR = 10.00
VALOR_MAXIMO_DO_CUPOM_MENOR = 30.00  # sozinho, não cobre a compra
LIVRO_DA_TROCA_MENOR = 12            # livro trocado para gerar o cupom menor, se preciso (R$ 21,00)
MENSAGEM_ESPERADA = "uso desnecessário de cupons"
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 08: Bloqueio do uso desnecessário de cupons de troca (RN0036)")

    passo("1. Preparando: um cupom de troca maior que a compra e um menor")
    entrar_como_cliente(driver, CLIENTE_ID)
    maior = garantir_cupom_de_troca(driver, VALOR_MINIMO_DO_CUPOM_MAIOR, LIVRO_DA_TROCA_MAIOR, QUANTIDADE_DA_TROCA_MAIOR)
    menor = garantir_cupom_de_troca(driver, VALOR_MINIMO_DO_CUPOM_MENOR, LIVRO_DA_TROCA_MENOR,
                                    valor_maximo=VALOR_MAXIMO_DO_CUPOM_MENOR)
    print(f"   -> Cupom maior: {maior['codigo']} de {reais(maior['valor'])}")
    print(f"   -> Cupom menor: {menor['codigo']} de {reais(menor['valor'])}")

    passo("2. Levando um livro para o pagamento")
    esvaziar_carrinho(driver)
    adicionar_livro_ao_carrinho(driver, LIVRO_ID)
    ir_para_o_pagamento(driver)
    total = obter_resumo_do_pagamento(driver)["total_a_pagar"]
    print(f"   -> Total da compra: {reais(total)}")
    assert maior["valor"] >= total > menor["valor"], "Ajuste as configurações: o cupom maior deve cobrir a compra e o menor não"

    passo(f"3. Marcando só o cupom menor ({reais(menor['valor'])}): aceito, ainda falta pagar")
    selecionar_cupom_de_troca(driver, menor["codigo"])
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Descontos {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])}")
    assert resumo["descontos"] == menor["valor"], "O cupom menor sozinho deveria ser aceito"
    assert MENSAGEM_ESPERADA not in obter_erro_geral_do_pagamento(driver)

    passo(f"4. Marcando também o cupom maior ({reais(maior['valor'])}): o menor passa a ser desnecessário")
    selecionar_cupom_de_troca(driver, maior["codigo"])
    aviso = obter_erro_geral_do_pagamento(driver)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Aviso: '{aviso}'")
    print(f"   -> Descontos {reais(resumo['descontos'])} (soma dos dois seria {reais(menor['valor'] + maior['valor'])})")
    assert MENSAGEM_ESPERADA in aviso, f"O sistema deveria avisar do uso desnecessário de cupons, mas mostrou: '{aviso}'"
    assert resumo["descontos"] == maior["valor"], \
        f"Só o cupom necessário deveria valer ({reais(maior['valor'])}), mas o desconto foi {reais(resumo['descontos'])}"

    passo("5. Desmarcando o cupom menor: o maior sozinho é aceito, sem aviso")
    selecionar_cupom_de_troca(driver, menor["codigo"], marcado=False)
    aviso = obter_erro_geral_do_pagamento(driver)
    resumo = obter_resumo_do_pagamento(driver)
    print(f"   -> Descontos {reais(resumo['descontos'])} | total a pagar {reais(resumo['total_a_pagar'])}")
    assert MENSAGEM_ESPERADA not in aviso, f"Não deveria haver aviso com um só cupom: '{aviso}'"
    assert resumo["descontos"] == maior["valor"] and resumo["total_a_pagar"] == 0

    concluir_cenario(f"Compra de {reais(total)}: cupom de {reais(maior['valor'])} aceito sozinho; "
                     f"junto com o de {reais(menor['valor'])}, o sistema bloqueou o cupom desnecessário.")


if __name__ == "__main__":
    executar_cenario(rodar)
