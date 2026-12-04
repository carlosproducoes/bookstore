"""
Confere a consistência da documentação das entregas com o DRS.

Uso: python scripts/docs/conferir.py            (ou `make docs-check`)

1. Todo RF/RN/RNF citado em docs/RASTREABILIDADE.md e em docs/entregas/fontes/ existe em docs/REQUISITOS.md.
2. Todo requisito do DRS aparece em docs/RASTREABILIDADE.md.
3. Nenhuma fonte ainda tem marcador de modelo (XXXX, [N], [X]) — [PENDENTE: ...] é só listado.
4. Todo arquivo de cenário citado (tests/...py) existe.
"""
import re
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
ID = re.compile(r"\bR(?:F|N|NF)\d{4}\b")
MODELO = re.compile(r"XXXX|\[N\]|\[X\]")
PENDENTE = re.compile(r"\[PENDENTE:[^\]]*\]")
CENARIO = re.compile(r"tests(?:_presentation)?/[\w\-./]+\.py")


def main():
    drs = set(ID.findall((RAIZ / "docs" / "REQUISITOS.md").read_text(encoding="utf-8")))
    rastreabilidade = RAIZ / "docs" / "RASTREABILIDADE.md"
    arquivos = [rastreabilidade] if rastreabilidade.exists() else []
    arquivos += sorted((RAIZ / "docs" / "entregas" / "fontes").rglob("*.md"))
    arquivos += sorted((RAIZ / "docs" / "entregas" / "fontes").rglob("*.csv"))
    erros, pendencias = [], 0

    for arquivo in arquivos:
        texto = arquivo.read_text(encoding="utf-8")
        nome = arquivo.relative_to(RAIZ)
        for fora in sorted(set(ID.findall(texto)) - drs):
            erros.append(f"{nome}: {fora} não existe no DRS")
        for n, linha in enumerate(texto.splitlines(), start=1):
            if MODELO.search(linha):
                erros.append(f"{nome}:{n}: marcador de modelo não preenchido")
            pendencias += len(PENDENTE.findall(linha))
        for cenario in sorted(set(CENARIO.findall(texto))):
            if not (RAIZ / cenario).exists():
                erros.append(f"{nome}: cenário citado não existe: {cenario}")

    if rastreabilidade.exists():
        citados = set(ID.findall(rastreabilidade.read_text(encoding="utf-8")))
        for falta in sorted(drs - citados):
            erros.append(f"docs/RASTREABILIDADE.md: falta o requisito {falta}")
    else:
        erros.append("docs/RASTREABILIDADE.md não existe")

    print(f"Requisitos no DRS: {len(drs)} IDs distintos · arquivos conferidos: {len(arquivos)} · [PENDENTE]: {pendencias}")
    for erro in erros:
        print("❌", erro)
    if not erros:
        print("✅ Documentação consistente com o DRS.")
    sys.exit(1 if erros else 0)


if __name__ == "__main__":
    main()
