package br.com.fatecmogidascruzes.bookstore.checkout.dto;

import java.util.ArrayList;
import java.util.List;

public class CheckoutSummaryResponse {
    private boolean success = true;
    private CheckoutTotals totals = new CheckoutTotals();
    private List<CheckoutError> errors = new ArrayList<>();

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public CheckoutTotals getTotals() { return totals; }
    public void setTotals(CheckoutTotals totals) { this.totals = totals; }
    public List<CheckoutError> getErrors() { return errors; }
    
    public void addError(String type, String fieldId, String message) {
        this.success = false;
        this.errors.add(new CheckoutError(type, fieldId, message));
    }
}
