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
import gerar_der  # noqa: E402
import gerar_docx  # noqa: E402
import gerar_plano_testes  # noqa: E402
import gerar_final  # noqa: E402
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


IMAGEM_PLANTUML = "plantuml/plantuml"  # usada pelo Docker quando o PlantUML não está instalado


def diagramas(origem, destino):
    gerar_der.gerar()  # der.puml sai do docs/DATABASE.dbml
    arquivos = sorted(a for a in origem.glob("*.puml") if not a.name.startswith("_"))
    if not arquivos:
        return "sem arquivos .puml"
    destino.mkdir(parents=True, exist_ok=True)
    if shutil.which("plantuml"):
        comando = ["plantuml", "-tpng", "-charset", "UTF-8", "-o", str(destino), *map(str, arquivos)]
    elif shutil.which("docker"):
        comando = ["docker", "run", "--rm", "-v", f"{origem}:/src:ro", "-v", f"{destino}:/out", IMAGEM_PLANTUML,
                   "-tpng", "-charset", "UTF-8", "-o", "/out", *(f"/src/{a.name}" for a in arquivos)]
    else:
        return "PlantUML indisponível: instale o plantuml ou deixe o Docker em execução"
    subprocess.run(comando, check=True)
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
                gerar_final.gerar()  # checklist e lista de cenários da entrega final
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
                if origem.name == "PLANO.md":  # fichas, resumo e matriz saem dos cenários de tests/
                    gerar_plano_testes.gerar()
                gerar_docx.gerar(origem, destino)
            print(f"✅ {destino.relative_to(RAIZ)}")
        except Exception as erro:  # mostra qual documento falhou e continua nos demais
            falhou = True
            print(f"❌ {fonte}: {erro}")
    sys.exit(1 if falhou else 0)


if __name__ == "__main__":
    main()
