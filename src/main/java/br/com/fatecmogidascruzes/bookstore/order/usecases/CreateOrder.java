package br.com.fatecmogidascruzes.bookstore.order.usecases;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.InventoryEntry;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.InventoryEntryRepository;
import br.com.fatecmogidascruzes.bookstore.core.audit.AuditService;
import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.checkout.dto.CheckoutSession;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartItemRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.ExchangeCouponRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.PromotionalCouponRepository;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerAddressRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderItem;
import br.com.fatecmogidascruzes.bookstore.order.entities.OrderPayment;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CreateOrder {
    /** Simulação da operadora: CVV 999 é recusado. O CVV dos cartões salvos fica em BCrypt. */
    private static final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder REJECTED_CVV_MATCHER =
            new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();

    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;
    private final CustomerCardRepository cardRepository;
    private final PromotionalCouponRepository promoRepository;
    private final ExchangeCouponRepository exchangeRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final InventoryEntryRepository inventoryEntryRepository;
    private final AuditService auditService;

    public CreateOrder(CustomerRepository cr, CustomerAddressRepository ar, CustomerCardRepository ccr, 
                       PromotionalCouponRepository pr, ExchangeCouponRepository er, 
                       CartRepository cartR, CartItemRepository cartIR, OrderRepository or,
                       InventoryEntryRepository ier, AuditService auditService) {
        this.customerRepository = cr;
        this.addressRepository = ar;
        this.cardRepository = ccr;
        this.promoRepository = pr;
        this.exchangeRepository = er;
        this.cartRepository = cartR;
        this.cartItemRepository = cartIR;
        this.orderRepository = or;
        this.inventoryEntryRepository = ier;
        this.auditService = auditService;
    }

    @Transactional
    public Long execute(Long customerId, CheckoutSession cs) {
        return execute(customerId, cs, "APPROVED");
    }

    @Transactional
    public Long execute(Long customerId, CheckoutSession cs, String simulateGatewayResult) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado."));
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new NotFoundException("Carrinho não encontrado."));
        
        if (cart.getActiveItems().isEmpty()) {
            throw new IllegalArgumentException("O carrinho está vazio.");
        }
        if (cart.hasExpiredItems()) {
            throw new IllegalArgumentException("Existem itens com bloqueio expirado no carrinho.");
        }
        if (cs.getSelectedAddressId() == null) {
            throw new IllegalArgumentException("Nenhum endereço de entrega selecionado.");
        }

        CustomerAddress address = addressRepository.findById(cs.getSelectedAddressId())
                .orElseThrow(() -> new NotFoundException("Endereço de entrega não encontrado."));

        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal freight = "SP".equalsIgnoreCase(address.getState()) ? new BigDecimal("10.00") : new BigDecimal("20.00");
        BigDecimal totalCompra = subtotal.add(freight);

        BigDecimal totalDescontos = BigDecimal.ZERO;
        PromotionalCoupon promo = null;
        if (cs.getPromotionalCouponId() != null) {
            promo = promoRepository.findById(cs.getPromotionalCouponId()).orElse(null);
            if (promo == null || (promo.getValidUntil() != null && promo.getValidUntil().isBefore(LocalDate.now()))) {
                throw new IllegalArgumentException("Cupom promocional inválido ou expirado.");
            }
            totalDescontos = totalDescontos.add(promo.getDiscountValue());
        }

        List<ExchangeCoupon> usedExchangeCoupons = new ArrayList<>();
        for (Long ecId : cs.getExchangeCouponIds()) {
            ExchangeCoupon ec = exchangeRepository.findById(ecId).orElse(null);
            if (ec == null || Boolean.TRUE.equals(ec.getIsUsed())) {
                throw new IllegalArgumentException("Cupom de troca inválido ou já utilizado.");
            }
            totalDescontos = totalDescontos.add(ec.getValue());
            usedExchangeCoupons.add(ec);
        }
        // RN0036: um cupom é desnecessário quando, sem ele, os demais descontos já cobrem a compra.
        // Basta conferir o de menor valor; a regra não depende da ordem de seleção.
        BigDecimal menorCupom = null;
        for (ExchangeCoupon ec : usedExchangeCoupons) {
            if (menorCupom == null || ec.getValue().compareTo(menorCupom) < 0) menorCupom = ec.getValue();
        }
        if (menorCupom != null && totalDescontos.subtract(menorCupom).compareTo(totalCompra) >= 0) {
            throw new IllegalArgumentException("Não é permitido o uso desnecessário de cupons além do valor da compra.");
        }

        BigDecimal remainder = totalCompra.subtract(totalDescontos);
        BigDecimal troco = BigDecimal.ZERO;
        
        if (remainder.compareTo(BigDecimal.ZERO) < 0) {
            troco = remainder.abs();
            remainder = BigDecimal.ZERO;
        }

        BigDecimal totalCards = BigDecimal.ZERO;
        int cardsUsedCount = 0;
        boolean cardRejectedByRule = false;

        for (Map.Entry<Long, BigDecimal> entry : cs.getCardPayments().entrySet()) {
            BigDecimal val = entry.getValue();
            if (val != null && val.compareTo(BigDecimal.ZERO) > 0) {
                cardsUsedCount++;
                if (remainder.compareTo(new BigDecimal("10.00")) >= 0 && val.compareTo(new BigDecimal("10.00")) < 0) {
                    throw new IllegalArgumentException("O valor mínimo de pagamento por cartão é de R$ 10,00.");
                }
                totalCards = totalCards.add(val);
            }
        }

        if (cs.getNewCardPaymentValue() != null && cs.getNewCardPaymentValue().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal val = cs.getNewCardPaymentValue();
            cardsUsedCount++;
            if (remainder.compareTo(new BigDecimal("10.00")) >= 0 && val.compareTo(new BigDecimal("10.00")) < 0) {
                throw new IllegalArgumentException("O valor mínimo de pagamento por cartão é de R$ 10,00.");
            }
            totalCards = totalCards.add(val);
        }

        if (remainder.compareTo(new BigDecimal("10.00")) < 0 && cardsUsedCount > 1) {
            throw new IllegalArgumentException("Com mais de um cartão, o valor mínimo é de R$ 10,00 por cartão.");
        }

        if (remainder.compareTo(totalCards) != 0) {
            throw new IllegalArgumentException("A soma dos pagamentos não cobre o valor exato restante.");
        }

        // 1. Cria o pedido inicialmente com status EM PROCESSAMENTO (RF0037)
        Order order = new Order();
        order.setCustomer(customer);
        order.setDeliveryAddress(address);
        order.setStatus("EM PROCESSAMENTO");
        order.setFreightValue(freight);
        order.setTotalAmount(totalCompra);

        for (CartItem ci : cart.getActiveItems()) {
            OrderItem oi = new OrderItem();
            oi.setBook(ci.getBook());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getBook().getSellingPrice());
            oi.setStatus("EM PROCESSAMENTO");
            order.addItem(oi);
        }

        if (promo != null) {
            OrderPayment op = new OrderPayment();
            op.setPaymentMethod("PROMOTIONAL_COUPON");
            op.setAmount(promo.getDiscountValue());
            op.setPromotionalCoupon(promo);
            order.addPayment(op);
        }
        for (ExchangeCoupon ec : usedExchangeCoupons) {
            OrderPayment op = new OrderPayment();
            op.setPaymentMethod("EXCHANGE_COUPON");
            op.setAmount(ec.getValue());
            op.setExchangeCoupon(ec);
            order.addPayment(op);
        }

        for (Map.Entry<Long, BigDecimal> entry : cs.getCardPayments().entrySet()) {
            if (entry.getValue() != null && entry.getValue().compareTo(BigDecimal.ZERO) > 0) {
                CustomerCard cc = cardRepository.findById(entry.getKey())
                        .orElseThrow(() -> new NotFoundException("Cartão não encontrado."));
                if ((cc.getCardNumber() != null && cc.getCardNumber().endsWith("0000"))
                        || REJECTED_CVV_MATCHER.matches("999", cc.getSecurityCode())) { // CVV salvo em BCrypt
                    cardRejectedByRule = true;
                }
                OrderPayment op = new OrderPayment();
                op.setPaymentMethod("CREDIT_CARD");
                op.setAmount(entry.getValue());
                op.setCreditCard(cc);
                order.addPayment(op);
            }
        }

        if (cs.getNewCardPaymentValue() != null && cs.getNewCardPaymentValue().compareTo(BigDecimal.ZERO) > 0) {
            if ((cs.getNewCardNumber() != null && cs.getNewCardNumber().endsWith("0000"))
                    || "999".equals(cs.getNewCardSecurityCode())) {
                cardRejectedByRule = true;
            }
            OrderPayment op = new OrderPayment();
            op.setPaymentMethod("CREDIT_CARD");
            op.setAmount(cs.getNewCardPaymentValue());
            order.addPayment(op);
        }

        order = orderRepository.saveAndFlush(order);

        // Desbloqueia e limpa o carrinho
        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        // 2. Valida o pagamento com a simulação da operadora (RN0037, RN0038)
        boolean paymentRejected = "REJECTED".equalsIgnoreCase(simulateGatewayResult) || cardRejectedByRule;

        if (paymentRejected) {
            // Compra REPROVADA: não dá baixa no estoque e itens já foram desbloqueados (RN0028, RN0038)
            order.setStatus("REPROVADA");
            for (OrderItem oi : order.getItems()) {
                oi.setStatus("REPROVADA");
            }
            orderRepository.save(order);
        } else {
            // Compra APROVADA: consome cupons, gera troco se necessário e dá baixa no estoque (RN0038, RF0053, RN0028)
            order.setStatus("APROVADA");
            for (OrderItem oi : order.getItems()) {
                oi.setStatus("APROVADA");
            }
            orderRepository.save(order);

            for (ExchangeCoupon ec : usedExchangeCoupons) {
                ec.setIsUsed(true);
                exchangeRepository.save(ec);
            }

            if (troco.compareTo(BigDecimal.ZERO) > 0) {
                ExchangeCoupon novoTroco = new ExchangeCoupon();
                novoTroco.setCustomer(customer);
                novoTroco.setCode("TROCO-" + order.getId() + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
                novoTroco.setValue(troco);
                novoTroco.setIsUsed(false);
                exchangeRepository.save(novoTroco);
            }

            // Dar baixa no estoque em inventory_entries (RF0053)
            for (OrderItem oi : order.getItems()) {
                int remainingToDeduct = oi.getQuantity();
                List<InventoryEntry> entries = inventoryEntryRepository.findByBookIdOrderByEntryDateAscIdAsc(oi.getBook().getId());
                for (InventoryEntry entry : entries) {
                    if (remainingToDeduct <= 0) break;
                    int availableInEntry = entry.getQuantity() != null ? entry.getQuantity() : 0;
                    if (availableInEntry > 0) {
                        int deduct = Math.min(availableInEntry, remainingToDeduct);
                        entry.setQuantity(availableInEntry - deduct);
                        remainingToDeduct -= deduct;
                    }
                }
                inventoryEntryRepository.saveAll(entries);
            }
        }

        auditService.log("orders", order.getId(), "INSERT", null, "status=" + order.getStatus() + ",total=" + order.getTotalAmount());
        return order.getId();
    }
}
