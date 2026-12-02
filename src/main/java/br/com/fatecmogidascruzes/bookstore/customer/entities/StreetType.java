package br.com.fatecmogidascruzes.bookstore.customer.entities;

/** Tipo de logradouro (customer_addresses.street_type) — RN0023. Código em inglês gravado no banco; rótulo em português exibido na tela. */
public enum StreetType {
    STREET("Rua"),
    AVENUE("Avenida"),
    BOULEVARD("Alameda"),
    LANE("Travessa"),
    HIGHWAY("Rodovia"),
    SQUARE("Praça"),
    ROAD("Estrada");

    private final String label;

    StreetType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
