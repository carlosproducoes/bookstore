"""
Markdown -> Word (.docx) com a identidade visual de scripts/docs/tema.py.

Uso: python scripts/docs/gerar_docx.py <fonte.md> <saida.docx>

Cabeçalho opcional da fonte (entre '---'): titulo, subtitulo, autores, versao, data, sumario (sim|nao).
Comandos no corpo: <!-- quebra -->, <!-- paisagem -->, <!-- retrato --> e <!-- sumario -->.
<!-- sumario --> põe o índice naquele ponto (até o 4º nível de título), no lugar do sumário depois da capa.
"""
import sys
from pathlib import Path

from docx import Document
from docx.enum.section import WD_ORIENT, WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

sys.path.insert(0, str(Path(__file__).resolve().parent))
import md  # noqa: E402
import tema  # noqa: E402


def cor(hexa):
    return RGBColor.from_string(hexa)


def fonte(run, nome, tamanho=None, hexa=None, negrito=None, italico=None):
    run.font.name = nome
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
        rfonts.set(qn(attr), nome)
    if tamanho:
        run.font.size = Pt(tamanho)
    if hexa:
        run.font.color.rgb = cor(hexa)
    if negrito is not None:
        run.font.bold = negrito
    if italico is not None:
        run.font.italic = italico


def sombrear(celula, hexa):
    tcpr = celula._element.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), hexa)
    tcpr.append(shd)


def bordas_tabela(tabela, hexa=tema.LINHA, lados=("top", "left", "bottom", "right", "insideH", "insideV")):
    tblpr = tabela._element.tblPr
    borders = OxmlElement("w:tblBorders")
    for lado in ("top", "left", "bottom", "right", "insideH", "insideV"):
        el = OxmlElement(f"w:{lado}")
        el.set(qn("w:val"), "single" if lado in lados else "nil")
        el.set(qn("w:sz"), "4")
        el.set(qn("w:space"), "0")
        el.set(qn("w:color"), hexa)
        borders.append(el)
    tblpr.append(borders)


def borda_paragrafo(paragrafo, lado, hexa, tamanho=12, espaco=4):
    ppr = paragrafo._element.get_or_add_pPr()
    pbdr = ppr.find(qn("w:pBdr"))
    if pbdr is None:
        pbdr = OxmlElement("w:pBdr")
        ppr.append(pbdr)
    el = OxmlElement(f"w:{lado}")
    el.set(qn("w:val"), "single")
    el.set(qn("w:sz"), str(tamanho))
    el.set(qn("w:space"), str(espaco))
    el.set(qn("w:color"), hexa)
    pbdr.append(el)


def campo(paragrafo, instrucao, texto_inicial="", **estilo):
    """Insere um campo do Word (PAGE, TOC...)."""
    def parte(tipo):
        run = paragrafo.add_run()
        el = OxmlElement("w:fldChar")
        el.set(qn("w:fldCharType"), tipo)
        run._element.append(el)
        return run

    parte("begin")
    run = paragrafo.add_run()
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = instrucao
    run._element.append(instr)
    parte("separate")
    resultado = paragrafo.add_run(texto_inicial)
    if estilo:
        fonte(resultado, **estilo)
    parte("end")


def escrever(paragrafo, texto, tamanho=None, hexa=None, negrito=None, nome=tema.FONTE_TEXTO):
    for trecho, b, i, codigo in md.trechos(texto):
        partes = trecho.split("\n")
        for n, parte in enumerate(partes):
            run = paragrafo.add_run(parte)
            fonte(run, tema.FONTE_CODIGO if codigo else nome,
                  (tamanho - 0.5 if tamanho and codigo else tamanho),
                  hexa, True if (b or negrito) else None, True if i else None)
            if n < len(partes) - 1:
                run.add_break(WD_BREAK.LINE)


