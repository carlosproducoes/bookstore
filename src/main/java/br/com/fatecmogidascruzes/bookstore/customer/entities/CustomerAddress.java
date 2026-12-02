package br.com.fatecmogidascruzes.bookstore.customer.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Tabela customer_addresses (database/create/014). Composição exigida pela RN0023; alias = nome curto (RF0026). */
@Entity
@Table(name = "customer_addresses")
public class CustomerAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private String alias;

    @Enumerated(EnumType.STRING)
    private AddressType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResidenceType residenceType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StreetType streetType;

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String number;

    @Column(nullable = false)
    private String neighborhood;

    @Column(nullable = false)
    private String zipCode;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String state;

    @Column(nullable = false)
    private String country;

    @Column(columnDefinition = "TEXT")
    private String observations;

    public Long getId() { return id; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public AddressType getType() { return type; }
    public void setType(AddressType type) { this.type = type; }
    public ResidenceType getResidenceType() { return residenceType; }
    public void setResidenceType(ResidenceType residenceType) { this.residenceType = residenceType; }
    public StreetType getStreetType() { return streetType; }
    public void setStreetType(StreetType streetType) { this.streetType = streetType; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public String getNeighborhood() { return neighborhood; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
}
