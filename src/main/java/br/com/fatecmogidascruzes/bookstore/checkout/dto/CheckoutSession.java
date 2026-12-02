package br.com.fatecmogidascruzes.bookstore.checkout.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CheckoutSession implements Serializable {
    private Long selectedAddressId;
    private Long promotionalCouponId;
    private List<Long> exchangeCouponIds = new ArrayList<>();

    private Map<Long, BigDecimal> cardPayments = new HashMap<>();

    private Long newCardBrandId;
    private String newCardNumber;
    private String newCardPrintedName;
    private String newCardSecurityCode;
    private BigDecimal newCardPaymentValue;

    public Long getSelectedAddressId() { return selectedAddressId; }
    public void setSelectedAddressId(Long selectedAddressId) { this.selectedAddressId = selectedAddressId; }
    public Long getPromotionalCouponId() { return promotionalCouponId; }
    public void setPromotionalCouponId(Long promotionalCouponId) { this.promotionalCouponId = promotionalCouponId; }
    public List<Long> getExchangeCouponIds() { return exchangeCouponIds; }
    public void setExchangeCouponIds(List<Long> exchangeCouponIds) { this.exchangeCouponIds = exchangeCouponIds; }
    public Map<Long, BigDecimal> getCardPayments() { return cardPayments; }
    public void setCardPayments(Map<Long, BigDecimal> cardPayments) { this.cardPayments = cardPayments; }
    public Long getNewCardBrandId() { return newCardBrandId; }
    public void setNewCardBrandId(Long newCardBrandId) { this.newCardBrandId = newCardBrandId; }
    public String getNewCardNumber() { return newCardNumber; }
    public void setNewCardNumber(String newCardNumber) { this.newCardNumber = newCardNumber; }
    public String getNewCardPrintedName() { return newCardPrintedName; }
    public void setNewCardPrintedName(String newCardPrintedName) { this.newCardPrintedName = newCardPrintedName; }
    public String getNewCardSecurityCode() { return newCardSecurityCode; }
    public void setNewCardSecurityCode(String newCardSecurityCode) { this.newCardSecurityCode = newCardSecurityCode; }
    public BigDecimal getNewCardPaymentValue() { return newCardPaymentValue; }

    /** Últimos 4 dígitos do cartão não salvo (exibição "•••• 1234"). */
    public String getNewCardLastFour() {
        if (newCardNumber == null) return "";
        String digits = newCardNumber.replaceAll("\\D", "");
        return digits.length() <= 4 ? digits : digits.substring(digits.length() - 4);
    }
    public void setNewCardPaymentValue(BigDecimal newCardPaymentValue) { this.newCardPaymentValue = newCardPaymentValue; }
}
