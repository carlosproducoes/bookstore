package br.com.fatecmogidascruzes.bookstore.checkout.dto;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class CheckoutSession implements Serializable {
    private Long selectedAddressId;
    
    public Long getSelectedAddressId() { return selectedAddressId; }
    public void setSelectedAddressId(Long selectedAddressId) { this.selectedAddressId = selectedAddressId; }
}
