package br.com.fatecmogidascruzes.bookstore.catalog.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.math.RoundingMode;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private Author author;

    @ManyToOne
    @JoinColumn(name = "publisher_id")
    private Publisher publisher;

    @ManyToOne
    @JoinColumn(name = "pricing_group_id")
    private PricingGroup pricingGroup;

    @Column(nullable = false)
    private String title;

    @Column(name = "`year`", nullable = false)
    private Integer year;

    @Column(nullable = false)
    private String edition;

    @Column(nullable = false)
    private String isbn;

    @Column(nullable = false)
    private Integer pages;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String synopsis;

    @Column(nullable = false)
    private BigDecimal height;

    @Column(nullable = false)
    private BigDecimal width;

    @Column(nullable = false)
    private BigDecimal weight;

    @Column(nullable = false)
    private BigDecimal depth;

    @Column(nullable = false)
    private String barcode;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "book_category",
        joinColumns = @JoinColumn(name = "book_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> categories = new ArrayList<>();

    @OneToMany(mappedBy = "book", fetch = FetchType.EAGER)
    private List<InventoryEntry> inventoryEntries = new ArrayList<>();

    @org.hibernate.annotations.Formula("(SELECT COALESCE(SUM(ci.quantity), 0) FROM cart_items ci WHERE ci.book_id = id AND ci.is_blocked = 1)")
    private Integer blockedStock = 0;

    // LÓGICA DE NEGÓCIOS DIRETAMENTE NA ENTIDADE
    
    public BigDecimal getSellingPrice() {
        if (inventoryEntries == null || inventoryEntries.isEmpty() || pricingGroup == null) {
            return BigDecimal.ZERO;
        }
        // Considera o maior valor de custo (RN0051)
        BigDecimal cost = inventoryEntries.stream()
                .map(InventoryEntry::getCostPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        BigDecimal marginPercentage = pricingGroup.getProfitMargin();
        
        // Custo + (Custo * Margem / 100)
        BigDecimal marginValue = cost.multiply(marginPercentage).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        return cost.add(marginValue).setScale(2, RoundingMode.HALF_UP);
    }

    public Integer getPhysicalStock() {
        if (inventoryEntries == null || inventoryEntries.isEmpty()) {
            return 0;
        }
        return inventoryEntries.stream().mapToInt(InventoryEntry::getQuantity).sum();
    }

    public Integer getBlockedStock() {
        return blockedStock != null ? blockedStock : 0;
    }

    public Integer getAvailableStock() {
        return Math.max(0, getPhysicalStock() - getBlockedStock());
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
    public Publisher getPublisher() { return publisher; }
    public void setPublisher(Publisher publisher) { this.publisher = publisher; }
    public PricingGroup getPricingGroup() { return pricingGroup; }
    public void setPricingGroup(PricingGroup pricingGroup) { this.pricingGroup = pricingGroup; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }
    public String getEdition() { return edition; }
    public void setEdition(String edition) { this.edition = edition; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getPages() { return pages; }
    public void setPages(Integer pages) { this.pages = pages; }
    public String getSynopsis() { return synopsis; }
    public void setSynopsis(String synopsis) { this.synopsis = synopsis; }
    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }
    public BigDecimal getWidth() { return width; }
    public void setWidth(BigDecimal width) { this.width = width; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
    public BigDecimal getDepth() { return depth; }
    public void setDepth(BigDecimal depth) { this.depth = depth; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Category> getCategories() { return categories; }
    public void setCategories(List<Category> categories) { this.categories = categories; }
    public List<InventoryEntry> getInventoryEntries() { return inventoryEntries; }
    public void setInventoryEntries(List<InventoryEntry> inventoryEntries) { this.inventoryEntries = inventoryEntries; }
}
