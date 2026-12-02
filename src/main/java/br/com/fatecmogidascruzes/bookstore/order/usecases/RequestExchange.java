package br.com.fatecmogidascruzes.bookstore.order.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.core.audit.AuditService;
import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import br.com.fatecmogidascruzes.bookstore.order.entities.ExchangeItem;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderItem;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RequestExchange {

    private final OrderRepository orderRepository;
    private final ExchangeRepository exchangeRepository;
    private final AuditService auditService;

    public RequestExchange(OrderRepository orderRepository, ExchangeRepository exchangeRepository, AuditService auditService) {
        this.orderRepository = orderRepository;
        this.exchangeRepository = exchangeRepository;
        this.auditService = auditService;
    }

    @Transactional
    public Long execute(Long customerId, Long orderId, boolean fullOrder, Long orderItemId, Integer quantity) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Pedido não encontrado."));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Este pedido não pertence ao cliente logado.");
        }

        // RN0043: Somente itens de pedidos com status ENTREGUE poderão receber solicitação de troca
        if (!"ENTREGUE".equalsIgnoreCase(order.getStatus())) {
            throw new IllegalArgumentException("Somente pedidos com status ENTREGUE podem solicitar troca (RN0043). Status atual: " + order.getStatus());
        }

        Exchange exchange = new Exchange();
        exchange.setOrder(order);
        exchange.setStatus("EM TROCA");
        exchange.setRequestedAt(LocalDateTime.now());

        if (fullOrder) {
            for (OrderItem oi : order.getItems()) {
                if (!"TROCADO".equalsIgnoreCase(oi.getStatus()) && !"EM TROCA".equalsIgnoreCase(oi.getStatus())) {
                    oi.setStatus("EM TROCA");
                    ExchangeItem ei = new ExchangeItem();
                    ei.setOrderItem(oi);
                    ei.setQuantity(oi.getQuantity());
                    exchange.addItem(ei);
                }
            }
            if (exchange.getItems().isEmpty()) {
                throw new IllegalArgumentException("Não há itens elegíveis para troca neste pedido.");
            }
        } else {
            if (orderItemId == null) {
                throw new IllegalArgumentException("Selecione o item que deseja trocar.");
            }
            OrderItem oi = order.getItems().stream()
                    .filter(i -> i.getId().equals(orderItemId))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("Item do pedido não encontrado."));

            int reqQty = (quantity != null && quantity > 0) ? quantity : 1;
            if (reqQty > oi.getQuantity()) {
                throw new IllegalArgumentException("A quantidade para troca não pode superar a quantidade comprada (" + oi.getQuantity() + ").");
            }

            oi.setStatus("EM TROCA");
            ExchangeItem ei = new ExchangeItem();
            ei.setOrderItem(oi);
            ei.setQuantity(reqQty);
            exchange.addItem(ei);
        }

        // RN0041: O pedido passa para o status EM TROCA
        order.setStatus("EM TROCA");
        exchange = exchangeRepository.save(exchange);
        orderRepository.save(order);
        auditService.log("exchanges", exchange.getId(), "INSERT", "orderStatus=ENTREGUE", "status=EM TROCA,orderId=" + order.getId());

        return exchange.getId();
    }
}
