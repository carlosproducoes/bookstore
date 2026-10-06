package br.com.fatecmogidascruzes.bookstore.checkout.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.usecases.AddBookToCart;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CartController {

    private final AddBookToCart addBookToCart;

    public CartController(AddBookToCart addBookToCart) {
        this.addBookToCart = addBookToCart;
    }

    @PostMapping("/cart/add")
    public String add(
            @RequestParam("bookId") Long bookId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            HttpSession session
    ) {
           
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) {
            return "redirect:/customer-home";
        }

        try {
            addBookToCart.execute(customerId, bookId, quantity);
        } catch (IllegalArgumentException e) {
            return "redirect:/books/" + bookId + "?error=" + e.getMessage();
        }

        return "redirect:/customer-home?added=true";
    }
}
