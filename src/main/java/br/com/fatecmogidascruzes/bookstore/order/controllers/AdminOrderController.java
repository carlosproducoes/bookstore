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

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    /** Situações em que o administrador precisa agir: aparecem primeiro na lista. */
    private static final List<String> ORDER_ACTION_STATUSES = List.of("APROVADA", "EM TRANSPORTE");
    private static final List<String> ORDER_STATUSES = List.of(
            "EM PROCESSAMENTO", "APROVADA", "EM TRANSPORTE", "ENTREGUE",
            "EM TROCA", "TROCA AUTORIZADA", "TROCADO", "REPROVADA");
    private static final List<String> EXCHANGE_STATUSES = List.of("EM TROCA", "TROCA AUTORIZADA", "TROCADO");

    @GetMapping("/orders")
    public String listOrdersAndExchanges(
            @RequestParam(value = "exchangeFilter", required = false) String exchangeFilter,
            @RequestParam(value = "orderStatus", required = false) String orderStatus,
            Model model) {
        List<Exchange> allExchanges = exchangeRepository.findAllByOrderByIdDesc();
        List<Exchange> exchanges = hasText(exchangeFilter)
                ? allExchanges.stream().filter(ex -> exchangeFilter.equals(ex.getStatus())).toList()
                : allExchanges;

        List<Order> allOrders = orderRepository.findAllByOrderByIdDesc();
        List<Order> orders = allOrders.stream()
                .filter(o -> !hasText(orderStatus) || orderStatus.equals(o.getStatus()))
                .sorted(Comparator.comparing((Order o) -> !ORDER_ACTION_STATUSES.contains(o.getStatus())))
                .toList();

        model.addAttribute("orders", orders);
        model.addAttribute("exchanges", exchanges);
        model.addAttribute("exchangeFilter", exchangeFilter);
        model.addAttribute("orderStatus", orderStatus);
        model.addAttribute("exchangeCounts", countByStatus(EXCHANGE_STATUSES, allExchanges.stream().map(Exchange::getStatus).toList()));
        model.addAttribute("orderCounts", countByStatus(ORDER_STATUSES, allOrders.stream().map(Order::getStatus).toList()));
        model.addAttribute("exchangeTotal", allExchanges.size());
        model.addAttribute("orderTotal", allOrders.size());
        return "admin/orders/index";
    }

    /** Quantidade por situação, na ordem do fluxo; situações sem registro ficam de fora. */
    private static Map<String, Long> countByStatus(List<String> statuses, List<String> values) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String status : statuses) {
            long count = values.stream().filter(status::equals).count();
            if (count > 0) counts.put(status, count);
        }
        return counts;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    @PostMapping("/orders/{id}/dispatch")
    public String dispatchOrder(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            updateOrderStatus.dispatchOrder(id);
            redirectAttributes.addFlashAttribute("success", "Pedido #" + id + " despachado! Status alterado para EM TRANSPORTE.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/orders/{id}/deliver")
    public String deliverOrder(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            updateOrderStatus.confirmDelivery(id);
            redirectAttributes.addFlashAttribute("success", "Entrega do Pedido #" + id + " confirmada! Status alterado para ENTREGUE.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    @PostMapping("/exchanges/{id}/authorize")
    public String authorizeExchange(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            manageExchange.authorizeExchange(id);
            redirectAttributes.addFlashAttribute("success", "Troca #" + id + " autorizada! Status alterado para TROCA AUTORIZADA e cliente notificado.");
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
                    "Recebimento da Troca #" + id + " confirmado! Status alterado para TROCADO, cupom " + couponCode + " emitido ao cliente e itens reintegrados ao estoque.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }
}
