"""
Central Interativa de Apresentação (Selenium).
Mantém o navegador Chrome aberto entre os cenários e recarrega o código do arquivo
a cada execução (permitindo alterar valores no VS Code durante a apresentação).
"""
import importlib.util
import subprocess
import sys
from pathlib import Path

RAIZ_PROJETO = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(RAIZ_PROJETO))

from tests.base import (
    abrir_navegador,
    fechar_navegador,
    definir_velocidade,
    obter_velocidade,
)

PASTA_ENTREGA_12 = Path(__file__).resolve().parent / "entrega-12-chatbot-recomendacao"
PASTA_ENTREGA_11 = Path(__file__).resolve().parent / "entrega-11-analise-vendas"
PASTA_ENTREGA_6 = Path(__file__).resolve().parent / "entrega-6-crud-clientes"
PASTA_ENTREGA_8 = Path(__file__).resolve().parent / "entrega-8-criacao-pedido"
PASTA_ENTREGA_10 = Path(__file__).resolve().parent / "entrega-10-vendas-e-trocas"

CENARIOS_ENTREGA_6 = {
    "1": ("cenario-01-cadastrar-cliente-com-sucesso.py",
          "Cadastrar cliente com sucesso [RF0021, RN0021, RN0022, RN0026, RNF0035]"),
    "2": ("cenario-02-cadastro-sem-dados-obrigatorios.py",
          "Cadastro sem dados obrigatórios [RN0026]"),
    "3": ("cenario-03-senha-fraca-e-confirmacao-diferente.py",
          "Senha fraca e confirmação diferente [RNF0031, RNF0032]"),
    "4": ("cenario-04-cpf-duplicado.py",
          "CPF duplicado [RN0026]"),
    "5": ("cenario-05-consultar-com-filtros-combinados.py",
          "Consultar clientes com filtros isolados e combinados [RF0024]"),
    "6": ("cenario-06-alterar-dados-cadastrais.py",
          "Alterar dados cadastrais [RF0022]"),
    "7": ("cenario-07-alterar-somente-a-senha.py",
          "Alterar somente a senha [RF0028, RNF0031, RNF0032]"),
    "8": ("cenario-08-adicionar-endereco-de-entrega.py",
          "Adicionar endereço de entrega [RF0026, RN0023, RNF0034]"),
    "9": ("cenario-09-manter-endereco-de-cobranca.py",
          "Não excluir o único endereço de cobrança [RN0021]"),
    "10": ("cenario-10-adicionar-cartao-e-definir-preferencial.py",
           "Adicionar cartões e definir o preferencial [RF0027, RN0024, RN0025]"),
    "11": ("cenario-11-inativar-cliente.py",
           "Inativar cliente: continua na consulta como INATIVO [RF0023]"),
    "12": ("cenario-12-excluir-cliente.py",
           "Excluir cliente: diferença entre inativar e excluir [RF0023]"),
    "13": ("cenario-13-consultar-transacoes-do-cliente.py",
           "Consultar transações do cliente [RF0025]"),
}

CENARIOS_ENTREGA_8 = {
    "1": ("cenario-01-carrinho-com-varios-livros-e-quantidades.py",
          "Carrinho com vários livros: quantidade, alteração e exclusão [RF0031, RF0032, RN0031]"),
    "2": ("cenario-02-compra-com-endereco-e-cartao-cadastrados.py",
          "Compra com endereço e cartão já cadastrados [RF0033, RF0034, RF0035, RF0036, RF0038]"),
    "3": ("cenario-03-compra-com-novo-endereco-e-novo-cartao.py",
          "Compra com novo endereço e novo cartão [RF0034, RF0035, RF0036, RN0023, RN0024, RN0025]"),
    "4": ("cenario-04-pagamento-com-mais-de-um-cartao.py",
          "Pagamento com mais de um cartão (mínimo de R$ 10,00 em cada) [RF0036, RN0034]"),
    "5": ("cenario-05-cartao-e-cupom-com-menos-de-dez-reais.py",
          "Cartão e cupom: menos de R$ 10,00 no cartão só com cupom [RF0037, RN0033, RN0034, RN0035]"),
    "6": ("cenario-06-cupons-acima-do-valor-geram-cupom-de-troca.py",
          "Cupom acima do valor da compra gera cupom de troca [RF0037, RN0036]"),
    "7": ("cenario-07-pedido-registrado-apos-finalizar.py",
          "Pedido registrado após finalizar (EM PROCESSAMENTO não aparece na tela) [RF0038]"),
    "8": ("cenario-08-bloqueio-de-cupom-desnecessario.py",
          "Bloqueio do uso desnecessário de cupons de troca [RN0036]"),
}

