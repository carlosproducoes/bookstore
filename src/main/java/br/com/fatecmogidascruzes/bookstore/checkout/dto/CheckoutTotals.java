package br.com.fatecmogidascruzes.bookstore.checkout.dto;

import java.math.BigDecimal;

public class CheckoutTotals {
    private String subtotalFormatted;
    private String freightFormatted;
    private String discountsFormatted;
    private String remainderFormatted;
    private String totalFormatted;
    private BigDecimal remainderRaw;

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
    public void setRemainderRaw(BigDecimal remainderRaw) { this.remainderRaw = remainderRaw; }
}
