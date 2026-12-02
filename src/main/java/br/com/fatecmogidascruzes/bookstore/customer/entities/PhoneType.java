package br.com.fatecmogidascruzes.bookstore.customer.entities;

/** Tipo de telefone (customer_telephones.type) — RN0026. Código em inglês gravado no banco; rótulo em português exibido na tela. */
public enum PhoneType {
    MOBILE("Celular"),
    RESIDENTIAL("Residencial"),
    COMMERCIAL("Comercial");

    private final String label;

    PhoneType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
