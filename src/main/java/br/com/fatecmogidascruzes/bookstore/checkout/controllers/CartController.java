package br.com.fatecmogidascruzes.bookstore.checkout.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.AddBookToCart;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.RemoveCartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.UpdateCartItemQuantity;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
public class CartController {

    private final AddBookToCart addBookToCart;
    private final GetCart getCart;
    private final UpdateCartItemQuantity updateCartItemQuantity;
    private final RemoveCartItem removeCartItem;

    public CartController(
        AddBookToCart addBookToCart,
        GetCart getCart, 
        UpdateCartItemQuantity updateCartItemQuantity,
        RemoveCartItem removeCartItem
    ) {
        this.addBookToCart = addBookToCart;
        this.getCart = getCart;
        this.updateCartItemQuantity = updateCartItemQuantity;
        this.removeCartItem = removeCartItem;
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) {
            return "redirect:/customer-home";
        }

        Cart cart = getCart.execute(customerId);
        model.addAttribute("cart", cart);

        BigDecimal freight = cart.getItems().isEmpty() ? BigDecimal.ZERO : new BigDecimal("15.00");
        model.addAttribute("freight", freight);
        model.addAttribute("total", cart.getSubtotal().add(freight));

        return "customer-cart";
    }

    @PostMapping("/cart/add")
    public String add(
            @RequestParam("bookId") Long bookId,
            @RequestParam(value = "quantity", defaultValue = "1") Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
            
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) {
            return "redirect:/customer-home";
        }

        try {
            addBookToCart.execute(customerId, bookId, quantity);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/books/" + bookId;
        }

        return "redirect:/cart";
    }

    @PostMapping("/cart/update")
    public String updateQuantity(
            @RequestParam("bookId") Long bookId,
            @RequestParam("quantity") Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
            
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) return "redirect:/customer-home";

        try {
            updateCartItemQuantity.execute(customerId, bookId, quantity);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/cart";
    }

    @PostMapping("/cart/remove")
    public String remove(
            @RequestParam("bookId") Long bookId,
            HttpSession session) {
            
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) return "redirect:/customer-home";

        removeCartItem.execute(customerId, bookId);
        return "redirect:/cart";
    }
}