CENARIOS_ENTREGA_10 = {
    "1": ("cenario-01-compra-aprovada-com-um-cartao.py",
          "Compra aprovada com um cartão e baixa no estoque [RF0031, RF0033, RF0034, RF0035, RF0036, RF0038, RF0053, RN0028, RN0037, RN0038]"),
    "2": ("cenario-02-dois-cartoes-e-minimo-de-dez-reais.py",
          "Dois cartões e mínimo de R$ 10,00 por cartão [RF0036, RN0034, RN0038]"),
    "3": ("cenario-03-cupom-promocional-e-cartao-abaixo-de-dez-reais.py",
          "Cupom promocional e cartão abaixo de R$ 10,00 [RF0037, RN0033, RN0035]"),
    "4": ("cenario-04-cupom-de-troca-maior-que-a-compra.py",
          "Cupom de troca maior que a compra gera novo cupom [RF0037, RN0036]"),
    "5": ("cenario-05-compra-reprovada-sem-baixa-de-estoque.py",
          "Compra reprovada sem baixa de estoque [RF0053, RN0028, RN0037, RN0038]"),
    "6": ("cenario-06-expiracao-do-bloqueio-no-carrinho.py",
          "Expiração do bloqueio dos itens no carrinho [RN0044, RN0045, RNF0042]"),
    "7": ("cenario-07-fluxo-do-administrador-ate-entregue.py",
          "Administrador: despacho e confirmação de entrega [RF0039, RF0040, RN0039, RN0040]"),
    "8": ("cenario-08-troca-bloqueada-em-pedido-nao-entregue.py",
          "Troca bloqueada em pedido não entregue [RN0043]"),
    "9": ("cenario-09-troca-de-um-item-e-da-compra-inteira.py",
          "Troca de um item e da compra inteira [RF0041, RN0041, RN0043]"),
    "10": ("cenario-10-fluxo-completo-da-troca.py",
          "Fluxo completo da troca até o cupom e o estoque [RF0041, RF0042, RF0043, RF0044, RF0045, RF0054, RN0041, RN0042, RN0046]"),
    "11": ("cenario-11-uso-do-cupom-de-troca-em-nova-compra.py",
          "Uso do cupom de troca em nova compra [RF0037, RF0045]"),
}

CENARIOS_ENTREGA_12 = {
    "1": (
        "cenario-01-demonstracao-integracao-ia.py",
        "Demonstração da integração com a IA Generativa (Ollama bookstation-v1 + Fallback Gemini) [RNF0044]",
    ),
    "2": (
        "cenario-02-recomendacao-personalizada-cliente.py",
        "Recomendação personalizada coerente com histórico ENTREGUE e preferências [RNF0044]",
    ),
    "3": (
        "cenario-03-recomendacoes-distintas-clientes.py",
        "Recomendações diferentes para dois clientes com históricos distintos [Critério 5]",
    ),
    "4": (
        "cenario-04-ajuda-busca-livros.py",
        "Ajuda na busca por livros pelo chat + Guardrail para livro inexistente [RNF0044]",
    ),
    "5": (
        "cenario-05-resposta-duvidas-livros.py",
        "Dúvidas da ficha técnica + Memória de Sessão (8 msgs) + Guardrail fora de escopo [RNF0044]",
    ),
    "6": (
        "cenario-06-sugestao-conteudos-relevantes.py",
        "Sugestão de conteúdos relevantes e trilha de leitura pelo chatbot [RNF0044]",
    ),
    "7": (
        "cenario-07-avaliacao-feedback-util-nao-util.py",
        "Avaliação de resposta como 👍 Útil ou 👎 Não útil com registro persistente [Critério 3.d]",
    ),
    "8": (
        "cenario-08-apresentacao-treinamento-ajuste-fino.py",
        "Treinamento / Fine-Tuning contínuo (dataset SFT .jsonl + pesos alterando recomendação) [Critério 3.c]",
    ),
}

