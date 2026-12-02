package br.com.fatecmogidascruzes.bookstore.catalog.controllers;

import br.com.fatecmogidascruzes.bookstore.catalog.repositories.CategoryRepository;
import br.com.fatecmogidascruzes.bookstore.catalog.usecases.FindActiveBooks;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final FindActiveBooks findActiveBooks;
    private final CategoryRepository categoryRepository;

    public CatalogController(FindActiveBooks findActiveBooks, CategoryRepository categoryRepository) {
        this.findActiveBooks = findActiveBooks;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/customer-home")
    public String index(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            Model model) {
        
        model.addAttribute("books", findActiveBooks.execute(title, isbn, author, category));
        
        model.addAttribute("categories", categoryRepository.findAllByOrderByNameAsc());
        model.addAttribute("hasFilter", hasText(title) || hasText(isbn) || hasText(author) || hasText(category));

        // Mantém o estado dos filtros na tela
        model.addAttribute("filterTitle", title);
        model.addAttribute("filterIsbn", isbn);
        model.addAttribute("filterAuthor", author);
        model.addAttribute("filterCategory", category);
        
        return "customer-home";
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
