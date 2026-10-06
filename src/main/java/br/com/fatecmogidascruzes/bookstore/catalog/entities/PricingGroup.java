package br.com.fatecmogidascruzes.bookstore.catalog.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "pricing_groups")
public class PricingGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "profit_margin", nullable = false)
    private BigDecimal profitMargin;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getProfitMargin() { return profitMargin; }
    public void setProfitMargin(BigDecimal profitMargin) { this.profitMargin = profitMargin; }
}
