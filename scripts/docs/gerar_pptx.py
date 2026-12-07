"""
Roteiro em Markdown -> PowerPoint (.pptx) 16:9 com a identidade visual de scripts/docs/tema.py.

Uso: python scripts/docs/gerar_pptx.py <roteiro.md> <saida.pptx>

Formato do roteiro:
  ---                      cabeçalho: titulo, subtitulo, autores, data  -> slide de capa
  # Entrega 3 — Título     slide de abertura de seção (parágrafos logo abaixo viram subtítulo)
  ## Título do slide       slide de conteúdo: parágrafos, listas, tabelas e imagens
  Notas: texto             roteiro de fala; fica só no Markdown (anotações no .pptx
                           travam a pré-visualização do macOS)
  <!-- fonte: 10 -->       tamanho da fonte da próxima tabela
  <!-- kanban: 3 -->       desenha o quadro Kanban do retrato "Entrega 3" de docs/kanban.md

Deck cumulativo: `gerar(roteiro, saida, ate_entrega=N)` gera só a capa e as seções
"# Entrega 1" a "# Entrega N", para manter o histórico do que foi entregue em cada data.

Tabelas longas são divididas em vários slides ("continuação"). Imagem que ainda não
existe vira uma caixa "[PENDENTE: ...]" em vez de quebrar a geração.
"""
import math
import re
import sys
from pathlib import Path

from pptx import Presentation
from pptx.dml.color import RGBColor
from pptx.enum.shapes import MSO_SHAPE
from pptx.enum.text import MSO_ANCHOR, MSO_AUTO_SIZE, PP_ALIGN
from pptx.oxml.ns import qn
from pptx.util import Inches, Pt
from lxml import etree

sys.path.insert(0, str(Path(__file__).resolve().parent))
import gerar_kanban  # noqa: E402
import md  # noqa: E402
import tema  # noqa: E402

LARGURA, ALTURA = 13.333, 7.5
MARGEM = 0.65
TOPO_CORPO, BASE_CORPO = 1.55, 6.85


def cor(hexa):
    return RGBColor.from_string(hexa)


class Slide:
    def __init__(self, tipo, titulo, secao=""):
        self.tipo, self.titulo, self.secao = tipo, titulo, secao
        self.blocos, self.notas = [], []


def montar_slides(meta, blocos):
    slides = [Slide("capa", meta.get("titulo", tema.PROJETO))]
    atual, secao = None, ""
    for bloco in blocos:
        if bloco[0] == "h" and bloco[1] == 1:
            secao = md.texto_puro(bloco[2])
            atual = Slide("secao", secao, secao)
            slides.append(atual)
        elif bloco[0] == "h" and bloco[1] == 2:
            atual = Slide("conteudo", md.texto_puro(bloco[2]), secao)
            slides.append(atual)
        elif atual is None:
            continue
        elif bloco[0] == "p" and bloco[1].startswith("Notas:"):
            atual.notas.append(bloco[1][6:].strip())
        else:
            atual.blocos.append(bloco)
    return slides


def numero_entrega(secao):
    """Número em "Entrega N — Título"; None para a capa e para seções sem número."""
    achado = re.match(r"Entrega\s+(\d+)", secao or "")
    return int(achado.group(1)) if achado else None


def entregas(fonte_md):
    """Números das entregas que têm seção no roteiro, em ordem."""
    _, blocos = md.ler(Path(fonte_md))
    numeros = {numero_entrega(md.texto_puro(b[2])) for b in blocos if b[0] == "h" and b[1] == 1}
    return sorted(n for n in numeros if n is not None)


