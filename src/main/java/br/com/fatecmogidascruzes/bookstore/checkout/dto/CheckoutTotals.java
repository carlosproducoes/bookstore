package br.com.fatecmogidascruzes.bookstore.checkout.dto;

import java.math.BigDecimal;

public class CheckoutTotals {
    private String subtotalFormatted;
    private String freightFormatted;
    private String discountsFormatted;
    private String remainderFormatted;
    private String totalFormatted;
    private BigDecimal remainderRaw;
    private BigDecimal balanceDueRaw;

    private String cardsTotalFormatted;
    private String balanceDueFormatted;

    public String getSubtotalFormatted() { return subtotalFormatted; }
    public void setSubtotalFormatted(String subtotalFormatted) { this.subtotalFormatted = subtotalFormatted; }
    public String getFreightFormatted() { return freightFormatted; }
    public void setFreightFormatted(String freightFormatted) { this.freightFormatted = freightFormatted; }
    public String getDiscountsFormatted() { return discountsFormatted; }
    public void setDiscountsFormatted(String discountsFormatted) { this.discountsFormatted = discountsFormatted; }
    public String getRemainderFormatted() { return remainderFormatted; }
    public void setRemainderFormatted(String remainderFormatted) { this.remainderFormatted = remainderFormatted; }
    public String getTotalFormatted() { return totalFormatted; }
    public void setTotalFormatted(String totalFormatted) { this.totalFormatted = totalFormatted; }
    public BigDecimal getRemainderRaw() { return remainderRaw; }
    public BigDecimal getBalanceDueRaw() { return balanceDueRaw; }
    public void setBalanceDueRaw(BigDecimal balanceDueRaw) { this.balanceDueRaw = balanceDueRaw; }
    public void setRemainderRaw(BigDecimal remainderRaw) { this.remainderRaw = remainderRaw; }
    public String getCardsTotalFormatted() { return cardsTotalFormatted; }
    public void setCardsTotalFormatted(String cardsTotalFormatted) { this.cardsTotalFormatted = cardsTotalFormatted; }
    public String getBalanceDueFormatted() { return balanceDueFormatted; }
    public void setBalanceDueFormatted(String balanceDueFormatted) { this.balanceDueFormatted = balanceDueFormatted; }
}