class Gerador:
    def __init__(self, fonte_md, saida):
        self.fonte_md = Path(fonte_md)
        self.saida = Path(saida)
        self.meta, self.blocos = md.ler(self.fonte_md)
        self.doc = Document()
        self.figuras = 0
        self.titulo = self.meta.get("titulo") or next(
            (b[2] for b in self.blocos if b[0] == "h" and b[1] == 1), self.fonte_md.stem)

    # ---------- estrutura ----------
    def preparar(self):
        doc = self.doc
        sec = doc.sections[0]
        sec.page_width, sec.page_height = Cm(21), Cm(29.7)
        for lado in ("left_margin", "right_margin"):
            setattr(sec, lado, Cm(2.3))
        sec.top_margin, sec.bottom_margin = Cm(2.4), Cm(2.2)
        sec.different_first_page_header_footer = True

        normal = doc.styles["Normal"]
        normal.font.name = tema.FONTE_TEXTO
        normal.font.size = Pt(11)
        normal.font.color.rgb = cor(tema.TEXTO)
        normal.element.rPr.rFonts.set(qn("w:eastAsia"), tema.FONTE_TEXTO)
        normal.paragraph_format.space_after = Pt(8)
        normal.paragraph_format.line_spacing = 1.15

        for nivel, (tamanho, antes, depois) in {1: (20, 22, 8), 2: (15, 18, 6), 3: (12.5, 14, 4), 4: (11, 10, 3)}.items():
            estilo = doc.styles[f"Heading {nivel}"]
            estilo.font.name = tema.FONTE_TITULO
            estilo.font.size = Pt(tamanho)
            estilo.font.bold = True
            estilo.font.italic = False
            estilo.font.color.rgb = cor(tema.MARCA if nivel < 3 else tema.MARCA_SUAVE)
            rfonts = estilo.element.get_or_add_rPr().find(qn("w:rFonts"))
            if rfonts is None:
                rfonts = OxmlElement("w:rFonts")
                estilo.element.rPr.append(rfonts)
            for attr in ("w:ascii", "w:hAnsi", "w:cs", "w:eastAsia"):
                rfonts.set(qn(attr), tema.FONTE_TITULO)
            for attr in ("w:asciiTheme", "w:hAnsiTheme", "w:cstheme", "w:eastAsiaTheme"):
                if rfonts.get(qn(attr)) is not None:
                    del rfonts.attrib[qn(attr)]
            estilo.paragraph_format.space_before = Pt(antes)
            estilo.paragraph_format.space_after = Pt(depois)
            estilo.paragraph_format.keep_with_next = True

        cab = sec.header.paragraphs[0]
        cab.text = ""
        escrever(cab, f"{tema.PROJETO}  ·  {self.titulo}", 8.5, tema.TEXTO_SUAVE)
        borda_paragrafo(cab, "bottom", tema.LINHA, 4, 6)
        rod = sec.footer.paragraphs[0]
        rod.alignment = WD_ALIGN_PARAGRAPH.RIGHT
        escrever(rod, "Página ", 8.5, tema.TEXTO_SUAVE)
        campo(rod, "PAGE", "1", nome=tema.FONTE_TEXTO, tamanho=8.5, hexa=tema.TEXTO_SUAVE)

    def largura_util(self):
        sec = self.doc.sections[-1]
        return sec.page_width - sec.left_margin - sec.right_margin

    def capa(self):
        doc = self.doc
        for _ in range(5):
            doc.add_paragraph()
        p = doc.add_paragraph()
        escrever(p, tema.DISCIPLINA.upper(), 9.5, tema.DESTAQUE, True)
        p.paragraph_format.space_after = Pt(14)
        p = doc.add_paragraph()
        p.paragraph_format.space_after = Pt(6)
        p.paragraph_format.line_spacing = 1.0
        escrever(p, self.titulo, 34, tema.MARCA, True, tema.FONTE_TITULO)
        borda_paragrafo(p, "bottom", tema.DESTAQUE, 24, 10)
        if self.meta.get("subtitulo"):
            p = doc.add_paragraph()
            p.paragraph_format.space_before = Pt(10)
            escrever(p, self.meta["subtitulo"], 14, tema.TEXTO_SUAVE)
        for _ in range(9):
            doc.add_paragraph()
        linhas = [("Projeto", self.meta.get("projeto", tema.PROJETO + " — e-commerce de livros")),
                  ("Autores", self.meta.get("autores", "")),
                  ("Versão", self.meta.get("versao", "")),
                  ("Data", self.meta.get("data", ""))]
        linhas = [l for l in linhas if l[1]]
        tabela = doc.add_table(rows=len(linhas), cols=2)
        bordas_tabela(tabela, tema.LINHA, lados=("top", "bottom", "insideH"))
        for i, (rotulo, valor) in enumerate(linhas):
            a, b = tabela.rows[i].cells
            a.width, b.width = Cm(3.2), self.largura_util() - Cm(3.2)
            a.paragraphs[0].paragraph_format.space_after = Pt(3)
            b.paragraphs[0].paragraph_format.space_after = Pt(3)
            escrever(a.paragraphs[0], rotulo.upper(), 8.5, tema.TEXTO_SUAVE, True)
            escrever(b.paragraphs[0], valor, 10.5, tema.TEXTO)
        doc.add_page_break()

    def sumario(self, no_corpo=False):
        """Índice como campo TOC do Word. no_corpo: dentro de uma seção do documento, sem título próprio."""
        doc = self.doc
        niveis = 4 if no_corpo else 2
        if not no_corpo:
            p = doc.add_paragraph()
            escrever(p, "Sumário", 20, tema.MARCA, True, tema.FONTE_TITULO)
            p.paragraph_format.space_after = Pt(10)
        entradas = [(b[1], md.texto_puro(b[2])) for b in self.blocos if b[0] == "h" and b[1] <= niveis]
        if entradas and entradas[0][0] == 1 and entradas[0][1] == self.titulo:
            entradas = entradas[1:]
        p = doc.add_paragraph()
        p.paragraph_format.line_spacing = 1.3
        # Campo TOC: abre com as entradas já escritas; no Word, F9 atualiza e inclui as páginas.
        base = min((nivel for nivel, _ in entradas), default=1)
        if not no_corpo:
            base = 1
        texto = "\n".join("      " * (nivel - base) + titulo for nivel, titulo in entradas)
        run_inicio = p.add_run()
        el = OxmlElement("w:fldChar")
        el.set(qn("w:fldCharType"), "begin")
        run_inicio._element.append(el)
        run = p.add_run()
        instr = OxmlElement("w:instrText")
        instr.set(qn("xml:space"), "preserve")
        instr.text = f'TOC \\o "1-{niveis}" \\h \\z \\u'
        run._element.append(instr)
        run = p.add_run()
        el = OxmlElement("w:fldChar")
        el.set(qn("w:fldCharType"), "separate")
        run._element.append(el)
        linhas = texto.split("\n")
        for n, linha in enumerate(linhas):
            run = p.add_run(linha)
            recuado = linha.startswith(" ")
            fonte(run, tema.FONTE_TEXTO, 10 if recuado else 11, tema.TEXTO_SUAVE if recuado else tema.TEXTO,
                  None if recuado else True)
            if n < len(linhas) - 1:
                run.add_break(WD_BREAK.LINE)
        run = p.add_run()
        el = OxmlElement("w:fldChar")
        el.set(qn("w:fldCharType"), "end")
        run._element.append(el)
        if not no_corpo:
            doc.add_page_break()

    # ---------- blocos ----------
    def tabela(self, cabecalho, linhas):
        doc = self.doc
        tabela = doc.add_table(rows=1 + len(linhas), cols=len(cabecalho))
        tabela.alignment = WD_TABLE_ALIGNMENT.CENTER
        tabela.autofit = False
        bordas_tabela(tabela)
        largura = self.largura_util()
        pesos = tema.pesos_colunas(cabecalho, linhas)
        tamanho = 9 if len(cabecalho) >= 6 else 9.5 if len(cabecalho) >= 4 else 10

        trpr = tabela.rows[0]._tr.get_or_add_trPr()
        repetir = OxmlElement("w:tblHeader")
        trpr.append(repetir)

        for r, valores in enumerate([cabecalho] + linhas):
            linha = tabela.rows[r]
            nao_quebrar = OxmlElement("w:cantSplit")
            linha._tr.get_or_add_trPr().append(nao_quebrar)
            for c, valor in enumerate(valores):
                celula = linha.cells[c]
                celula.width = int(largura * pesos[c])
                p = celula.paragraphs[0]
                p.paragraph_format.space_after = Pt(2)
                p.paragraph_format.space_before = Pt(2)
                p.paragraph_format.line_spacing = 1.05
                puro = md.texto_puro(valor).strip()
                if r == 0:
                    sombrear(celula, tema.MARCA)
                    escrever(p, valor, tamanho, tema.BRANCO, True)
                elif puro in tema.SITUACOES:
                    texto_cor, fundo = tema.SITUACOES[puro]
                    sombrear(celula, fundo)
                    escrever(p, puro, tamanho, texto_cor, True)
                else:
                    if r % 2 == 0:
                        sombrear(celula, tema.FUNDO)
                    escrever(p, valor, tamanho, tema.TEXTO)
        espaco = doc.add_paragraph()
        espaco.paragraph_format.space_after = Pt(4)

    def imagem(self, legenda, caminho):
        from PIL import Image
        doc = self.doc
        arquivo = (self.fonte_md.parent / caminho).resolve()
        if not arquivo.exists():
            self.nota(f"[PENDENTE: figura {caminho} — {legenda}]")
            return
        with Image.open(arquivo) as im:
            largura_px, altura_px = im.size
        largura = self.largura_util()
        sec = doc.sections[-1]
        altura_max = int((sec.page_height - sec.top_margin - sec.bottom_margin) * 0.78)
        if largura * altura_px / largura_px > altura_max:
            largura = int(altura_max * largura_px / altura_px)
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p.paragraph_format.keep_with_next = True
        p.add_run().add_picture(str(arquivo), width=largura)
        if legenda:
            self.figuras += 1
            p = doc.add_paragraph()
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            escrever(p, f"Figura {self.figuras} — {legenda}", 9, tema.TEXTO_SUAVE)

    def nota(self, texto):
        tabela = self.doc.add_table(rows=1, cols=1)
        tabela.alignment = WD_TABLE_ALIGNMENT.CENTER
        celula = tabela.rows[0].cells[0]
        sombrear(celula, tema.FUNDO)
        tcpr = celula._element.get_or_add_tcPr()
        bordas = OxmlElement("w:tcBorders")
        esquerda = OxmlElement("w:left")
        esquerda.set(qn("w:val"), "single")
        esquerda.set(qn("w:sz"), "24")
        esquerda.set(qn("w:space"), "0")
        esquerda.set(qn("w:color"), tema.DESTAQUE)
        bordas.append(esquerda)
        tcpr.append(bordas)
        p = celula.paragraphs[0]
        p.paragraph_format.space_before = Pt(4)
        p.paragraph_format.space_after = Pt(4)
        escrever(p, texto, 10, tema.TEXTO)
        self.doc.add_paragraph().paragraph_format.space_after = Pt(2)

    def lista(self, tipo, itens):
        contadores = {}
        for nivel, texto in itens:
            if tipo == "ul":
                p = self.doc.add_paragraph(style="List Bullet" if nivel == 0 else "List Bullet 2")
            else:
                contadores[nivel] = contadores.get(nivel, 0) + 1
                for mais_fundo in [k for k in contadores if k > nivel]:
                    del contadores[mais_fundo]
                p = self.doc.add_paragraph()
                recuo = Cm(0.75 + 0.75 * nivel)
                p.paragraph_format.left_indent = recuo
                p.paragraph_format.first_line_indent = -Cm(0.6)
                rotulo = f"{contadores[nivel]}." if nivel == 0 else f"{chr(96 + contadores[nivel])})"
                escrever(p, rotulo + "\t", negrito=True, hexa=tema.DESTAQUE)
                p.paragraph_format.tab_stops.add_tab_stop(recuo)
            p.paragraph_format.space_after = Pt(3)
            escrever(p, texto)

    def secao(self, paisagem):
        nova = self.doc.add_section(WD_SECTION.NEW_PAGE)
        nova.different_first_page_header_footer = False
        if paisagem != (nova.orientation == WD_ORIENT.LANDSCAPE):
            nova.orientation = WD_ORIENT.LANDSCAPE if paisagem else WD_ORIENT.PORTRAIT
            nova.page_width, nova.page_height = nova.page_height, nova.page_width

    def gerar(self):
        self.preparar()
        self.capa()
        if self.meta.get("sumario", "sim").lower() != "nao" and ("cmd", "sumario") not in self.blocos:
            self.sumario()
        primeiro = True
        for bloco in self.blocos:
            tipo = bloco[0]
            if tipo == "h":
                if primeiro and bloco[1] == 1 and md.texto_puro(bloco[2]) == self.titulo:
                    primeiro = False
                    continue  # o título do documento já está na capa
                self.doc.add_heading(md.texto_puro(bloco[2]), level=min(bloco[1], 4))
            elif tipo == "p":
                escrever(self.doc.add_paragraph(), bloco[1])
            elif tipo in ("ul", "ol"):
                self.lista(tipo, bloco[1])
            elif tipo == "tabela":
                self.tabela(bloco[1], bloco[2])
            elif tipo == "img":
                self.imagem(bloco[1], bloco[2])
            elif tipo == "nota":
                self.nota(bloco[1])
            elif tipo == "codigo":
                p = self.doc.add_paragraph()
                p.paragraph_format.left_indent = Cm(0.4)
                run = p.add_run(bloco[1])
                fonte(run, tema.FONTE_CODIGO, 9, tema.MARCA_SUAVE)
                borda_paragrafo(p, "left", tema.LINHA, 18, 8)
            elif tipo == "cmd":
                if bloco[1] == "sumario":
                    self.sumario(no_corpo=True)
                elif bloco[1] == "quebra":
                    self.doc.add_page_break()
                elif bloco[1] in ("paisagem", "retrato"):
                    self.secao(bloco[1] == "paisagem")
            primeiro = False
        self.doc.core_properties.title = self.titulo
        self.doc.core_properties.author = self.meta.get("autores", "")
        self.doc.core_properties.last_modified_by = self.meta.get("autores", "")
        self.saida.parent.mkdir(parents=True, exist_ok=True)
        self.doc.save(self.saida)
        return self.saida


def gerar(fonte_md, saida):
    return Gerador(fonte_md, saida).gerar()


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    print("✅", gerar(sys.argv[1], sys.argv[2]))
