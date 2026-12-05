"""
Regenera os arquivos de docs/entregas/out/ a partir das fontes em docs/entregas/fontes/.

Uso: python scripts/docs/build.py            (ou `make docs`)

Markdown/CSV/PlantUML é a fonte; o arquivo Office é só o resultado. Fonte que ainda
não existe é pulada com aviso, para que o comando funcione durante todo o semestre.
"""
import shutil
import subprocess
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gerar_docx  # noqa: E402
import gerar_pptx  # noqa: E402
import gerar_xlsx  # noqa: E402

RAIZ = Path(__file__).resolve().parents[2]
FONTES = RAIZ / "docs" / "entregas" / "fontes"
SAIDA = RAIZ / "docs" / "entregas" / "out"

# Histórico do deck: um arquivo por entrega, cada um com as seções da Entrega 1 até a N.
HISTORICO = "slides-por-entrega"

# (tipo, fonte relativa a FONTES, arquivo de saída em SAIDA). Os diagramas vêm primeiro
# porque o DVP usa os PNGs gerados.
ALVOS = [
    ("puml", "diagramas", "diagramas"),
    ("pptx", "slides/roteiro.md", "Apresentacao_Livraria_LES.pptx"),
    ("xlsx", "estimativa/ESTIMATIVA.csv", "Estimativa_Livraria_LES.xlsx"),
    ("docx", "dvp/DVP.md", "DVP_Livraria_LES.docx"),
    ("docx", "caso-de-uso/UC_GESTAO_DE_VENDAS.md", "UC_Gestao_de_Vendas.docx"),
    ("docx", "plano-de-testes/PLANO.md", "PlanoTestes_Grupo.docx"),
]


def diagramas(origem, destino):
    arquivos = sorted(origem.glob("*.puml"))
    if not arquivos:
        return "sem arquivos .puml"
    if not shutil.which("plantuml"):
        return "plantuml não instalado (brew install plantuml graphviz)"
    destino.mkdir(parents=True, exist_ok=True)
    subprocess.run(["plantuml", "-tpng", "-charset", "UTF-8", "-o", str(destino), *map(str, arquivos)], check=True)
    return None


def main():
    SAIDA.mkdir(parents=True, exist_ok=True)
    falhou = False
    for tipo, fonte, saida in ALVOS:
        origem, destino = FONTES / fonte, SAIDA / saida
        if not origem.exists():
            print(f"⏭️  {fonte}: fonte ainda não existe")
            continue
        try:
            if tipo == "puml":
                motivo = diagramas(origem, destino)
                if motivo:
                    print(f"⏭️  {fonte}: {motivo}")
                    continue
            elif tipo == "pptx":
                gerar_pptx.gerar(origem, destino)
                pasta = SAIDA / HISTORICO
                if pasta.exists():  # apaga versões de seções que saíram do roteiro
                    shutil.rmtree(pasta)
                for n in gerar_pptx.entregas(origem):
                    parcial = pasta / f"Apresentacao_Entrega_{n:02d}.pptx"
                    gerar_pptx.gerar(origem, parcial, ate_entrega=n)
                    print(f"✅ {parcial.relative_to(RAIZ)}")
            elif tipo == "xlsx":
                gerar_xlsx.gerar(origem, destino)
            else:
                gerar_docx.gerar(origem, destino)
            print(f"✅ {destino.relative_to(RAIZ)}")
        except Exception as erro:  # mostra qual documento falhou e continua nos demais
            falhou = True
            print(f"❌ {fonte}: {erro}")
    sys.exit(1 if falhou else 0)


if __name__ == "__main__":
    main()
