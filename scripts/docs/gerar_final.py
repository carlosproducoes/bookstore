"""
Gera, no roteiro dos slides, os trechos da entrega final que saem de outras fontes.

Uso: python scripts/docs/gerar_final.py     (chamado também por `make docs`)

Reescreve em docs/entregas/fontes/slides/roteiro.md o trecho entre cada par de marcadores
<!-- gerado:NOME --> e <!-- /gerado:NOME -->:
  checklist-resumo, checklist-RF, checklist-RNF, checklist-RN   de docs/RASTREABILIDADE.md
  cenarios                                                       dos cenários de tests/
O marcador de abertura fica no fim do slide anterior; o conteúdo gerado pode criar slides novos.
"""
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gerar_plano_testes  # noqa: E402

RAIZ = Path(__file__).resolve().parents[2]
ROTEIRO = RAIZ / "docs" / "entregas" / "fontes" / "slides" / "roteiro.md"
RASTREABILIDADE = RAIZ / "docs" / "RASTREABILIDADE.md"
CENARIOS_POR_SLIDE = 4
NOMES = {"RF": "requisitos funcionais", "RNF": "requisitos não funcionais", "RN": "regras de negócio"}


def requisitos():
    """Linhas da rastreabilidade: [(id, nome, situação, observação)], na ordem do arquivo."""
    linhas = []
    for linha in RASTREABILIDADE.read_text(encoding="utf-8").splitlines():
        c = [x.strip() for x in linha.strip().strip("|").split("|")]
        # o DRS repete o RNF0044; na rastreabilidade as duas linhas vêm como "RNF0044 (eixo)" e "RNF0044 (IA)"
        m = re.fullmatch(r"((?:RF|RN|RNF)\d{4})(?: \(.+\))?", c[0]) if len(c) >= 7 else None
        if m:
            linhas.append((m.group(1), c[1], c[2], c[-1]))
    return linhas


def sem_codigo(texto):
    """Tira a marcação de código e os caminhos longos, que não cabem na célula do slide."""
    return texto.replace("`", "").replace("|", "/")


def blocos():
    reqs = requisitos()
    saida = {}
    tipo = lambda r: re.match(r"[A-Z]+", r[0]).group()
    situacoes = ("Implementado", "Parcial", "Não implementado")
    linhas = ["| Tipo | Implementado | Parcial | Não implementado | Total |", "|---|---|---|---|---|"]
    for t in ("RF", "RNF", "RN"):
        do_tipo = [r for r in reqs if tipo(r) == t]
        linhas.append(f"| {NOMES[t].capitalize()} ({t}) | " + " | ".join(str(sum(r[2] == s for r in do_tipo)) for s in situacoes)
                      + f" | {len(do_tipo)} |")
        corpo = ["<!-- fonte: 10 -->", "| Código | Descrição resumida | Situação | Observação |", "|---|---|---|---|"]
        corpo += [f"| {r[0]} | {sem_codigo(r[1])} | {r[2]} | {sem_codigo(r[3])} |" for r in do_tipo]
        saida[f"checklist-{t}"] = "\n".join(corpo)
    linhas.append("| **Total** | " + " | ".join(f"**{sum(r[2] == s for r in reqs)}**" for s in situacoes) + f" | **{len(reqs)}** |")
    saida["checklist-resumo"] = "\n".join(linhas)

    casos = gerar_plano_testes.coletar()
    partes = []
    for pasta, (funcionalidade, _, _) in gerar_plano_testes.FUNCIONALIDADES.items():
        da_pasta = [c for c in casos if c["pasta"] == pasta]
        paginas = [da_pasta[i:i + CENARIOS_POR_SLIDE] for i in range(0, len(da_pasta), CENARIOS_POR_SLIDE)]
        for n, pagina in enumerate(paginas, 1):
            sufixo = f" ({n}/{len(paginas)})" if len(paginas) > 1 else ""
            partes += [f"## Testes automatizados: {funcionalidade.lower()}{sufixo}", ""]
            for c in pagina:
                numero = re.search(r"cenario-(\d+)", c["arquivo"].name).group(1)
                reqs_c = f" ({', '.join(c['requisitos'])})" if c["requisitos"] else ""
                objetivo = c["resumo"].rstrip(".")
                partes.append(f"- **Cenário {numero}:** {c['titulo'].rstrip('.')}. **Objetivo:** {objetivo}{reqs_c}.")
            partes.append("")
    saida["cenarios"] = "\n".join(partes).rstrip()
    saida["cenarios-total"] = (f"São **{len(casos)} cenários automatizados** com Selenium, em "
                               f"{len({c['pasta'] for c in casos})} grupos. Todos são executados no vídeo, nesta ordem.")
    return saida


def gerar():
    texto = ROTEIRO.read_text(encoding="utf-8")
    for nome, conteudo in blocos().items():
        padrao = re.compile(rf"(<!-- gerado:{nome} -->\n).*?(\n<!-- /gerado:{nome} -->)", re.S)
        if padrao.search(texto):
            texto = padrao.sub(lambda m: m.group(1) + conteudo + m.group(2), texto)
    ROTEIRO.write_text(texto, encoding="utf-8")


if __name__ == "__main__":
    gerar()
    print(f"✅ {ROTEIRO.relative_to(RAIZ)}")
