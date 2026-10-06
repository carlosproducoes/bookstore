package br.com.fatecmogidascruzes.bookstore.checkout.dto;

public class CheckoutError {
    private String type; // "GLOBAL" ou "FIELD"
    private String fieldId; // ex: "promotionalCouponId", "paymentValue_CC1"
    private String message;

    public CheckoutError(String type, String fieldId, String message) {
        this.type = type;
        this.fieldId = fieldId;
        this.message = message;
    }

    public String getType() { return type; }
    public String getFieldId() { return fieldId; }
    public String getMessage() { return message; }
}
