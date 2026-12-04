"""
Identidade visual única dos documentos das entregas (Word, Excel e PowerPoint).

As cores vêm dos tokens da interface (templates/fragments/layout.html):
brand = slate-900 e accent = indigo-600. Mudou aqui, muda em todos os arquivos
gerados por `make docs`.
"""

PROJETO = "Livraria LES"
DISCIPLINA = "Laboratório de Engenharia de Software · FATEC Mogi das Cruzes"

# Paleta (hexadecimal sem '#')
MARCA = "0F172A"         # slate-900: títulos, cabeçalho de tabela, fundo de capa
MARCA_SUAVE = "1E293B"   # slate-800
DESTAQUE = "4F46E5"      # indigo-600: barras e marcadores
DESTAQUE_CLARO = "A5B4FC"  # indigo-300: texto de apoio sobre fundo escuro
TEXTO = "1E293B"         # slate-800
TEXTO_SUAVE = "64748B"   # slate-500
LINHA = "CBD5E1"         # slate-300
FUNDO = "F8FAFC"         # slate-50: zebra de tabela e caixas
FUNDO_FORTE = "E2E8F0"   # slate-200
BRANCO = "FFFFFF"

# Tipografia: Georgia (títulos, a mesma das capas dos livros no sistema) e Calibri (texto).
FONTE_TITULO = "Georgia"
FONTE_TEXTO = "Calibri"
FONTE_CODIGO = "Consolas"

# Células cujo texto é exatamente uma destas palavras ganham cor (texto, fundo).
SITUACOES = {
    "Implementado": ("166534", "DCFCE7"),
    "Parcial": ("92400E", "FEF3C7"),
    "Não implementado": ("991B1B", "FEE2E2"),
    "Aprovado": ("166534", "DCFCE7"),
    "Reprovado": ("991B1B", "FEE2E2"),
    "Concluída": ("166534", "DCFCE7"),
    "Em andamento": ("92400E", "FEF3C7"),
    "Pendente": ("991B1B", "FEE2E2"),
    ":)": ("166534", "DCFCE7"),
    ":|": ("92400E", "FEF3C7"),
    ":(": ("991B1B", "FEE2E2"),
}


def pesos_colunas(cabecalho, linhas, minimo=5, maximo=48):
    """Largura relativa de cada coluna, pelo maior texto (limitado para não esmagar as demais)."""
    pesos = []
    for i, titulo in enumerate(cabecalho):
        maior = len(titulo)
        for linha in linhas:
            if i < len(linha):
                maior = max(maior, max((len(p) for p in linha[i].split("\n")), default=0))
        # +3: folga das margens da célula, para colunas curtas (ID, Situação) não quebrarem
        pesos.append(max(minimo, min(maximo, maior)) + 3)
    total = sum(pesos) or 1
    return [p / total for p in pesos]
