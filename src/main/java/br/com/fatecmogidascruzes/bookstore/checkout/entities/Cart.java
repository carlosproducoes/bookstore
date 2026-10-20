package br.com.fatecmogidascruzes.bookstore.checkout.entities;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "carts")
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(name = "session_id")
    private String sessionId;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CartItem> items = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<CartItem> getItems() { return items; }
    
    public void addItem(CartItem item) {
        item.setCart(this);
        this.items.add(item);
    }

    public List<CartItem> getActiveItems() {
        return items.stream()
                .filter(i -> Boolean.TRUE.equals(i.getIsBlocked()))
                .toList();
    }

    public List<CartItem> getExpiredItems() {
        return items.stream()
                .filter(i -> !Boolean.TRUE.equals(i.getIsBlocked()))
                .toList();
    }

    public boolean hasExpiredItems() {
        return items.stream().anyMatch(i -> !Boolean.TRUE.equals(i.getIsBlocked()));
    }

    public LocalDateTime getLastBlockedAt() {
        return items.stream()
                .filter(i -> Boolean.TRUE.equals(i.getIsBlocked()) && i.getAddedAt() != null)
                .map(CartItem::getAddedAt)
                .max(LocalDateTime::compareTo)
                .orElse(null);
    }

    public java.math.BigDecimal getSubtotal() {
        return getActiveItems().stream()
                .map(item -> item.getBook().getSellingPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())))
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
    }

}
