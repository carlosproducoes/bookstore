"""
Estimativa em CSV -> Excel (.xlsx) com fórmulas e a identidade visual de scripts/docs/tema.py.

Uso: python scripts/docs/gerar_xlsx.py <ESTIMATIVA.csv> <saida.xlsx>

Colunas do CSV: ID,Atividade,Otimista,Realista,Pessimista,Certeza,Descrição
  - linha com ID vazio e sem horas = nome de um grupo (ex.: "Banco de Dados");
  - Certeza é um de  :(  :|  :)  ; na planilha vira um X em uma das três colunas, como no modelo
A planilha calcula PERT = (O + 4R + P) / 6, a razão P/O, os subtotais por grupo e o
total geral por fórmula; nada disso é digitado.
"""
import csv
import sys
from pathlib import Path

from openpyxl import Workbook
from openpyxl.formatting.rule import CellIsRule, FormulaRule
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.worksheet.datavalidation import DataValidation

sys.path.insert(0, str(Path(__file__).resolve().parent))
import tema  # noqa: E402

CERTEZAS = [":(", ":|", ":)"]  # baixa, média, alta: as três colunas do modelo, marcadas com X
COLUNAS = ["ID", "Atividade", "Otimista (h)", "Realista (h)", "Pessimista (h)", "PERT (h)", "P / O", *CERTEZAS, "Descrição"]
LARGURAS = [6, 62, 12, 12, 13, 11, 8, 6, 6, 6, 60]
COL_DESCRICAO = len(COLUNAS)


def preencher(hexa):
    return PatternFill("solid", start_color=hexa, end_color=hexa)


def ler(caminho):
    """Devolve [(grupo, [linhas])] a partir do CSV."""
    grupos = []
    with open(caminho, encoding="utf-8-sig", newline="") as arq:
        for linha in csv.DictReader(arq):
            atividade = (linha.get("Atividade") or "").strip()
            if not atividade:
                continue
            if not (linha.get("Realista") or "").strip():
                grupos.append((atividade, []))
            else:
                if not grupos:
                    grupos.append(("Atividades", []))
                grupos[-1][1].append(linha)
    return grupos


