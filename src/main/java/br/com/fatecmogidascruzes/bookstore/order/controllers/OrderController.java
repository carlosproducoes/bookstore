package br.com.fatecmogidascruzes.bookstore.order.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.order.usecases.CreateOrder;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/order")
public class OrderController {

    private final CreateOrder createOrder;

    public OrderController(CreateOrder createOrder) {
        this.createOrder = createOrder;
    }

    @PostMapping("/create")
    public String createOrder(HttpSession session, RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        CheckoutSession cs = (CheckoutSession) session.getAttribute("CHECKOUT_SESSION");

        if (customerId == null || cs == null) {
            return "redirect:/customer-home";
        }

        try {
            Long orderId = createOrder.execute(customerId, cs);

            session.removeAttribute("CHECKOUT_SESSION");

            redirectAttributes.addFlashAttribute("orderId", orderId);
            return "redirect:/order/success";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/success")
    public String successPage(Model model) {
        if (!model.containsAttribute("orderId")) {
            return "redirect:/customer-home";
        }
        return "order-success";
    }
}
