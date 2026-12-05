"""
Regenera a coluna To do de cada retrato de docs/kanban.md.

Uso: python scripts/docs/gerar_kanban.py            (ou `make docs-kanban`)

Regra do retrato da entrega N:
  Done         cards concluídos até a entrega N (acumulado; não é alterado)
  In progress  cards da entrega N+1 já iniciados (não é alterado)
  To do        o restante dos cards da entrega N+1: Done(N+1) - Done(N) - In progress(N)

Cards das entregas N+2 em diante não aparecem. Como só o To do é recalculado, e a partir
das outras duas colunas, rodar o script de novo não muda o arquivo.
"""
import re
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
KANBAN = RAIZ / "docs" / "kanban.md"
LOTE = 90  # o Trello aceita no máximo 100 cartões por colagem

CABECALHO = """# Kanban por entrega — retratos do quadro em cada data

Cada seção é o quadro como estava na data da entrega. **Done** acumula tudo o que foi concluído até ali; **In progress** e **To do** mostram só o trabalho da entrega seguinte. Os retratos foram reconstruídos em dezembro de 2026 a partir do histórico do projeto.

A coluna To do é gerada por `make docs-kanban` (`scripts/docs/gerar_kanban.py`) a partir das outras duas; para mudar um retrato, edite Done ou In progress e rode o comando.

> [!TIP]
> **Como passar os cards para o Trello (limite de 100 cartões por colagem):**
> 1. Copie um bloco inteiro (ou um **Lote**, quando o bloco tem mais de 90 cards).
> 2. No Trello, clique em **"+ Adicionar um cartão"** na coluna, cole e pressione `Enter`.
> 3. O Trello pergunta **"Criar X cartões?"**: clique em **Sim**. Repita para os próximos lotes, em ordem.
"""

VAZIO = {"todo": "(Nenhuma tarefa pendente)", "prog": "(Nenhuma tarefa em andamento)", "done": "(Nenhuma tarefa concluída)"}
TITULO = {"todo": "To do", "prog": "In progress", "done": "Done"}


def ler(texto):
    """Lista de retratos: {"titulo": linha '## Entrega N: ...', "todo": [...], "prog": [...], "done": [...]}."""
    retratos, atual, coluna = [], None, None
    for linha in texto.splitlines():
        if linha.startswith("## Entrega "):
            atual = {"titulo": linha, "todo": [], "prog": [], "done": []}
            retratos.append(atual)
            coluna = None
        elif linha.startswith("### "):
            nome = linha[4:].lower()
            coluna = "todo" if nome.startswith("to do") else "prog" if nome.startswith("in progress") else "done"
        elif linha.startswith("[") and atual is not None and coluna:
            atual[coluna].append(linha.strip())
    return retratos


def recalcular(retratos):
    """Devolve os To do novos e a lista de problemas encontrados."""
    problemas, novos = [], []
    for i, r in enumerate(retratos):
        feitos, andamento = set(r["done"]), set(r["prog"])
        numero = re.match(r"## Entrega (\d+)", r["titulo"]).group(1)
        for nome, cards in (("Done", r["done"]), ("In progress", r["prog"])):
            if len(cards) != len(set(cards)):
                problemas.append(f"Entrega {numero}: card repetido em {nome}")
        if feitos & andamento:
            problemas.append(f"Entrega {numero}: {len(feitos & andamento)} card(s) em Done e In progress ao mesmo tempo")
        if i + 1 < len(retratos):
            proximo = retratos[i + 1]["done"]
            faltando = set(r["done"]) - set(proximo)
            if faltando:
                problemas.append(f"Entrega {numero}: {len(faltando)} card(s) de Done somem do Done seguinte")
            fora = [c for c in r["prog"] if c not in set(proximo)]
            if fora:
                problemas.append(f"Entrega {numero}: {len(fora)} card(s) em andamento não são concluídos na entrega seguinte: "
                                 + "; ".join(fora[:3]) + (" ..." if len(fora) > 3 else ""))
            novos.append([c for c in proximo if c not in feitos and c not in andamento])
        else:
            novos.append([])
    return novos, problemas


def bloco(coluna, cards):
    if not cards:
        return [f"### {TITULO[coluna]}:", "```text", VAZIO[coluna], "```", ""]
    if len(cards) <= LOTE:
        return [f"### {TITULO[coluna]}:", "```text", *cards, "```", ""]
    lotes = [cards[i:i + LOTE] for i in range(0, len(cards), LOTE)]
    linhas = [f"### {TITULO[coluna]} ({len(cards)} cards — dividido em {len(lotes)} lotes de até {LOTE} "
              "para respeitar o limite de 100 do Trello):", ""]
    inicio = 1
    for n, lote in enumerate(lotes, 1):
        linhas += [f"#### Lote {n} (Cards {inicio} a {inicio + len(lote) - 1}):", "```text", *lote, "```", ""]
        inicio += len(lote)
    return linhas


def escrever(retratos, novos):
    linhas = [CABECALHO, "---", ""]
    for r, todo in zip(retratos, novos):
        linhas += [r["titulo"], ""]
        linhas += bloco("todo", todo) + bloco("prog", r["prog"]) + bloco("done", r["done"])
        linhas += ["---", ""]
    return "\n".join(linhas).rstrip("\n").removesuffix("---").rstrip("\n") + "\n"


def main():
    retratos = ler(KANBAN.read_text(encoding="utf-8"))
    novos, problemas = recalcular(retratos)
    print(f"{'Retrato':<12}{'To do antes':>12}{'To do':>8}{'In progress':>13}{'Done':>7}{'Total':>7}")
    for r, todo in zip(retratos, novos):
        numero = re.match(r"## Entrega (\d+)", r["titulo"]).group(1)
        print(f"{'Entrega ' + numero:<12}{len(r['todo']):>12}{len(todo):>8}{len(r['prog']):>13}{len(r['done']):>7}"
              f"{len(todo) + len(r['prog']) + len(r['done']):>7}")
    for p in problemas:
        print("⚠️ ", p)
    KANBAN.write_text(escrever(retratos, novos), encoding="utf-8")
    # confere que a releitura devolve exatamente o que foi calculado
    relido = ler(KANBAN.read_text(encoding="utf-8"))
    for antes, depois, todo in zip(retratos, relido, novos):
        assert depois["done"] == antes["done"] and depois["prog"] == antes["prog"] and depois["todo"] == todo, antes["titulo"]
    print(f"✅ {KANBAN.relative_to(RAIZ)} regenerado ({len(retratos)} retratos)")
    sys.exit(1 if problemas else 0)


if __name__ == "__main__":
    main()