def gerar(fonte_csv, saida, titulo="Estimativa de esforço"):
    grupos = ler(fonte_csv)
    wb = Workbook()
    wb.properties.creator = tema.AUTORES
    wb.properties.lastModifiedBy = tema.AUTORES
    ws = wb.active
    ws.title = "Estimativa"
    fina = Side(style="thin", color=tema.LINHA)
    borda = Border(top=fina, bottom=fina, left=fina, right=fina)
    centro = Alignment(horizontal="center", vertical="center")
    quebra = Alignment(vertical="center", wrap_text=True)

    for i, largura in enumerate(LARGURAS):
        ws.column_dimensions[chr(65 + i)].width = largura

    ws["A1"] = f"{tema.PROJETO} — {titulo}"
    ws["A1"].font = Font(name=tema.FONTE_TITULO, size=18, bold=True, color=tema.MARCA)
    ws["A2"] = "Horas em três pontos. PERT = (Otimista + 4 × Realista + Pessimista) ÷ 6. Referências: Realista até 8 h; Pessimista até 3 × Otimista. Certeza: :( baixa, :| média, :) alta."
    ws["A2"].font = Font(name=tema.FONTE_TEXTO, size=10, color=tema.TEXTO_SUAVE)
    ws.row_dimensions[1].height = 30

    cab = 4
    for c, nome in enumerate(COLUNAS, start=1):
        cel = ws.cell(row=cab, column=c, value=nome)
        cel.font = Font(name=tema.FONTE_TEXTO, size=11, bold=True, color=tema.BRANCO)
        cel.fill = preencher(tema.MARCA)
        cel.alignment = Alignment(horizontal="center", vertical="center", wrap_text=True)
        cel.border = borda
    ws.row_dimensions[cab].height = 24
    ws.freeze_panes = ws.cell(row=cab + 1, column=3)

    linha = cab + 1
    subtotais, primeira_atividade = [], None
    for grupo, itens in grupos:
        ws.cell(row=linha, column=1, value=grupo)
        ws.merge_cells(start_row=linha, start_column=1, end_row=linha, end_column=len(COLUNAS))
        cel = ws.cell(row=linha, column=1)
        cel.font = Font(name=tema.FONTE_TITULO, size=12, bold=True, color=tema.MARCA)
        cel.fill = preencher(tema.FUNDO_FORTE)
        cel.alignment = Alignment(vertical="center", indent=1)
        ws.row_dimensions[linha].height = 22
        linha += 1
        inicio = linha
        primeira_atividade = primeira_atividade or linha
        for item in itens:
            valores = [
                (item.get("ID") or "").strip(),
                item["Atividade"].strip(),
                float(item["Otimista"].replace(",", ".")),
                float(item["Realista"].replace(",", ".")),
                float(item["Pessimista"].replace(",", ".")),
                f"=(C{linha}+4*D{linha}+E{linha})/6",
                f"=IF(C{linha}>0,E{linha}/C{linha},\"\")",
                *["X" if (item.get("Certeza") or "").strip() == simbolo else "" for simbolo in CERTEZAS],
                (item.get("Descrição") or "").strip(),
            ]
            for c, valor in enumerate(valores, start=1):
                if c == 1 and str(valor).isdigit():
                    valor = int(valor)
                cel = ws.cell(row=linha, column=c, value=valor)
                cel.font = Font(name=tema.FONTE_TEXTO, size=10.5, color=tema.TEXTO)
                cel.border = borda
                cel.alignment = quebra if c in (2, COL_DESCRICAO) else centro
                if c in (3, 4, 5, 6):
                    cel.number_format = "0.00"
                if c == 7:
                    cel.number_format = "0.00"
                    cel.font = Font(name=tema.FONTE_TEXTO, size=10.5, color=tema.TEXTO_SUAVE)
            linha += 1
        fim = linha - 1
        ws.cell(row=linha, column=2, value=f"Subtotal — {grupo}")
        for c, letra in ((3, "C"), (4, "D"), (5, "E"), (6, "F")):
            ws.cell(row=linha, column=c, value=f"=SUM({letra}{inicio}:{letra}{fim})" if fim >= inicio else 0)
        for c in range(1, len(COLUNAS) + 1):
            cel = ws.cell(row=linha, column=c)
            cel.font = Font(name=tema.FONTE_TEXTO, size=10.5, bold=True, color=tema.MARCA)
            cel.fill = preencher(tema.FUNDO)
            cel.border = borda
            cel.alignment = centro if c != 2 else Alignment(horizontal="right", vertical="center")
            if c in (3, 4, 5, 6):
                cel.number_format = "0.00"
        subtotais.append((grupo, linha))
        linha += 2
    ultima_atividade = linha - 3

    ws.cell(row=linha, column=2, value="TOTAL GERAL")
    for c, letra in ((3, "C"), (4, "D"), (5, "E"), (6, "F")):
        ws.cell(row=linha, column=c, value="=" + "+".join(f"{letra}{l}" for _, l in subtotais) if subtotais else 0)
    for c in range(1, len(COLUNAS) + 1):
        cel = ws.cell(row=linha, column=c)
        cel.font = Font(name=tema.FONTE_TEXTO, size=12, bold=True, color=tema.BRANCO)
        cel.fill = preencher(tema.MARCA)
        cel.alignment = centro if c != 2 else Alignment(horizontal="right", vertical="center")
        if c in (3, 4, 5, 6):
            cel.number_format = "0.00"
    ws.row_dimensions[linha].height = 24
    total_linha = linha

    if primeira_atividade and ultima_atividade >= primeira_atividade:
        for letra, simbolo in zip("HIJ", CERTEZAS):
            texto_cor, fundo = tema.SITUACOES[simbolo]
            faixa = f"{letra}{primeira_atividade}:{letra}{ultima_atividade}"
            ws.conditional_formatting.add(faixa, CellIsRule(
                operator="equal", formula=['"X"'], fill=preencher(fundo), font=Font(bold=True, color=texto_cor)))
            validacao = DataValidation(type="list", formula1='"X"', allow_blank=True)
            ws.add_data_validation(validacao)
            validacao.add(faixa)
        alerta = preencher(tema.SITUACOES[":("][1])
        vermelho = Font(bold=True, color=tema.SITUACOES[":("][0])
        # Referências do enunciado: Realista até 8 h (tarefa maior deve ser dividida); Pessimista até 3 × Otimista.
        ws.conditional_formatting.add(f"D{primeira_atividade}:D{ultima_atividade}", FormulaRule(
            formula=[f"AND(ISNUMBER(D{primeira_atividade}),D{primeira_atividade}>8)"],
            fill=alerta, font=vermelho))
        ws.conditional_formatting.add(f"G{primeira_atividade}:G{ultima_atividade}", FormulaRule(
            formula=[f"AND(ISNUMBER(G{primeira_atividade}),G{primeira_atividade}>3)"], fill=alerta, font=vermelho))

    ws.page_setup.orientation = "landscape"
    ws.page_setup.fitToWidth = 1
    ws.page_setup.fitToHeight = 0
    ws.sheet_properties.pageSetUpPr.fitToPage = True
    ws.print_title_rows = f"{cab}:{cab}"
    ws.sheet_view.showGridLines = False

    resumo = wb.create_sheet("Resumo")
    resumo.sheet_view.showGridLines = False
    for letra, largura in zip("ABCDEF", (38, 14, 14, 14, 14, 14)):
        resumo.column_dimensions[letra].width = largura
    resumo["A1"] = "Resumo por grupo"
    resumo["A1"].font = Font(name=tema.FONTE_TITULO, size=16, bold=True, color=tema.MARCA)
    for c, nome in enumerate(["Grupo", "Otimista (h)", "Realista (h)", "Pessimista (h)", "PERT (h)", "% do total"], start=1):
        cel = resumo.cell(row=3, column=c, value=nome)
        cel.font = Font(name=tema.FONTE_TEXTO, bold=True, color=tema.BRANCO)
        cel.fill = preencher(tema.MARCA)
        cel.alignment = centro
        cel.border = borda
    for n, (grupo, l) in enumerate(subtotais):
        r = 4 + n
        valores = [grupo] + [f"=Estimativa!{letra}{l}" for letra in "CDEF"] + [
            f"=IF(Estimativa!F{total_linha}>0,Estimativa!F{l}/Estimativa!F{total_linha},0)"]
        for c, valor in enumerate(valores, start=1):
            cel = resumo.cell(row=r, column=c, value=valor)
            cel.font = Font(name=tema.FONTE_TEXTO, color=tema.TEXTO)
            cel.border = borda
            cel.alignment = centro if c > 1 else Alignment(vertical="center", indent=1)
            cel.number_format = "0%" if c == 6 else "0.00"
            if n % 2:
                cel.fill = preencher(tema.FUNDO)
    r = 4 + len(subtotais)
    valores = ["Total"] + [f"=Estimativa!{letra}{total_linha}" for letra in "CDEF"] + [""]
    for c, valor in enumerate(valores, start=1):
        cel = resumo.cell(row=r, column=c, value=valor)
        cel.font = Font(name=tema.FONTE_TEXTO, bold=True, color=tema.MARCA)
        cel.fill = preencher(tema.FUNDO_FORTE)
        cel.border = borda
        cel.alignment = centro if c > 1 else Alignment(vertical="center", indent=1)
        cel.number_format = "0.00"

    # Resumo por certeza: onde estão os riscos do cronograma
    r += 3
    resumo.cell(row=r - 1, column=1, value="Resumo por certeza").font = Font(
        name=tema.FONTE_TITULO, size=16, bold=True, color=tema.MARCA)
    for c, nome in enumerate(["Certeza", "Atividades", "PERT (h)", "% do total"], start=1):
        cel = resumo.cell(row=r, column=c, value=nome)
        cel.font = Font(name=tema.FONTE_TEXTO, bold=True, color=tema.BRANCO)
        cel.fill = preencher(tema.MARCA)
        cel.alignment = centro
        cel.border = borda
    if primeira_atividade and ultima_atividade >= primeira_atividade:
        nomes = {":(": ":(  baixa", ":|": ":|  média", ":)": ":)  alta"}
        for n, (letra, simbolo) in enumerate(zip("HIJ", CERTEZAS), start=1):
            marca = f"Estimativa!{letra}{primeira_atividade}:{letra}{ultima_atividade}"
            horas = f"Estimativa!F{primeira_atividade}:F{ultima_atividade}"
            valores = [nomes[simbolo], f'=COUNTIF({marca},"X")', f'=SUMIF({marca},"X",{horas})',
                       f'=IF(Estimativa!F{total_linha}>0,SUMIF({marca},"X",{horas})/Estimativa!F{total_linha},0)']
            texto_cor, fundo = tema.SITUACOES[simbolo]
            for c, valor in enumerate(valores, start=1):
                cel = resumo.cell(row=r + n, column=c, value=valor)
                cel.font = Font(name=tema.FONTE_TEXTO, color=texto_cor if c == 1 else tema.TEXTO, bold=c == 1)
                cel.border = borda
                cel.alignment = centro if c > 1 else Alignment(vertical="center", indent=1)
                cel.number_format = {2: "0", 3: "0.00", 4: "0%"}.get(c, "General")
                if c == 1:
                    cel.fill = preencher(fundo)

    wb.calculation.fullCalcOnLoad = True  # o Excel recalcula as fórmulas ao abrir
    Path(saida).parent.mkdir(parents=True, exist_ok=True)
    wb.save(saida)
    return Path(saida)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    print("✅", gerar(sys.argv[1], sys.argv[2]))
