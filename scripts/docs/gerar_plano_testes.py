"""
Gera as seções do Plano de Testes que saem dos cenários automatizados de tests/.

Uso: python scripts/docs/gerar_plano_testes.py     (chamado também por `make docs`)

Lê cada tests/entrega-*/cenario-*.py (cabeçalho, bloco de configurações e chamadas passo(...))
e reescreve, em docs/entregas/fontes/plano-de-testes/PLANO.md, o trecho entre cada par de
marcadores <!-- gerado:NOME --> e <!-- /gerado:NOME -->: itens, resumo, fichas, matriz e lacunas.
O texto fora dos marcadores é escrito à mão e não é alterado.

O resultado de cada caso vem de docs/entregas/fontes/plano-de-testes/RESULTADOS.csv
(pasta;arquivo;resultado;data;observacao). Caso sem linha no CSV sai como "Não executado".
"""
import ast
import csv
import re
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
TESTES = RAIZ / "tests"
PLANO = RAIZ / "docs" / "entregas" / "fontes" / "plano-de-testes" / "PLANO.md"
RESULTADOS = PLANO.parent / "RESULTADOS.csv"
DRS = RAIZ / "docs" / "REQUISITOS.md"

# pasta -> (funcionalidade, caso de uso, prioridade)
FUNCIONALIDADES = {
    "entrega-6-crud-clientes": ("Cadastro de clientes", "Manter cadastro de cliente", "Alta"),
    "entrega-8-criacao-pedido": ("Criação de pedido", "CDU01 — Gestão de Vendas", "Alta"),
    "entrega-10-vendas-e-trocas": ("Vendas eletrônicas e trocas", "CDU01 — Gestão de Vendas", "Alta"),
    "entrega-11-analise-vendas": ("Análise de vendas", "Analisar histórico de vendas por categoria", "Média"),
    "entrega-12-chatbot-recomendacao": ("Recomendação com IA generativa", "Conversar com o chatbot de recomendação", "Média"),
}
ID_REQ = re.compile(r"\b(?:RF|RN|RNF)\d{4}\b")
TERMINACAO = {"ando": "ar", "endo": "er", "indo": "ir"}
VALIDACAO = re.compile(r"^(Validando|Conferindo|Verificando|Confirmando que)\s+", re.I)


def requisitos_do_drs():
    nomes = {}
    for linha in DRS.read_text(encoding="utf-8").splitlines():
        c = [x.strip() for x in linha.strip().strip("|").split("|")]
        if len(c) >= 3 and ID_REQ.fullmatch(c[1]) and c[1] not in nomes:
            nomes[c[1]] = c[2]
    return nomes


def infinitivo(texto):
    """'Abrindo a tela' -> 'Abrir a tela' (só a primeira palavra)."""
    m = re.match(r"^(\w+?)(ando|endo|indo)\b(.*)$", texto, re.S)
    if not m:
        return texto
    resto = re.sub(r"\b(e|ou|:) (\w+?)(ando|endo|indo)\b",
                   lambda g: f"{g.group(1)} {g.group(2)}{TERMINACAO[g.group(3)]}", m.group(3))
    return m.group(1) + TERMINACAO[m.group(2)] + resto


def maiuscula(texto):
    return texto[:1].upper() + texto[1:]


def tecnica(titulo):
    t = titulo.lower()
    if re.search(r"r\$ ?10|mínimo|menos de|1 segundo|limite|superior ao|supere", t):
        return "Análise de valor limite"
    if re.search(r"cupo[mn].*cart|cart.*cupo[mn]|filtros|múltipl|duas|dois|distint", t):
        return "Tabela de decisão"
    if re.search(r"sem |inválid|fraca|duplicad|bloque|recus|reprovad|negad|não |expira", t):
        return "Partição de equivalência (classe inválida)"
    return "Partição de equivalência (classe válida)"


