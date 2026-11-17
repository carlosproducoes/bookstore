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

PASTA_ENTREGA_11 = Path(__file__).resolve().parent / "entrega-11-analise-vendas"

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


def carregar_e_rodar_cenario(driver, numero: str):
    nome_arquivo, _ = CENARIOS_ENTREGA_11[numero]
    caminho_arquivo = PASTA_ENTREGA_11 / nome_arquivo

    spec = importlib.util.spec_from_file_location(f"cenario_{numero}", caminho_arquivo)
    modulo = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(modulo)
    modulo.rodar(driver)


def exibir_menu():
    vel = obter_velocidade()
    nome_vel = "Rápido (0.5x)" if vel < 0.8 else ("Lento (1.5x)" if vel > 1.2 else "Normal (1.0x)")
    print("\n" + "=" * 78)
    print(" 🎓 CENTRAL DE APRESENTAÇÃO - ANÁLISE DE VENDAS (ENTREGA 11)")
    print(f" 🌐 Navegador: PERSISTENTE (não fecha ao final)  |  ⏱️ Velocidade: {nome_vel}")
    print("=" * 78)
    for num, (arquivo, descricao) in CENARIOS_ENTREGA_11.items():
        print(f"  [{num}] Cenário 0{num}: {descricao}")
        print(f"      📄 tests/entrega-11-analise-vendas/{arquivo}")
    print("-" * 78)
    print("  [T] Rodar TODOS (1 ao 8) pausando com [ENTER] entre cada cenário")
    print("  [V] Alternar Velocidade (Normal -> Rápido -> Lento)")
    print("  [R] Resetar Banco de Dados (make db:reset)")
    print("  [0] Fechar Navegador e Sair")
    print("=" * 78)


def menu_interativo():
    driver = garantir_navegador_aberto(None)
    try:
        while True:
            exibir_menu()
            opcao = input("👉 Digite o número do cenário (1-8), [T]odos, [V]elocidade, [R]eset ou [0] Sair: ").strip().upper()

            if opcao in ("0", "Q", "SAIR"):
                print("\n👋 Encerrando e fechando o navegador...")
                break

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
                numeros = list(CENARIOS_ENTREGA_11.keys())
                for idx, num in enumerate(numeros):
                    try:
                        carregar_e_rodar_cenario(driver, num)
                    except Exception as erro:
                        print(f"\n❌ Erro no Cenário 0{num}: {erro}")
                        break

                    if idx < len(numeros) - 1:
                        proximo = numeros[idx + 1]
                        resp = input(
                            f"\n⏸️  Tela parada no Cenário 0{num}. "
                            f"Pressione [ENTER] para ir ao Cenário 0{proximo} (ou [M] para voltar ao menu): "
                        ).strip().upper()
                        if resp == "M":
                            break

            elif opcao in CENARIOS_ENTREGA_11:
                driver = garantir_navegador_aberto(driver)
                try:
                    carregar_e_rodar_cenario(driver, opcao)
                    print("\n💡 O navegador permanece aberto na tela final para demonstração ao professor.")
                except Exception as erro:
                    print(f"\n❌ Erro ao executar Cenário 0{opcao}: {erro}")

            else:
                print(f"\n⚠️ Opção '{opcao}' inválida. Digite de 1 a 8, T, V, R ou 0.")
    except KeyboardInterrupt:
        print("\n\n👋 Apresentação finalizada pelo usuário.")
    finally:
        fechar_navegador(driver)


def main():
    # Se chamado com argumento (ex: python tests/menu.py all ou python tests/menu.py 1)
    if len(sys.argv) > 1:
        alvo = sys.argv[1].lower()
        driver = abrir_navegador()
        try:
            if alvo == "all":
                for num in CENARIOS_ENTREGA_11:
                    carregar_e_rodar_cenario(driver, num)
            elif alvo in CENARIOS_ENTREGA_11:
                carregar_e_rodar_cenario(driver, alvo)
            else:
                print(f"Argumento inválido: {alvo}. Use 1..8 ou all.")
                sys.exit(1)
        finally:
            fechar_navegador(driver)
    else:
        menu_interativo()


if __name__ == "__main__":
    main()