class Gerador:
    def __init__(self, fonte_md, saida, ate_entrega=None):
        self.fonte_md, self.saida = Path(fonte_md), Path(saida)
        self.meta, blocos = md.ler(self.fonte_md)
        self.slides = montar_slides(self.meta, blocos)
        if ate_entrega is not None:
            # a capa sempre entra; seção sem número (ou posterior) fica só no deck completo
            self.slides = [s for s in self.slides
                           if s.tipo == "capa" or (numero_entrega(s.secao) or 10**6) <= ate_entrega]
        self.prs = Presentation()
        self.prs.slide_width, self.prs.slide_height = Inches(LARGURA), Inches(ALTURA)
        self.numero = 0

    # ---------- primitivas ----------
    def novo(self, fundo=tema.BRANCO):
        slide = self.prs.slides.add_slide(self.prs.slide_layouts[6])
        slide.background.fill.solid()
        slide.background.fill.fore_color.rgb = cor(fundo)
        self.numero += 1
        return slide

    def retangulo(self, slide, x, y, w, h, hexa, linha=None):
        forma = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(x), Inches(y), Inches(w), Inches(h))
        if hexa:
            forma.fill.solid()
            forma.fill.fore_color.rgb = cor(hexa)
        else:
            forma.fill.background()
        if linha:
            forma.line.color.rgb = cor(linha)
            forma.line.width = Pt(0.75)
        else:
            forma.line.fill.background()
        forma.shadow.inherit = False
        return forma

    def caixa(self, slide, x, y, w, h, ancora=MSO_ANCHOR.TOP):
        forma = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
        tf = forma.text_frame
        tf.word_wrap = True
        tf.auto_size = MSO_AUTO_SIZE.NONE
        tf.vertical_anchor = ancora
        for lado in ("margin_left", "margin_right", "margin_top", "margin_bottom"):
            setattr(tf, lado, 0)
        return tf

    def texto(self, paragrafo, texto, tamanho, hexa=tema.TEXTO, negrito=False, nome=tema.FONTE_TEXTO):
        for trecho, b, i, codigo in md.trechos(texto):
            run = paragrafo.add_run()
            run.text = trecho.replace("\n", "\v")
            run.font.size = Pt(tamanho)
            run.font.name = tema.FONTE_CODIGO if codigo else nome
            run.font.bold = bool(b or negrito)
            run.font.italic = bool(i)
            run.font.color.rgb = cor(hexa)

    def linha_de_texto(self, slide, x, y, w, h, texto, tamanho, hexa=tema.TEXTO, negrito=False,
                       nome=tema.FONTE_TEXTO, alinhamento=PP_ALIGN.LEFT, ancora=MSO_ANCHOR.TOP):
        tf = self.caixa(slide, x, y, w, h, ancora)
        p = tf.paragraphs[0]
        p.alignment = alinhamento
        self.texto(p, texto, tamanho, hexa, negrito, nome)
        return tf

    @staticmethod
    def marcador(paragrafo, nivel, tamanho, simbolo="•"):
        ppr = paragrafo._p.get_or_add_pPr()
        recuo = Pt(tamanho * 0.9)
        ppr.set("marL", str(int(recuo * (nivel + 1))))
        ppr.set("indent", str(-int(recuo)))
        clr = etree.SubElement(ppr, qn("a:buClr"))
        srgb = etree.SubElement(clr, qn("a:srgbClr"))
        srgb.set("val", tema.DESTAQUE)
        bu = etree.SubElement(ppr, qn("a:buChar"))
        bu.set("char", simbolo)

    # ---------- slides fixos ----------
    def capa(self):
        slide = self.novo(tema.MARCA)
        self.retangulo(slide, 0, 0, 0.28, ALTURA, tema.DESTAQUE)
        self.linha_de_texto(slide, 1.0, 1.5, 11, 0.4, tema.DISCIPLINA.upper(), 13, tema.DESTAQUE_CLARO, True)
        self.linha_de_texto(slide, 1.0, 2.1, 11.3, 2.0, self.meta.get("titulo", tema.PROJETO), 50,
                            tema.BRANCO, True, tema.FONTE_TITULO, ancora=MSO_ANCHOR.MIDDLE)
        if self.meta.get("subtitulo"):
            self.linha_de_texto(slide, 1.0, 4.2, 11.3, 0.9, self.meta["subtitulo"], 22, tema.FUNDO_FORTE)
        self.retangulo(slide, 1.0, 5.45, 1.2, 0.05, tema.DESTAQUE)
        self.linha_de_texto(slide, 1.0, 5.7, 11, 0.4, self.meta.get("autores", ""), 18, tema.BRANCO, True)
        self.linha_de_texto(slide, 1.0, 6.15, 11, 0.4, self.meta.get("data", ""), 14, tema.DESTAQUE_CLARO)

    def abertura(self, s):
        slide = self.novo(tema.MARCA)
        self.retangulo(slide, 0, 0, 0.28, ALTURA, tema.DESTAQUE)
        rotulo, titulo = (s.titulo.split(" — ", 1) + [""])[:2] if " — " in s.titulo else ("", s.titulo)
        if rotulo:
            self.linha_de_texto(slide, 1.0, 2.2, 11, 0.5, rotulo.upper(), 16, tema.DESTAQUE_CLARO, True)
        self.linha_de_texto(slide, 1.0, 2.75, 11.3, 1.6, titulo, 42, tema.BRANCO, True, tema.FONTE_TITULO,
                            ancora=MSO_ANCHOR.MIDDLE)
        linhas = [b[1] for b in s.blocos if b[0] == "p"]
        if linhas:
            tf = self.caixa(slide, 1.0, 4.55, 11.3, 1.8)
            for n, linha in enumerate(linhas):
                p = tf.paragraphs[0] if n == 0 else tf.add_paragraph()
                p.space_after = Pt(6)
                self.texto(p, linha, 20, tema.FUNDO_FORTE)
        self.anotar(slide, s)

    def moldura(self, s, continuacao=False):
        slide = self.novo()
        self.retangulo(slide, 0, 0, LARGURA, 0.12, tema.MARCA)
        titulo = s.titulo + (" (continuação)" if continuacao else "")
        tamanho = 30 if len(titulo) <= 48 else 26 if len(titulo) <= 62 else 22
        self.linha_de_texto(slide, MARGEM, 0.45, LARGURA - 2 * MARGEM, 0.8, titulo, tamanho, tema.MARCA, True,
                            tema.FONTE_TITULO, ancora=MSO_ANCHOR.MIDDLE)
        self.retangulo(slide, MARGEM, 1.3, 0.9, 0.05, tema.DESTAQUE)
        rodape = tema.PROJETO + (f"  ·  {s.secao}" if s.secao else "")
        self.linha_de_texto(slide, MARGEM, 7.05, 10.5, 0.3, rodape, 10, tema.TEXTO_SUAVE)
        self.linha_de_texto(slide, LARGURA - MARGEM - 1, 7.05, 1, 0.3, str(self.numero), 10, tema.TEXTO_SUAVE,
                            alinhamento=PP_ALIGN.RIGHT)
        self.anotar(slide, s)
        return slide

    def anotar(self, slide, s):
        """As falas ("Notas:") ficam só no roteiro em Markdown: gravá-las no .pptx trava o QuickLook do macOS."""

    # ---------- corpo ----------
    @staticmethod
    def linhas_estimadas(texto, largura, tamanho):
        por_linha = max(8, int(largura * 150 / tamanho))
        return sum(max(1, math.ceil(len(parte) / por_linha)) for parte in md.texto_puro(texto).split("\n"))

    def altura_texto(self, blocos, largura, tamanho):
        linhas = 0.0
        for b in blocos:
            if b[0] in ("ul", "ol"):
                for nivel, item in b[1]:
                    linhas += self.linhas_estimadas(item, largura - 0.3 * (nivel + 1), tamanho) + 0.35
            else:
                linhas += self.linhas_estimadas(b[-1], largura, tamanho) + 0.5
        return linhas * tamanho * 1.22 / 72

    def escrever_texto(self, slide, blocos, x, y, w, h):
        tamanho = next((t for t in (22, 20, 18, 16, 14, 13, 12) if self.altura_texto(blocos, w, t) <= h), 11)
        tf = self.caixa(slide, x, y, w, h)
        primeiro = True

        def paragrafo():
            nonlocal primeiro
            p = tf.paragraphs[0] if primeiro else tf.add_paragraph()
            primeiro = False
            p.line_spacing = 1.08
            return p

        for b in blocos:
            if b[0] in ("ul", "ol"):
                contador = {}
                for nivel, item in b[1]:
                    p = paragrafo()
                    p.space_after = Pt(tamanho * 0.35)
                    tam = tamanho if nivel == 0 else tamanho - 2
                    if b[0] == "ul":
                        self.marcador(p, nivel, tam, "•" if nivel == 0 else "–")
                    else:
                        contador[nivel] = contador.get(nivel, 0) + 1
                        ppr = p._p.get_or_add_pPr()
                        ppr.set("marL", str(int(Pt(tam * 1.5) * (nivel + 1))))
                        ppr.set("indent", str(-int(Pt(tam * 1.5))))
                        self.texto(p, f"{contador[nivel]}.\t", tam, tema.DESTAQUE, True)
                    self.texto(p, item, tam, tema.TEXTO if nivel == 0 else tema.TEXTO_SUAVE)
            elif b[0] == "h":
                p = paragrafo()
                p.space_before = Pt(tamanho * 0.3)
                p.space_after = Pt(tamanho * 0.25)
                self.texto(p, b[2], tamanho, tema.DESTAQUE, True)
            elif b[0] == "nota":
                p = paragrafo()
                p.space_after = Pt(tamanho * 0.5)
                self.texto(p, b[1], max(tamanho - 2, 11), tema.TEXTO_SUAVE)
            else:
                p = paragrafo()
                p.space_after = Pt(tamanho * 0.5)
                self.texto(p, b[1], tamanho)
        return tamanho

    def imagem(self, slide, legenda, caminho, x, y, w, h):
        from PIL import Image
        arquivo = (self.fonte_md.parent / caminho).resolve()
        h_img = h - (0.35 if legenda else 0)
        if not arquivo.exists():
            forma = self.retangulo(slide, x, y, w, h_img, tema.FUNDO, tema.LINHA)
            tf = forma.text_frame
            tf.word_wrap = True
            tf.vertical_anchor = MSO_ANCHOR.MIDDLE
            tf.paragraphs[0].alignment = PP_ALIGN.CENTER
            self.texto(tf.paragraphs[0], f"[PENDENTE: captura {caminho}]", 14, tema.TEXTO_SUAVE)
        else:
            with Image.open(arquivo) as im:
                proporcao = im.size[0] / im.size[1]
            if w / h_img > proporcao:
                lw, lh = h_img * proporcao, h_img
            else:
                lw, lh = w, w / proporcao
            foto = slide.shapes.add_picture(str(arquivo), Inches(x + (w - lw) / 2), Inches(y + (h_img - lh) / 2),
                                            Inches(lw), Inches(lh))
            foto.line.color.rgb = cor(tema.LINHA)
            foto.line.width = Pt(0.75)
        if legenda:
            self.linha_de_texto(slide, x, y + h_img + 0.06, w, 0.3, legenda, 11, tema.TEXTO_SUAVE,
                                alinhamento=PP_ALIGN.CENTER)

    def imagens(self, slide, imgs, x, y, w, h):
        por_linha = len(imgs) if len(imgs) <= 3 else math.ceil(len(imgs) / 2)
        linhas = math.ceil(len(imgs) / por_linha)
        vao = 0.25
        cw = (w - vao * (por_linha - 1)) / por_linha
        ch = (h - vao * (linhas - 1)) / linhas
        for n, (_, legenda, caminho) in enumerate(imgs):
            self.imagem(slide, legenda, caminho, x + (n % por_linha) * (cw + vao), y + (n // por_linha) * (ch + vao), cw, ch)

    # ---------- quadro Kanban ----------
    CARDS_POR_COLUNA = 8

    @staticmethod
    def retrato_kanban(entrega):
        retratos = gerar_kanban.ler(gerar_kanban.KANBAN.read_text(encoding="utf-8"))
        retrato = next((r for r in retratos if re.match(rf"## Entrega {entrega}\b", r["titulo"])), None)
        if retrato is None:
            raise ValueError(f"docs/kanban.md não tem o retrato da Entrega {entrega}")
        return retrato

    def entrega_anterior(self, entrega):
        """Maior número de entrega com seção no roteiro antes de `entrega` (None se for a primeira)."""
        numeros = {numero_entrega(s.secao) for s in self.slides if s.tipo == "secao"}
        anteriores = [n for n in numeros if n is not None and n < entrega]
        return max(anteriores) if anteriores else None

    def kanban(self, s, entrega):
        """
        Quadro do retrato "Entrega N" de docs/kanban.md, em quantos slides forem precisos.

        To do e In progress listam tudo. Done lista o que foi concluído depois da entrega anterior
        que tem seção no deck (do mais recente para o mais antigo); o que já estava concluído nela
        vira "+ N cards de entregas anteriores", só no último slide.
        """
        retrato = self.retrato_kanban(entrega)
        anterior = self.entrega_anterior(entrega)
        ja_feitos = set(self.retrato_kanban(anterior)["done"]) if anterior is not None else set()
        feitos = [c for c in retrato["done"] if c not in ja_feitos][::-1]
        antigos = len(retrato["done"]) - len(feitos)
        colunas = [("To do", retrato["todo"], len(retrato["todo"])),
                   ("In progress", retrato["prog"], len(retrato["prog"])),
                   ("Done", feitos, len(retrato["done"]))]
        limite = self.CARDS_POR_COLUNA
        paginas = max(1, max(math.ceil(len(cards) / limite) for _, cards, _ in colunas))
        for pagina in range(paginas):
            titulo = s.titulo if paginas == 1 else f"{s.titulo} {pagina + 1}/{paginas}"
            slide = self.moldura(Slide("conteudo", titulo, s.secao))
            fatias = [(nome, cards[pagina * limite:(pagina + 1) * limite], total, not cards)
                      for nome, cards, total in colunas]
            rodape = f"+ {antigos} cards de entregas anteriores" if antigos and pagina == paginas - 1 else ""
            self.quadro_kanban(slide, fatias, rodape, MARGEM, TOPO_CORPO, LARGURA - 2 * MARGEM,
                               BASE_CORPO - TOPO_CORPO)

    def quadro_kanban(self, slide, colunas, rodape_done, x, y, w, h):
        """Uma página do quadro. colunas: (nome, cards da página, total do retrato, coluna vazia no retrato)."""
        vao, h_cab, folga, h_rodape = 0.25, 0.46, 0.08, 0.34
        cw = (w - 2 * vao) / 3
        limite = self.CARDS_POR_COLUNA
        # a faixa do rodapé é reservada em todas as colunas, para os cards terem o mesmo tamanho
        h_card = (h - h_cab - h_rodape - folga * (limite + 1)) / limite
        for n, (nome, cards, total, vazia) in enumerate(colunas):
            cx = x + n * (cw + vao)
            self.retangulo(slide, cx, y, cw, h, tema.FUNDO, tema.LINHA)
            self.retangulo(slide, cx, y, cw, h_cab, tema.MARCA)
            self.linha_de_texto(slide, cx + 0.15, y, cw - 1.1, h_cab, nome.upper(), 13, tema.BRANCO, True,
                                ancora=MSO_ANCHOR.MIDDLE)
            self.linha_de_texto(slide, cx + cw - 0.95, y, 0.8, h_cab, str(total), 15, tema.DESTAQUE_CLARO, True,
                                alinhamento=PP_ALIGN.RIGHT, ancora=MSO_ANCHOR.MIDDLE)
            cy = y + h_cab + folga
            if vazia:
                self.linha_de_texto(slide, cx, cy + 0.1, cw, 0.4, "Nenhum card", 12, tema.TEXTO_SUAVE,
                                    alinhamento=PP_ALIGN.CENTER)
            for card in cards:
                self.card_kanban(slide, card, cx + folga, cy, cw - 2 * folga, h_card)
                cy += h_card + folga
            if nome == "Done" and rodape_done:
                self.linha_de_texto(slide, cx, y + h - h_rodape - 0.04, cw, h_rodape, rodape_done, 12,
                                    tema.TEXTO_SUAVE, True, alinhamento=PP_ALIGN.CENTER, ancora=MSO_ANCHOR.MIDDLE)

    def card_kanban(self, slide, card, x, y, w, h):
        achado = re.match(r"\[([^\]]+)\]\s*(.*)", card)
        etiqueta, texto = (achado.group(1), achado.group(2)) if achado else ("", card)
        tamanho = 10.5
        # duas linhas: largura útil em caracteres, descontada a etiqueta na primeira linha
        por_linha = int((w - 0.2) * 72 / (tamanho * 0.47))
        maximo = 2 * por_linha - len(etiqueta) - 4
        if len(texto) > maximo:
            texto = texto[:maximo - 1].rsplit(" ", 1)[0] + "…"
        self.retangulo(slide, x, y, w, h, tema.BRANCO, tema.LINHA)
        self.retangulo(slide, x, y, 0.05, h, tema.ETIQUETAS.get(etiqueta, tema.TEXTO_SUAVE))
        tf = self.caixa(slide, x + 0.14, y, w - 0.2, h, MSO_ANCHOR.MIDDLE)
        p = tf.paragraphs[0]
        if etiqueta:
            self.texto(p, etiqueta + "  ", 8.5, tema.ETIQUETAS.get(etiqueta, tema.TEXTO_SUAVE), True)
        run = p.add_run()  # texto puro: o card não é Markdown
        run.text = texto
        run.font.size = Pt(tamanho)
        run.font.name = tema.FONTE_TEXTO
        run.font.color.rgb = cor(tema.TEXTO)

    def paginar_tabela(self, cabecalho, linhas, larguras, tamanho, altura_primeira, altura_demais):
        def altura_linha(valores):
            n = max(self.linhas_estimadas(v, larguras[c] - 0.16, tamanho) for c, v in enumerate(valores))
            return n * tamanho * 1.2 / 72 + 0.13

        alturas = [altura_linha(l) for l in linhas]
        h_cab = altura_linha(cabecalho)
        paginas, atual, usado, limite = [], [], h_cab, altura_primeira
        for linha, a in zip(linhas, alturas):
            if atual and usado + a > limite:
                paginas.append(atual)
                atual, usado, limite = [], h_cab, altura_demais
            atual.append((linha, a))
            usado += a
        if atual:
            paginas.append(atual)
        return paginas, h_cab

    def tabela(self, slide, cabecalho, pagina, h_cab, larguras, tamanho, x, y):
        forma = slide.shapes.add_table(1 + len(pagina), len(cabecalho), Inches(x), Inches(y),
                                       Inches(sum(larguras)), Inches(h_cab + sum(a for _, a in pagina)))
        tabela = forma.table
        for c, largura in enumerate(larguras):
            tabela.columns[c].width = Inches(largura)
        tabela.rows[0].height = Inches(h_cab)
        for r, (valores, a) in enumerate([(cabecalho, h_cab)] + pagina):
            tabela.rows[r].height = Inches(a)
            for c, valor in enumerate(valores):
                celula = tabela.cell(r, c)
                celula.margin_left = celula.margin_right = Inches(0.08)
                celula.margin_top = celula.margin_bottom = Inches(0.04)
                celula.vertical_anchor = MSO_ANCHOR.MIDDLE
                celula.fill.solid()
                p = celula.text_frame.paragraphs[0]
                celula.text_frame.word_wrap = True
                puro = md.texto_puro(valor).strip()
                if r == 0:
                    celula.fill.fore_color.rgb = cor(tema.MARCA)
                    self.texto(p, valor, tamanho, tema.BRANCO, True)
                elif puro in tema.SITUACOES:
                    texto_cor, fundo = tema.SITUACOES[puro]
                    celula.fill.fore_color.rgb = cor(fundo)
                    self.texto(p, puro, tamanho, texto_cor, True)
                else:
                    celula.fill.fore_color.rgb = cor(tema.FUNDO if r % 2 == 0 else tema.BRANCO)
                    self.texto(p, valor, tamanho)

    def conteudo(self, s):
        util = LARGURA - 2 * MARGEM
        altura = BASE_CORPO - TOPO_CORPO
        textos, tabelas, imgs, fonte_tabela, kanban = [], [], [], None, None
        for b in s.blocos:
            if b[0] == "tabela":
                tabelas.append((b, fonte_tabela))
                fonte_tabela = None
            elif b[0] == "img":
                imgs.append(b)
            elif b[0] == "cmd":
                if b[1].startswith("fonte:"):
                    fonte_tabela = float(b[1].split(":")[1])
                elif b[1].startswith("kanban:"):
                    kanban = int(b[1].split(":")[1])
            elif b[0] != "codigo":
                textos.append(b)

        if kanban is not None:  # o quadro ocupa o slide inteiro e cria as próprias páginas
            self.kanban(s, kanban)
            return

        slide = self.moldura(s)
        y = TOPO_CORPO

        if tabelas:
            if textos:
                h_texto = min(self.altura_texto(textos, util, 16) + 0.1, altura * 0.4)
                self.escrever_texto(slide, textos, MARGEM, y, util, h_texto)
                y += h_texto + 0.15
            for n, ((_, cabecalho, linhas), fonte) in enumerate(tabelas):
                tamanho = fonte or {1: 14, 2: 14, 3: 13, 4: 12}.get(len(cabecalho), 11 if len(cabecalho) <= 6 else 10)
                larguras = [util * p for p in tema.pesos_colunas(cabecalho, linhas, minimo=6, maximo=60)]
                paginas, h_cab = self.paginar_tabela(cabecalho, linhas, larguras, tamanho, BASE_CORPO - y, altura)
                for i, pagina in enumerate(paginas):
                    if i > 0:
                        slide = self.moldura(s, continuacao=True)
                        y = TOPO_CORPO
                    self.tabela(slide, cabecalho, pagina, h_cab, larguras, tamanho, MARGEM, y)
                    y += h_cab + sum(a for _, a in pagina) + 0.25
            return

        if imgs and textos:
            if len(imgs) == 1:
                w_texto = util * 0.4
                self.escrever_texto(slide, textos, MARGEM, y, w_texto, altura)
                self.imagens(slide, imgs, MARGEM + w_texto + 0.35, y, util - w_texto - 0.35, altura)
            else:
                h_texto = min(self.altura_texto(textos, util, 16) + 0.1, altura * 0.35)
                self.escrever_texto(slide, textos, MARGEM, y, util, h_texto)
                self.imagens(slide, imgs, MARGEM, y + h_texto + 0.15, util, altura - h_texto - 0.15)
        elif imgs:
            self.imagens(slide, imgs, MARGEM, y, util, altura)
        elif textos:
            self.escrever_texto(slide, textos, MARGEM, y, util, altura)

    def gerar(self):
        for s in self.slides:
            if s.tipo == "capa":
                self.capa()
            elif s.tipo == "secao":
                self.abertura(s)
            else:
                self.conteudo(s)
        self.prs.core_properties.title = self.meta.get("titulo", tema.PROJETO)
        self.prs.core_properties.author = self.meta.get("autores", "")
        self.prs.core_properties.last_modified_by = self.meta.get("autores", "")
        self.saida.parent.mkdir(parents=True, exist_ok=True)
        self.prs.save(self.saida)
        return self.saida, self.numero


def gerar(fonte_md, saida, ate_entrega=None):
    return Gerador(fonte_md, saida, ate_entrega).gerar()


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    arquivo, total = gerar(sys.argv[1], sys.argv[2])
    print(f"✅ {arquivo} ({total} slides)")
