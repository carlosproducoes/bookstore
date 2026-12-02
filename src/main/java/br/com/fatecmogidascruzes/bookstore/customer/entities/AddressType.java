package br.com.fatecmogidascruzes.bookstore.customer.entities;

/** Finalidade do endereço (customer_addresses.type) — RN0021, RN0022, RN0026. Código em inglês gravado no banco; rótulo em português exibido na tela. */
public enum AddressType {
    RESIDENTIAL("Residencial"),
    DELIVERY("Entrega"),
    BILLING("Cobrança");

    private final String label;

    AddressType(String label) { this.label = label; }

    public String getLabel() { return label; }
}
