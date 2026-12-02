package br.com.fatecmogidascruzes.bookstore.customer.entities;

/** Tipo de residência (customer_addresses.residence_type) — RN0023. Código em inglês gravado no banco; rótulo em português exibido na tela. */
public enum ResidenceType {
    HOUSE("Casa"),
    APARTMENT("Apartamento"),
    OTHER("Outro");

    private final String label;

    ResidenceType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
