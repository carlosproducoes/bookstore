package br.com.fatecmogidascruzes.bookstore.order.controllers;

import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import br.com.fatecmogidascruzes.bookstore.order.usecases.ManageExchange;
import br.com.fatecmogidascruzes.bookstore.order.usecases.UpdateOrderStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminOrderController {

    private final OrderRepository orderRepository;
    private final ExchangeRepository exchangeRepository;
    private final UpdateOrderStatus updateOrderStatus;
    private final ManageExchange manageExchange;

    public AdminOrderController(OrderRepository orderRepository,
                                ExchangeRepository exchangeRepository,
                                UpdateOrderStatus updateOrderStatus,
                                ManageExchange manageExchange) {
        this.orderRepository = orderRepository;
        this.exchangeRepository = exchangeRepository;
        this.updateOrderStatus = updateOrderStatus;
        this.manageExchange = manageExchange;
    }

    @GetMapping("/orders")
    public String listOrdersAndExchanges(
            @RequestParam(value = "exchangeFilter", required = false) String exchangeFilter,
            Model model) {
        List<Order> orders = orderRepository.findAllByOrderByIdDesc();
        List<Exchange> exchanges;
        if (exchangeFilter != null && !exchangeFilter.isBlank()) {
            exchanges = exchangeRepository.findByStatusOrderByIdDesc(exchangeFilter);
        } else {
            exchanges = exchangeRepository.findAllByOrderByIdDesc();
        }

        model.addAttribute("orders", orders);
        model.addAttribute("exchanges", exchanges);
        model.addAttribute("exchangeFilter", exchangeFilter);
        return "admin/orders/index";
    }

    @PostMapping("/orders/{id}/dispatch")
    public String dispatchOrder(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            updateOrderStatus.dispatchOrder(id);
            redirectAttributes.addFlashAttribute("success", "Pedido #" + id + " despachado! Status alterado para EM TRANSPORTE (RF0038 / RN0039).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{id}/deliver")
    public String deliverOrder(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            updateOrderStatus.confirmDelivery(id);
            redirectAttributes.addFlashAttribute("success", "Entrega do Pedido #" + id + " confirmada! Status alterado para ENTREGUE (RF0039 / RN0040).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/exchanges/{id}/authorize")
    public String authorizeExchange(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            manageExchange.authorizeExchange(id);
            redirectAttributes.addFlashAttribute("success", "Troca #" + id + " autorizada! Status alterado para TROCA AUTORIZADA e cliente notificado (RF0041 / RNF0046).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/exchanges/{id}/confirm-receipt")
    public String confirmReceipt(
            @PathVariable("id") Long id,
            @RequestParam(value = "returnToInventory", defaultValue = "true") boolean returnToInventory,
            RedirectAttributes redirectAttributes) {
        try {
            String couponCode = manageExchange.confirmReceipt(id, returnToInventory);
            redirectAttributes.addFlashAttribute("success",
                    "Recebimento da Troca #" + id + " confirmado! Status alterado para TROCADO, cupom " + couponCode + " emitido ao cliente e itens reintegrados ao estoque (RF0043 / RN0042 / RF0044 / RF0054).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