CENARIOS_ENTREGA_11 = {
    "1": (
        "cenario-01-consulta-uma-categoria-periodo.py",
        "Consulta de 1 categoria em período válido (= soma ENTREGUE) [RF0055]",
    ),
    "2": (
        "cenario-02-comparacao-multiplas-categorias.py",
        "Comparação simultânea entre 2 ou mais categorias [RF0055]",
    ),
    "3": (
        "cenario-03-validacao-grafico-linhas-reais-mes.py",
        "Resultado em gráfico de linhas, em Reais (R$), agrupado por mês [RNF0043]",
    ),
    "4": (
        "cenario-04-alteracao-datas-atualiza-grafico.py",
        "Alteração da data de início ou fim atualizando o gráfico [RF0055]",
    ),
    "5": (
        "cenario-05-status-diferente-entregue-ignorado.py",
        "Compras com status diferente de ENTREGUE não contabilizadas [Critério 3.d]",
    ),
    "6": (
        "cenario-06-novo-pedido-entregue-reflete-grafico.py",
        "Compra que passa a ENTREGUE refletida na consulta seguinte [RF0039/RF0055]",
    ),
    "7": (
        "cenario-07-controle-acesso-admin-vs-cliente.py",
        "Acesso permitido ao Administrador e negado (403) ao Cliente [Critério 3.b]",
    ),
    "8": (
        "cenario-08-tempo-resposta-menor-1-segundo.py",
        "Tempo de resposta da consulta de até 1 segundo (<= 1000 ms) [RNF0011]",
    ),
}


# Entregas do menu: número -> (pasta, título, cenários). A ordem é a da tecla [E].
ENTREGAS = {
    "12": (PASTA_ENTREGA_12, "CHATBOT DE RECOMENDAÇÃO COM IA GENERATIVA (ENTREGA 12)", CENARIOS_ENTREGA_12),
    "11": (PASTA_ENTREGA_11, "ANÁLISE DE VENDAS - GRÁFICO POR CATEGORIA (ENTREGA 11)", CENARIOS_ENTREGA_11),
    "6": (PASTA_ENTREGA_6, "CRUD COMPLETO DE CLIENTES (ENTREGA 6)", CENARIOS_ENTREGA_6),
    "8": (PASTA_ENTREGA_8, "CRIAÇÃO DE PEDIDO (ENTREGA 8)", CENARIOS_ENTREGA_8),
    "10": (PASTA_ENTREGA_10, "VENDAS ELETRÔNICAS E TROCAS (ENTREGA 10)", CENARIOS_ENTREGA_10),
}


def navegador_esta_ativo(driver) -> bool:
    if driver is None:
        return False
    try:
        _ = driver.window_handles
        return len(driver.window_handles) > 0
    except Exception:
        return False


def garantir_navegador_aberto(driver):
    if not navegador_esta_ativo(driver):
        print("\n🌐 Abrindo o navegador Google Chrome...")
        return abrir_navegador()
    return driver


def carregar_e_rodar_cenario(driver, numero: str, entrega: str = "12"):
    pasta, _, mapa = ENTREGAS[entrega]
    nome_arquivo, _ = mapa[numero]
    caminho_arquivo = pasta / nome_arquivo

    spec = importlib.util.spec_from_file_location(f"entrega_{entrega}_cenario_{numero}", caminho_arquivo)
    modulo = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(modulo)
    modulo.rodar(driver)


def exibir_menu(entrega_ativa: str):
    vel = obter_velocidade()
    nome_vel = "Rápido (0.5x)" if vel < 0.8 else ("Lento (1.5x)" if vel > 1.2 else "Normal (1.0x)")
    pasta, titulo, mapa = ENTREGAS[entrega_ativa]
    nome_pasta = pasta.name

    print("\n" + "=" * 84)
    print(f" 🎓 CENTRAL DE APRESENTAÇÃO - {titulo}")
    print(f" 🌐 Navegador: PERSISTENTE (não fecha ao final)  |  ⏱️ Velocidade: {nome_vel}")
    print("=" * 84)
    for num, (arquivo, descricao) in mapa.items():
        print(f"  [{num}] Cenário {int(num):02d}: {descricao}")
        print(f"      📄 tests/{nome_pasta}/{arquivo}")
    print("-" * 84)
    print(f"  [T] Rodar TODOS (1 ao {len(mapa)}) pausando com [ENTER] entre cada cenário")
    print("  [E] Alternar Entrega Ativa (12 Chatbot IA -> 11 Análise de Vendas -> 6 CRUD de Clientes)")
    print("  [V] Alternar Velocidade (Normal -> Rápido -> Lento)")
    print("  [R] Resetar Banco de Dados (make db:reset)")
    print("  [0] Fechar Navegador e Sair")
    print("=" * 84)


