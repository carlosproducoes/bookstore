package br.com.fatecmogidascruzes.bookstore.order.entities;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_payments")
public class OrderPayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "payment_method")
    private String paymentMethod;

    @Column(nullable = false)
    private BigDecimal amount;

    @ManyToOne
    @JoinColumn(name = "credit_card_id")
    private CustomerCard creditCard;

    @ManyToOne
    @JoinColumn(name = "promotional_coupon_id")
    private PromotionalCoupon promotionalCoupon;

    @ManyToOne
    @JoinColumn(name = "exchange_coupon_id")
    private ExchangeCoupon exchangeCoupon;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public CustomerCard getCreditCard() { return creditCard; }
    public void setCreditCard(CustomerCard creditCard) { this.creditCard = creditCard; }
    public PromotionalCoupon getPromotionalCoupon() { return promotionalCoupon; }
    public void setPromotionalCoupon(PromotionalCoupon promotionalCoupon) { this.promotionalCoupon = promotionalCoupon; }
    public ExchangeCoupon getExchangeCoupon() { return exchangeCoupon; }
    public void setExchangeCoupon(ExchangeCoupon exchangeCoupon) { this.exchangeCoupon = exchangeCoupon; }
}