def ler_cenario(arquivo):
    fonte = arquivo.read_text(encoding="utf-8")
    arvore = ast.parse(fonte)
    doc = (ast.get_docstring(arvore) or "").strip().splitlines()
    descricao = " ".join(l.strip() for l in doc[1:] if l.strip() and not l.lower().startswith("requisito"))
    # resumo: só o primeiro parágrafo da docstring (usado nos slides, onde o espaço é curto)
    primeiro = []
    for l in doc[1:]:
        if not l.strip() or l.lower().startswith("requisito"):
            if primeiro:
                break
            continue
        primeiro.append(l.strip())
    resumo = " ".join(primeiro)
    linha_req = next((l for l in doc if l.lower().startswith("requisito")), "")
    constantes = {}
    for no in arvore.body:
        if isinstance(no, ast.Assign) and len(no.targets) == 1 and isinstance(no.targets[0], ast.Name) \
                and no.targets[0].id.isupper():
            try:
                constantes[no.targets[0].id] = ast.literal_eval(no.value)
            except Exception:
                pass
    titulo, passos = "", []
    for no in ast.walk(arvore):
        if isinstance(no, ast.Call) and isinstance(no.func, ast.Name) and no.func.id in ("passo", "titulo_cenario") and no.args:
            texto = texto_do_argumento(no.args[0], constantes)
            if no.func.id == "titulo_cenario":
                titulo = texto
            else:
                passos.append((no.lineno, texto))
    passos = [t for _, t in sorted(passos)]
    titulo = re.sub(r"^CEN[ÁA]RIO \d+:\s*", "", titulo)
    titulo = re.sub(r"\s*\((?:[^()]*\b(?:RF|RN|RNF)\d{4}[^()]*)\)\s*$", "", titulo).strip()
    return {"arquivo": arquivo, "titulo": titulo or descricao, "descricao": descricao, "resumo": resumo,
            "requisitos": sorted(set(ID_REQ.findall(linha_req))), "constantes": constantes, "passos": passos}


def texto_do_argumento(no, constantes):
    if isinstance(no, ast.Constant):
        return str(no.value)
    if isinstance(no, ast.JoinedStr):
        partes = []
        for v in no.values:
            if isinstance(v, ast.Constant):
                partes.append(str(v.value))
            elif isinstance(v.value, ast.Name) and v.value.id in constantes:
                partes.append(str(constantes[v.value.id]))
            else:
                partes.append("(valor gerado no teste)")
        return "".join(partes)
    return ""


def linhas_de_passos(passos):
    """Junta cada ação com a validação que vem depois dela: [(ação, resultado esperado)]."""
    linhas = []
    for texto in passos:
        texto = re.sub(r"^\d+\.\s*", "", texto).strip()
        m = VALIDACAO.match(texto)
        if m:
            esperado = maiuscula(texto[m.end():]) if not texto.lower().startswith("confirmando que") else maiuscula(texto[m.end():])
            if linhas and linhas[-1][1] is None:
                linhas[-1] = (linhas[-1][0], esperado)
            else:
                linhas.append(("Conferir o resultado na tela", esperado))
        else:
            linhas.append((maiuscula(infinitivo(texto)), None))
    return [(a, r or "O sistema conclui a ação sem erro") for a, r in linhas]


def celula(valor):
    return str(valor).replace("|", "\\|").replace("\n", " ")


def dados_de_teste(constantes):
    itens = []
    for nome, valor in constantes.items():
        texto = repr(valor) if not isinstance(valor, str) else f'"{valor}"'
        if len(texto) > 90:
            texto = texto[:87] + "..."
        itens.append(f"{nome} = {texto}")
    return "; ".join(itens) or "Gerados pelo próprio cenário"


def coletar():
    resultados = {}
    if RESULTADOS.exists():
        with RESULTADOS.open(encoding="utf-8") as f:
            for linha in csv.DictReader(f, delimiter=";"):
                resultados[(linha["pasta"], linha["arquivo"])] = linha
    casos, n = [], 0
    for pasta, (funcionalidade, caso_de_uso, prioridade) in FUNCIONALIDADES.items():
        for arquivo in sorted((TESTES / pasta).glob("cenario-*.py")):
            n += 1
            c = ler_cenario(arquivo)
            c.update(id=f"CT{n:03d}", pasta=pasta, funcionalidade=funcionalidade, caso_de_uso=caso_de_uso,
                     prioridade=prioridade, resultado=resultados.get((pasta, arquivo.name)))
            casos.append(c)
    return casos


