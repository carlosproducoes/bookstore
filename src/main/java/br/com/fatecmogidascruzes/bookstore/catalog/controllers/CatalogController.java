package br.com.fatecmogidascruzes.bookstore.catalog.controllers;

import br.com.fatecmogidascruzes.bookstore.catalog.usecases.FindActiveBooks;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CatalogController {

    private final FindActiveBooks findActiveBooks;

    public CatalogController(FindActiveBooks findActiveBooks) {
        this.findActiveBooks = findActiveBooks;
    }

    @GetMapping("/customer-home")
    public String index(Model model) {
        model.addAttribute("books", findActiveBooks.execute());
        return "customer-home";
    }
}
