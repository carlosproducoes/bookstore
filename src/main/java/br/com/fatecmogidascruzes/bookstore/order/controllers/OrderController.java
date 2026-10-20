package br.com.fatecmogidascruzes.bookstore.order.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import br.com.fatecmogidascruzes.bookstore.order.usecases.CreateOrder;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    private final CreateOrder createOrder;
    private final GetCart getCart;
    private final OrderRepository orderRepository;

    public OrderController(CreateOrder createOrder, GetCart getCart, OrderRepository orderRepository) {
        this.createOrder = createOrder;
        this.getCart = getCart;
        this.orderRepository = orderRepository;
    }

    @PostMapping("/create")
    public String createOrder(
            @RequestParam(value = "simulateGatewayResult", defaultValue = "APPROVED") String simulateGatewayResult,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        CheckoutSession cs = (CheckoutSession) session.getAttribute("CHECKOUT_SESSION");

        if (customerId == null || cs == null) {
            return "redirect:/customer-home";
        }

        // Revalida o estoque antes de finalizar a compra (RN0032)
        List<String> stockAlerts = getCart.revalidateCartStock(customerId);
        if (!stockAlerts.isEmpty()) {
            Cart updatedCart = getCart.execute(customerId);
            redirectAttributes.addFlashAttribute("error", String.join(" ", stockAlerts));
            if (updatedCart.getActiveItems().isEmpty()) {
                return "redirect:/cart";
            }
            return "redirect:/checkout";
        }

        try {
            Long orderId = createOrder.execute(customerId, cs, simulateGatewayResult);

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
        Long orderId = (Long) model.getAttribute("orderId");
        if (orderId != null) {
            Order order = orderRepository.findById(orderId).orElse(null);
            model.addAttribute("order", order);
        }
        return "order-success";
    }
}
