package br.com.fatecmogidascruzes.bookstore.order.usecases;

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
import java.util.Map;
import java.util.UUID;

@Service
public class CreateOrder {
    private final CustomerRepository customerRepository;
    private final CustomerAddressRepository addressRepository;
    private final CustomerCardRepository cardRepository;
    private final PromotionalCouponRepository promoRepository;
    private final ExchangeCouponRepository exchangeRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;

    public CreateOrder(CustomerRepository cr, CustomerAddressRepository ar, CustomerCardRepository ccr, 
                       PromotionalCouponRepository pr, ExchangeCouponRepository er, 
                       CartRepository cartR, CartItemRepository cartIR, OrderRepository or) {
        this.customerRepository = cr;
        this.addressRepository = ar;
        this.cardRepository = ccr;
        this.promoRepository = pr;
        this.exchangeRepository = er;
        this.cartRepository = cartR;
        this.cartItemRepository = cartIR;
        this.orderRepository = or;
    }

    @Transactional
    public Long execute(Long customerId, CheckoutSession cs) {
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        Cart cart = cartRepository.findByCustomerId(customerId).orElseThrow();
        
        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("O carrinho está vazio.");
        }
        if (cs.getSelectedAddressId() == null) {
            throw new IllegalArgumentException("Nenhum endereço de entrega selecionado.");
        }

        CustomerAddress address = addressRepository.findById(cs.getSelectedAddressId()).orElseThrow();

        BigDecimal subtotal = cart.getSubtotal();
        BigDecimal freight = "SP".equalsIgnoreCase(address.getState()) ? new BigDecimal("10.00") : new BigDecimal("20.00");
        BigDecimal totalCompra = subtotal.add(freight);

        BigDecimal totalDescontos = BigDecimal.ZERO;
        PromotionalCoupon promo = null;
        if (cs.getPromotionalCouponId() != null) {
            promo = promoRepository.findById(cs.getPromotionalCouponId()).orElse(null);
            if (promo != null) {
                totalDescontos = totalDescontos.add(promo.getDiscountValue());
            }
        }

        for (Long ecId : cs.getExchangeCouponIds()) {
            ExchangeCoupon ec = exchangeRepository.findById(ecId).orElse(null);
            if (ec != null && !ec.getIsUsed()) {
                totalDescontos = totalDescontos.add(ec.getValue());
                ec.setIsUsed(true);
                exchangeRepository.save(ec);
            }
        }

        BigDecimal remainder = totalCompra.subtract(totalDescontos);
        BigDecimal troco = BigDecimal.ZERO;
        
        if (remainder.compareTo(BigDecimal.ZERO) < 0) {
            troco = remainder.abs();
            remainder = BigDecimal.ZERO;
        }

        BigDecimal totalCards = BigDecimal.ZERO;
        for (Map.Entry<Long, BigDecimal> entry : cs.getCardPayments().entrySet()) {
            if (entry.getValue() != null) {
                totalCards = totalCards.add(entry.getValue());
            }
        }

        if (remainder.compareTo(totalCards) != 0) {
            throw new IllegalArgumentException("A soma dos pagamentos não cobre o valor exato restante.");
        }

        Order order = new Order();
        order.setCustomer(customer);
        order.setDeliveryAddress(address);
        order.setStatus("EM PROCESSAMENTO");
        order.setFreightValue(freight);
        order.setTotalAmount(totalCompra);

        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setBook(ci.getBook());
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(ci.getBook().getSellingPrice());
            oi.setStatus("NORMAL");
            order.addItem(oi);
        }

        if (promo != null) {
            OrderPayment op = new OrderPayment();
            op.setPaymentMethod("PROMOTIONAL_COUPON");
            op.setAmount(promo.getDiscountValue());
            op.setPromotionalCoupon(promo);
            order.addPayment(op);
        }
        for (Long ecId : cs.getExchangeCouponIds()) {
            ExchangeCoupon ec = exchangeRepository.findById(ecId).orElse(null);
            if (ec != null) {
                OrderPayment op = new OrderPayment();
                op.setPaymentMethod("EXCHANGE_COUPON");
                op.setAmount(ec.getValue());
                op.setExchangeCoupon(ec);
                order.addPayment(op);
            }
        }

        for (Map.Entry<Long, BigDecimal> entry : cs.getCardPayments().entrySet()) {
            if (entry.getValue() != null && entry.getValue().compareTo(BigDecimal.ZERO) > 0) {
                CustomerCard cc = cardRepository.findById(entry.getKey()).orElseThrow();
                OrderPayment op = new OrderPayment();
                op.setPaymentMethod("CREDIT_CARD");
                op.setAmount(entry.getValue());
                op.setCreditCard(cc);
                order.addPayment(op);
            }
        }

        orderRepository.save(order);

        if (troco.compareTo(BigDecimal.ZERO) > 0) {
            ExchangeCoupon novoTroco = new ExchangeCoupon();
            novoTroco.setCustomer(customer);
            novoTroco.setCode("TROCO-" + order.getId() + "-" + UUID.randomUUID().toString().substring(0, 5).toUpperCase());
            novoTroco.setValue(troco);
            novoTroco.setIsUsed(false);
            exchangeRepository.save(novoTroco);
        }

        cartItemRepository.deleteAll(cart.getItems());
        cart.getItems().clear();
        cartRepository.save(cart);

        return order.getId();
    }
}
