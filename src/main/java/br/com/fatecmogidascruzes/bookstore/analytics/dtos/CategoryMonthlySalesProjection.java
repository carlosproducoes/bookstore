package br.com.fatecmogidascruzes.bookstore.analytics.dtos;

import java.math.BigDecimal;

public interface CategoryMonthlySalesProjection {
    Long getCategoryId();
    String getCategoryName();
    String getYearMonth();
    BigDecimal getTotalAmount();
}
