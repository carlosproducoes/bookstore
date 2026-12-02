package br.com.fatecmogidascruzes.bookstore.customer.entities;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tabela customers (database/create/007). Cada propriedade tem o nome da coluna em camelCase.
 * Telefone (RN0026) fica em customer_telephones; endereços em customer_addresses.
 */
@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Gender gender;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDate birthDate;

    @Column(nullable = false, unique = true)
    private String cpf;

    @Column(nullable = false, unique = true)
    private String email;

    /** Hash BCrypt da senha (RNF0033). */
    @Column(nullable = false)
    private String password;

    /** Ranking numérico pelo perfil de compra (RN0027). */
    private Integer ranking;

    private Boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<CustomerTelephone> telephones = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerAddress> addresses = new ArrayList<>();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerCard> cards = new ArrayList<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "category_customer",
        joinColumns = @JoinColumn(name = "customer_id"),
        inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private List<Category> preferredCategories = new ArrayList<>();

    @PrePersist
    private void beforeInsert() {
        if (isActive == null) isActive = true;
        if (ranking == null) ranking = 0;
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    private void beforeUpdate() {
        updatedAt = LocalDateTime.now();
    }

    /** Status com os nomes do DRS, derivado de is_active. */
    public String getStatus() {
        return Boolean.FALSE.equals(isActive) ? "INATIVO" : "ATIVO";
    }

    /** Telefone principal (o primeiro cadastrado) ou null. */
    public CustomerTelephone getTelephone() {
        return telephones.isEmpty() ? null : telephones.get(0);
    }

    /** Cria ou atualiza o telefone principal. */
    public void setTelephone(PhoneType type, String ddd, String number) {
        CustomerTelephone telephone = getTelephone();
        if (telephone == null) {
            telephone = new CustomerTelephone();
            telephone.setCustomer(this);
            telephones.add(telephone);
        }
        telephone.setType(type);
        telephone.setDdd(ddd);
        telephone.setNumber(number);
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Integer getRanking() { return ranking; }
    public void setRanking(Integer ranking) { this.ranking = ranking; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public List<CustomerTelephone> getTelephones() { return telephones; }

    public List<CustomerAddress> getAddresses() { return addresses; }
    public void addAddress(CustomerAddress address) {
        address.setCustomer(this);
        addresses.add(address);
    }

    public List<CustomerCard> getCards() { return cards; }
    public void addCard(CustomerCard card) {
        card.setCustomer(this);
        cards.add(card);
    }

    public List<Category> getPreferredCategories() { return preferredCategories; }
    public void setPreferredCategories(List<Category> preferredCategories) { this.preferredCategories = preferredCategories; }
}