def gerar_blocos(casos, drs):
    blocos = {}
    # itens a testar
    linhas = ["| Funcionalidade | Requisitos (DRS) | Caso de uso | Prioridade |", "|---|---|---|---|"]
    for pasta, (func, uc, prio) in FUNCIONALIDADES.items():
        reqs = sorted({r for c in casos if c["pasta"] == pasta for r in c["requisitos"] if r in drs})
        if reqs:
            linhas.append(f"| {func} | {', '.join(reqs)} | {uc} | {prio} |")
    blocos["itens"] = "\n".join(linhas)
    # resumo
    linhas = ["| ID | Título | Requisitos | Prioridade | Automatizado |", "|---|---|---|---|---|"]
    for c in casos:
        linhas.append(f"| {c['id']} | {celula(c['titulo'])} | {', '.join(c['requisitos']) or '—'} | {c['prioridade']} | Sim |")
    blocos["resumo"] = "\n".join(linhas)
    # fichas
    linhas = []
    for c in casos:
        r = c["resultado"]
        resultado = (f"{r['resultado']} em {r['data']}" + (f" — {r['observacao']}" if r.get("observacao") else "")) if r \
            else "Não executado nesta revisão"
        caminho = c["arquivo"].relative_to(RAIZ)
        linhas += [f"#### {c['id']} — {c['titulo']}", "",
                   "| Campo | Descrição |", "|---|---|",
                   f"| **Requisitos rastreados** | {', '.join(c['requisitos']) or '—'} |",
                   f"| **Caso de uso relacionado** | {c['caso_de_uso']} |",
                   "| **Nível / Tipo** | Sistema (E2E) / Funcional |",
                   f"| **Técnica de projeto** | {tecnica(c['titulo'] + ' ' + c['descricao'])} |",
                   f"| **Prioridade** | {c['prioridade']} |",
                   "| **Pré-condições** | Sistema no ar, com o banco criado e populado pelos scripts de carga |",
                   f"| **Dados de teste** | {celula(dados_de_teste(c['constantes']))} |", "",
                   "| Passo | Ação | Resultado esperado |", "|---|---|---|"]
        for i, (acao, esperado) in enumerate(linhas_de_passos(c["passos"]), 1):
            linhas.append(f"| {i} | {celula(acao)} | {celula(esperado)} |")
        linhas += ["", "| Campo | Descrição |", "|---|---|",
                   f"| **Objetivo** | {celula(c['descricao'])} |",
                   f"| **Automatizado?** | Sim; Selenium WebDriver (Python), `{caminho}` |",
                   f"| **Resultado da execução** | {celula(resultado)} |", ""]
    blocos["fichas"] = "\n".join(linhas).rstrip()
    # matriz
    cobertura = {}
    for c in casos:
        for r in c["requisitos"]:
            if r in drs:
                cobertura.setdefault(r, []).append(c["id"])
    ordem = lambda r: (("RF", "RN", "RNF").index(re.match(r"[A-Z]+", r).group()), r)
    linhas = ["| Requisito | Descrição resumida | Casos de teste | Situação |", "|---|---|---|---|"]
    for r in sorted(cobertura, key=ordem):
        linhas.append(f"| {r} | {celula(drs[r])} | {', '.join(cobertura[r])} | Coberto |")
    blocos["matriz"] = "\n".join(linhas)
    # lacunas
    fora = sorted((r for r in drs if r not in cobertura), key=ordem)
    blocos["lacunas"] = (f"Requisitos do DRS sem caso de teste neste plano ({len(fora)} de {len(drs)}): "
                         + ", ".join(fora) + ".")
    blocos["totais"] = (f"O plano tem **{len(casos)} casos de teste**, todos automatizados, que cobrem "
                        f"**{len(cobertura)} dos {len(drs)} requisitos** do DRS.")
    return blocos


def gerar():
    drs = requisitos_do_drs()
    casos = coletar()
    texto = PLANO.read_text(encoding="utf-8")
    for nome, conteudo in gerar_blocos(casos, drs).items():
        padrao = re.compile(rf"(<!-- gerado:{nome} -->\n).*?(\n<!-- /gerado:{nome} -->)", re.S)
        if not padrao.search(texto):
            raise SystemExit(f"Marcador <!-- gerado:{nome} --> não encontrado em {PLANO.name}")
        texto = padrao.sub(lambda m: m.group(1) + conteudo + m.group(2), texto)
    PLANO.write_text(texto, encoding="utf-8")
    return len(casos)


if __name__ == "__main__":
    print(f"✅ {PLANO.relative_to(RAIZ)}: {gerar()} casos de teste")
