package br.com.fatecmogidascruzes.bookstore.core.web;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Decide a aparência da capa desenhada (fragments/ui.html :: bookCover) a partir dos dados do livro.
 * Nenhuma imagem é usada: a capa é montada em HTML/CSS (static/css/app.css, seção "Capas").
 *
 * - palette(book): paleta de cores = primeira categoria do livro (ficcao, fantasia, terror, biografia,
 *   tecnologia, desenvolvimento, historia, romance; "neutra" quando não houver categoria conhecida).
 * - variant(book): composição = book.id % 4 (0 moldura, 1 bloco, 2 faixa, 3 minimalista).
 *
 * Uso nos templates: ${@covers.palette(book)}, ${@covers.variant(book)}.
 */
@Component("covers")
public class BookCoverStyle {

    public static final List<String> PALETTES = List.of(
            "ficcao", "fantasia", "terror", "biografia", "tecnologia", "desenvolvimento", "historia", "romance");

    public static final int VARIANTS = 4;

    public String palette(Book book) {
        if (book == null || book.getCategories() == null || book.getCategories().isEmpty()) {
            return "neutra";
        }
        Category first = book.getCategories().get(0);
        return paletteForCategory(first != null ? first.getName() : null);
    }

    /** "Ficção Científica" -> "ficcao", "Desenvolvimento Pessoal" -> "desenvolvimento". */
    public String paletteForCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return "neutra";
        }
        String slug = Normalizer.normalize(categoryName, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .trim()
                .split("\\s+")[0];
        return PALETTES.contains(slug) ? slug : "neutra";
    }

    public int variant(Book book) {
        if (book == null || book.getId() == null) {
            return 0;
        }
        return (int) Math.floorMod(book.getId(), (long) VARIANTS);
    }

    public List<String> palettes() {
        return PALETTES;
    }
}
