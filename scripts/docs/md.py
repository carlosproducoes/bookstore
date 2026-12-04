"""
Leitor do subconjunto de Markdown usado nas fontes de docs/entregas/fontes/.

ler(caminho) devolve (meta, blocos). `meta` é o cabeçalho entre '---' (chave: valor).
Cada bloco é uma tupla:
  ("h", nivel, texto)            título
  ("p", texto)                   parágrafo
  ("ul" | "ol", [(nivel, texto)]) lista
  ("tabela", cabecalho, linhas)  tabela de pipes
  ("img", legenda, caminho)      imagem
  ("codigo", texto)              bloco de código
  ("nota", texto)                citação (>) exibida como caixa
  ("cmd", texto)                 comentário HTML de uma linha: <!-- quebra -->, <!-- paisagem -->...
"""
import re
from pathlib import Path

_TITULO = re.compile(r"^(#{1,6})\s+(.*?)\s*#*$")
_ITEM = re.compile(r"^(\s*)([-*+]|\d+[.)])\s+(.*)$")
_IMG = re.compile(r"^!\[(.*?)\]\((.*?)\)\s*$")
_CMD = re.compile(r"^<!--\s*(.*?)\s*-->$")
_SEPARADOR = re.compile(r"^\|?\s*:?-{3,}:?\s*(\|\s*:?-{3,}:?\s*)*\|?$")
_INLINE = re.compile(r"(\*\*.+?\*\*|`[^`]+`|\[[^\]]+\]\([^)]+\)|(?<![\w*])\*[^*\s][^*]*?\*(?![\w*]))")


def ler(caminho):
    texto = Path(caminho).read_text(encoding="utf-8")
    meta = {}
    if texto.startswith("---\n"):
        fim = texto.find("\n---\n", 4)
        if fim != -1:
            for linha in texto[4:fim].splitlines():
                if ":" in linha:
                    chave, valor = linha.split(":", 1)
                    meta[chave.strip()] = valor.strip()
            texto = texto[fim + 5:]
    return meta, blocos(texto)


def _celulas(linha):
    linha = linha.strip()
    if linha.startswith("|"):
        linha = linha[1:]
    if linha.endswith("|") and not linha.endswith("\\|"):
        linha = linha[:-1]
    partes = re.split(r"(?<!\\)\|", linha)
    return [re.sub(r"\s*<br\s*/?>\s*", "\n", p.strip().replace("\\|", "|")) for p in partes]


def blocos(texto):
    linhas = texto.splitlines()
    saida, paragrafo = [], []

    def fechar():
        if paragrafo:
            saida.append(("p", " ".join(paragrafo)))
            paragrafo.clear()

    i = 0
    while i < len(linhas):
        linha = linhas[i]
        limpa = linha.strip()

        if not limpa:
            fechar()
            i += 1
            continue

        if limpa.startswith("```"):
            fechar()
            corpo = []
            i += 1
            while i < len(linhas) and not linhas[i].strip().startswith("```"):
                corpo.append(linhas[i])
                i += 1
            saida.append(("codigo", "\n".join(corpo)))
            i += 1
            continue

        m = _CMD.match(limpa)
        if m:
            fechar()
            saida.append(("cmd", m.group(1)))
            i += 1
            continue

        m = _TITULO.match(limpa)
        if m:
            fechar()
            saida.append(("h", len(m.group(1)), m.group(2)))
            i += 1
            continue

        m = _IMG.match(limpa)
        if m:
            fechar()
            saida.append(("img", m.group(1), m.group(2)))
            i += 1
            continue

        if limpa.startswith("|") and i + 1 < len(linhas) and _SEPARADOR.match(linhas[i + 1].strip()):
            fechar()
            cabecalho = _celulas(limpa)
            corpo = []
            i += 2
            while i < len(linhas) and linhas[i].strip().startswith("|"):
                celulas = _celulas(linhas[i])
                celulas += [""] * (len(cabecalho) - len(celulas))
                corpo.append(celulas[:len(cabecalho)])
                i += 1
            saida.append(("tabela", cabecalho, corpo))
            continue

        if limpa.startswith(">"):
            fechar()
            corpo = []
            while i < len(linhas) and linhas[i].strip().startswith(">"):
                corpo.append(linhas[i].strip()[1:].strip())
                i += 1
            saida.append(("nota", " ".join(c for c in corpo if c)))
            continue

        m = _ITEM.match(linha)
        if m:
            fechar()
            tipo = "ol" if m.group(2)[0].isdigit() else "ul"
            itens = []
            while i < len(linhas):
                m = _ITEM.match(linhas[i])
                if m:
                    itens.append([min(len(m.group(1).expandtabs(4)) // 2, 2), m.group(3).strip()])
                elif linhas[i].strip() and linhas[i].startswith((" ", "\t")) and itens:
                    itens[-1][1] += " " + linhas[i].strip()
                else:
                    break
                i += 1
            saida.append((tipo, [tuple(item) for item in itens]))
            continue

        paragrafo.append(limpa)
        i += 1

    fechar()
    return saida


def trechos(texto):
    """Quebra o texto em [(trecho, negrito, italico, codigo)]. Links viram só o texto."""
    saida = []
    for parte in _INLINE.split(texto):
        if not parte:
            continue
        if parte.startswith("**") and parte.endswith("**") and len(parte) > 4:
            saida.append((parte[2:-2], True, False, False))
        elif parte.startswith("`") and parte.endswith("`") and len(parte) > 2:
            saida.append((parte[1:-1], False, False, True))
        elif parte.startswith("[") and parte.endswith(")") and "](" in parte:
            saida.append((parte[1:parte.index("](")], False, False, False))
        elif parte.startswith("*") and parte.endswith("*") and len(parte) > 2:
            saida.append((parte[1:-1], False, True, False))
        else:
            saida.append((parte, False, False, False))
    return saida


def texto_puro(texto):
    return "".join(t[0] for t in trechos(texto))
