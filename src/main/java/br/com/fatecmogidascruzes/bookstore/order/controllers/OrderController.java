package br.com.fatecmogidascruzes.bookstore.order.controllers;

import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.usecases.GetCart;
import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import br.com.fatecmogidascruzes.bookstore.order.usecases.CreateOrder;
import br.com.fatecmogidascruzes.bookstore.order.usecases.RequestExchange;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrderController {

    private final CreateOrder createOrder;
    private final GetCart getCart;
    private final OrderRepository orderRepository;
    private final ExchangeRepository exchangeRepository;
    private final ExchangeCouponRepository exchangeCouponRepository;
    private final RequestExchange requestExchange;

    public OrderController(CreateOrder createOrder,
                           GetCart getCart,
                           OrderRepository orderRepository,
                           ExchangeRepository exchangeRepository,
                           ExchangeCouponRepository exchangeCouponRepository,
                           RequestExchange requestExchange) {
        this.createOrder = createOrder;
        this.getCart = getCart;
        this.orderRepository = orderRepository;
        this.exchangeRepository = exchangeRepository;
        this.exchangeCouponRepository = exchangeCouponRepository;
        this.requestExchange = requestExchange;
    }

    @PostMapping("/order/create")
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

    @GetMapping("/order/success")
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

    @GetMapping("/orders")
    public String myOrders(HttpSession session, Model model) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) {
            return "redirect:/customer-home";
        }

        List<Order> orders = orderRepository.findByCustomerIdOrderByIdDesc(customerId);
        List<ExchangeCoupon> coupons = exchangeCouponRepository.findByCustomerIdOrderByIdDesc(customerId);
        List<Exchange> authorizedExchanges = exchangeRepository.findByOrderCustomerIdAndStatusOrderByIdDesc(customerId, "TROCA AUTORIZADA");

        model.addAttribute("orders", orders);
        model.addAttribute("exchangeCoupons", coupons);
        model.addAttribute("authorizedExchanges", authorizedExchanges);

        return "customer-orders";
    }

    @PostMapping("/order/exchange")
    public String requestOrderExchange(
            @RequestParam("orderId") Long orderId,
            @RequestParam(value = "fullOrder", defaultValue = "false") boolean fullOrder,
            @RequestParam(value = "orderItemId", required = false) Long orderItemId,
            @RequestParam(value = "quantity", required = false) Integer quantity,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Long customerId = (Long) session.getAttribute("LOGGED_CUSTOMER_ID");
        if (customerId == null) {
            return "redirect:/customer-home";
        }

        try {
            requestExchange.execute(customerId, orderId, fullOrder, orderItemId, quantity);
            redirectAttributes.addFlashAttribute("success", "Solicitação de troca registrada com sucesso! Status alterado para EM TROCA (RF0040 / RN0041).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/orders";
    }
}
