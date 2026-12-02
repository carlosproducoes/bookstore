package br.com.fatecmogidascruzes.bookstore.customer.entities;

/** Gênero do cliente (customers.gender) — RN0026. Código em inglês gravado no banco; rótulo em português exibido na tela. */
public enum Gender {
    MALE("Masculino"),
    FEMALE("Feminino"),
    OTHER("Outro");

    private final String label;

    Gender(String label) { this.label = label; }

    public String getLabel() { return label; }
}
