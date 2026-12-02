package br.com.fatecmogidascruzes.bookstore.order.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.InventoryEntry;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.InventoryEntryRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.core.audit.AuditService;
import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import br.com.fatecmogidascruzes.bookstore.order.entities.ExchangeItem;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.repositories.ExchangeRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ManageExchange {

    private final ExchangeRepository exchangeRepository;
    private final OrderRepository orderRepository;
    private final ExchangeCouponRepository exchangeCouponRepository;
    private final InventoryEntryRepository inventoryEntryRepository;
    private final AuditService auditService;

    public ManageExchange(ExchangeRepository exchangeRepository,
                          OrderRepository orderRepository,
                          ExchangeCouponRepository exchangeCouponRepository,
                          InventoryEntryRepository inventoryEntryRepository,
                          AuditService auditService) {
        this.exchangeRepository = exchangeRepository;
        this.orderRepository = orderRepository;
        this.exchangeCouponRepository = exchangeCouponRepository;
        this.inventoryEntryRepository = inventoryEntryRepository;
        this.auditService = auditService;
    }

    @Transactional
    public void authorizeExchange(Long exchangeId) {
        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new NotFoundException("Solicitação de troca não encontrada."));

        if (!"EM TROCA".equalsIgnoreCase(exchange.getStatus())) {
            throw new IllegalArgumentException("Somente solicitações com status EM TROCA podem ser autorizadas (RF0041). Status atual: " + exchange.getStatus());
        }

        String oldStatus = exchange.getStatus();
        exchange.setStatus("TROCA AUTORIZADA");

        Order order = exchange.getOrder();
        order.setStatus("TROCA AUTORIZADA");
        for (ExchangeItem ei : exchange.getItems()) {
            ei.getOrderItem().setStatus("TROCA AUTORIZADA");
        }

        exchangeRepository.save(exchange);
        orderRepository.save(order);
        auditService.log("exchanges", exchange.getId(), "UPDATE", "status=" + oldStatus, "status=TROCA AUTORIZADA");
    }

    @Transactional
    public String confirmReceipt(Long exchangeId, boolean returnToInventory) {
        Exchange exchange = exchangeRepository.findById(exchangeId)
                .orElseThrow(() -> new NotFoundException("Solicitação de troca não encontrada."));

        if (!"TROCA AUTORIZADA".equalsIgnoreCase(exchange.getStatus()) && !"EM TROCA".equalsIgnoreCase(exchange.getStatus())) {
            throw new IllegalArgumentException("Somente trocas com status TROCA AUTORIZADA ou EM TROCA podem ter recebimento confirmado (RF0043).");
        }

        String oldStatus = exchange.getStatus();
        exchange.setStatus("TROCADO");
        exchange.setReturnToInventory(returnToInventory);
        exchange.setResolvedAt(LocalDateTime.now());

        Order order = exchange.getOrder();
        order.setStatus("TROCADO");

        BigDecimal couponValue = BigDecimal.ZERO;

        for (ExchangeItem ei : exchange.getItems()) {
            ei.getOrderItem().setStatus("TROCADO");
            BigDecimal itemRefund = ei.getOrderItem().getUnitPrice().multiply(BigDecimal.valueOf(ei.getQuantity()));
            couponValue = couponValue.add(itemRefund);

            // RF0054: Realizar a reentrada dos itens trocados no estoque
            if (returnToInventory) {
                Long bookId = ei.getOrderItem().getBook().getId();
                List<InventoryEntry> entries = inventoryEntryRepository.findByBookIdOrderByEntryDateAscIdAsc(bookId);
                if (!entries.isEmpty()) {
                    InventoryEntry entry = entries.get(0);
                    entry.setQuantity(entry.getQuantity() + ei.getQuantity());
                    inventoryEntryRepository.save(entry);
                } else {
                    InventoryEntry newEntry = new InventoryEntry();
                    newEntry.setBook(ei.getOrderItem().getBook());
                    newEntry.setSupplierId(1L);
                    newEntry.setQuantity(ei.getQuantity());
                    newEntry.setCostPrice(new BigDecimal("20.00"));
                    newEntry.setEntryDate(LocalDate.now());
                    newEntry.setCreatedAt(LocalDateTime.now());
                    inventoryEntryRepository.save(newEntry);
                }
            }
        }

        // RF0044: Gerar cupom de troca ao confirmar o recebimento dos itens e disponibilizá-lo ao cliente
        ExchangeCoupon coupon = new ExchangeCoupon();
        coupon.setCustomer(order.getCustomer());
        String couponCode = "TROCA-" + order.getId() + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase();
        coupon.setCode(couponCode);
        coupon.setValue(couponValue);
        coupon.setIsUsed(false);
        exchangeCouponRepository.save(coupon);

        exchangeRepository.save(exchange);
        orderRepository.save(order);
        auditService.log("exchanges", exchange.getId(), "UPDATE", "status=" + oldStatus, "status=TROCADO,coupon=" + couponCode);

        return couponCode;
    }
}
