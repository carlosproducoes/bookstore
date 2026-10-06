package br.com.fatecmogidascruzes.bookstore.catalog.controllers;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.usecases.FindBookById;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class BookDetailsController {

    private final FindBookById findBookById;

    public BookDetailsController(FindBookById findBookById) {
        this.findBookById = findBookById;
    }

    @GetMapping("/books/{id}")
    public String details(@PathVariable("id") Long id, Model model) {
        Book book = findBookById.execute(id);
        
        if (!book.getIsActive()) {
            return "redirect:/customer-home";
        }
        
        model.addAttribute("book", book);
        return "customer-book-details";
    }
}
