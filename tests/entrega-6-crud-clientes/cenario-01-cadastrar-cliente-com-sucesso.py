"""
ENTREGA 6 - CENÁRIO 01:
Cadastro de cliente com todos os dados obrigatórios. O endereço residencial é usado
também como endereço de entrega e de cobrança, e o cliente recebe um código único.
Requisitos: RF0021, RN0021, RN0022, RN0026, RNF0035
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
    filtrar_clientes,
    obter_clientes_listados,
    abrir_detalhes_do_cliente,
    focar_id,
    texto_da_pagina,
)

# ==============================================================================
# ⚙️ CONFIGURAÇÕES DO CENÁRIO (Altere aqui se o professor pedir na apresentação!)
# CPF e e-mail são gerados a cada execução, para o cenário poder rodar várias vezes.
# ==============================================================================
NOME = "Mariana Teste Cadastro"
SENHA = "Senha@123"
TIPOS_DE_ENDERECO_ESPERADOS = ["Residencial", "Entrega", "Cobrança"]
# ==============================================================================


def rodar(driver):
    titulo_cenario("CENÁRIO 01: Cadastrar cliente com sucesso (RF0021, RN0021, RN0022, RN0026, RNF0035)")
    cliente = {"nome": NOME, "cpf": gerar_cpf(), "email": gerar_email("mariana")}

    passo(f"1. Preenchendo o cadastro completo de {NOME} (CPF {cliente['cpf']})")
    cadastrar_cliente(driver, cliente, senha=SENHA)

    passo("2. Validando a mensagem de sucesso")
    mensagem = obter_mensagem(driver, "success")
    print(f"   -> Mensagem: {mensagem}")
    assert "cadastrado" in mensagem, f"Esperava mensagem de cadastro, obteve: '{mensagem}' / erro: '{obter_mensagem(driver, 'error')}'"

    passo("3. Consultando o cliente pelo CPF e validando o código único gerado (RNF0035)")
    filtrar_clientes(driver, cpf=cliente["cpf"])
    listados = obter_clientes_listados(driver)
    assert len(listados) == 1, f"Esperava 1 cliente com o CPF, obteve {len(listados)}"
    codigo = listados[0]["codigo"]
    print(f"   -> Código gerado: {codigo} | Status: {listados[0]['status']}")
    assert codigo, "O cliente foi cadastrado sem código"
    assert listados[0]["status"] == "ATIVO"

    passo("4. Abrindo os detalhes e validando os endereços residencial, de entrega e de cobrança (RN0021, RN0022)")
    abrir_detalhes_do_cliente(driver, codigo)
    focar_id(driver, "sec-enderecos")
    texto = texto_da_pagina(driver).upper()  # os tipos aparecem em etiquetas com letras maiúsculas
    for tipo in TIPOS_DE_ENDERECO_ESPERADOS:
        assert tipo.upper() in texto, f"Endereço do tipo '{tipo}' não aparece nos detalhes do cliente"
    print(f"   -> Endereços encontrados: {', '.join(TIPOS_DE_ENDERECO_ESPERADOS)}")

    concluir_cenario(f"Cliente {codigo} cadastrado com código único e os três tipos de endereço.")


if __name__ == "__main__":
    executar_cenario(rodar)