def menu_interativo():
    entrega_ativa = "12"
    driver = garantir_navegador_aberto(None)
    try:
        while True:
            mapa_atual = ENTREGAS[entrega_ativa][2]
            exibir_menu(entrega_ativa)
            opcao = input(
                f"👉 Digite o cenário (1-{len(mapa_atual)}), [T]odos, [E]ntrega, [V]elocidade, [R]eset ou [0] Sair: "
            ).strip().upper()

            if opcao in ("0", "Q", "SAIR"):
                print("\n👋 Encerrando e fechando o navegador...")
                break

            elif opcao == "E":
                ordem = list(ENTREGAS)
                entrega_ativa = ordem[(ordem.index(entrega_ativa) + 1) % len(ordem)]
                print(f"\n🔀 Alternado para a ENTREGA {entrega_ativa}!")

            elif opcao == "V":
                atual = obter_velocidade()
                novo = 0.5 if atual == 1.0 else (1.5 if atual == 0.5 else 1.0)
                definir_velocidade(novo)
                print(f"\n⏱️ Velocidade alterada para {novo}x!")

            elif opcao == "R":
                print("\n🔄 Resetando o banco de dados (make db:reset)...")
                subprocess.run(["make", "db:reset"], cwd=RAIZ_PROJETO)

            elif opcao == "T":
                driver = garantir_navegador_aberto(driver)
                numeros = list(mapa_atual.keys())
                for idx, num in enumerate(numeros):
                    try:
                        carregar_e_rodar_cenario(driver, num, entrega_ativa)
                    except Exception as erro:
                        print(f"\n❌ Erro no Cenário {int(num):02d}: {erro}")
                        break

                    if idx < len(numeros) - 1:
                        proximo = numeros[idx + 1]
                        resp = input(
                            f"\n⏸️  Tela parada no Cenário {int(num):02d}. "
                            f"Pressione [ENTER] para ir ao Cenário {int(proximo):02d} (ou [M] para voltar ao menu): "
                        ).strip().upper()
                        if resp == "M":
                            break

            elif opcao in mapa_atual:
                driver = garantir_navegador_aberto(driver)
                try:
                    carregar_e_rodar_cenario(driver, opcao, entrega_ativa)
                    print("\n💡 O navegador permanece aberto na tela final para demonstração ao professor.")
                except Exception as erro:
                    print(f"\n❌ Erro ao executar Cenário {int(opcao):02d}: {erro}")

            else:
                print(f"\n⚠️ Opção '{opcao}' inválida. Digite de 1 a {len(mapa_atual)}, T, E, V, R ou 0.")
    except KeyboardInterrupt:
        print("\n\n👋 Apresentação finalizada pelo usuário.")
    finally:
        fechar_navegador(driver)


def main():
    if len(sys.argv) > 1:
        alvo = sys.argv[1].lower()
        entrega = sys.argv[2] if len(sys.argv) > 2 else "12"
        if entrega not in ENTREGAS:
            print(f"Entrega inválida: {entrega}. Use {', '.join(ENTREGAS)}.")
            sys.exit(1)
        mapa = ENTREGAS[entrega][2]
        driver = abrir_navegador()
        try:
            if alvo == "all":
                for num in mapa:
                    carregar_e_rodar_cenario(driver, num, entrega)
            elif alvo in mapa:
                carregar_e_rodar_cenario(driver, alvo, entrega)
            else:
                print(f"Argumento inválido: {alvo}. Use o número do cenário ou all.")
                sys.exit(1)
        finally:
            fechar_navegador(driver)
    else:
        menu_interativo()


if __name__ == "__main__":
    main()
