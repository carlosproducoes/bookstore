package br.com.fatecmogidascruzes.bookstore.catalog.controllers;

import br.com.fatecmogidascruzes.bookstore.catalog.usecases.FindActiveBooks;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final FindActiveBooks findActiveBooks;

    public CatalogController(FindActiveBooks findActiveBooks) {
        this.findActiveBooks = findActiveBooks;
    }

    @GetMapping("/customer-home")
    public String index(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            Model model) {
        
        model.addAttribute("books", findActiveBooks.execute(title, isbn, author, category));
        
        // Mantém o estado dos filtros na tela
        model.addAttribute("filterTitle", title);
        model.addAttribute("filterIsbn", isbn);
        model.addAttribute("filterAuthor", author);
        model.addAttribute("filterCategory", category);
        
        return "customer-home";
    }
}
