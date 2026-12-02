package br.com.fatecmogidascruzes.bookstore.order.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.core.audit.AuditService;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderItem;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateOrderStatus {

    private final OrderRepository orderRepository;
    private final AuditService auditService;

    public UpdateOrderStatus(OrderRepository orderRepository, AuditService auditService) {
        this.orderRepository = orderRepository;
        this.auditService = auditService;
    }

    @Transactional
    public void dispatchOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));

        if (!"APROVADA".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Somente pedidos com status APROVADA podem ser despachados (RN0039). Status atual: " + order.getStatus());
        }

        String oldStatus = order.getStatus();
        order.setStatus("EM TRANSPORTE");
        for (OrderItem oi : order.getItems()) {
            oi.setStatus("EM TRANSPORTE");
        }
        orderRepository.save(order);
        auditService.log("orders", order.getId(), "UPDATE", "status=" + oldStatus, "status=EM TRANSPORTE");
    }

    @Transactional
    public void confirmDelivery(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));

        if (!"EM TRANSPORTE".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Somente pedidos com status EM TRANSPORTE podem ter entrega confirmada (RN0040). Status atual: " + order.getStatus());
        }

        String oldStatus = order.getStatus();
        order.setStatus("ENTREGUE");
        for (OrderItem oi : order.getItems()) {
            oi.setStatus("ENTREGUE");
        }
        orderRepository.save(order);
        auditService.log("orders", order.getId(), "UPDATE", "status=" + oldStatus, "status=ENTREGUE");
    }
}
