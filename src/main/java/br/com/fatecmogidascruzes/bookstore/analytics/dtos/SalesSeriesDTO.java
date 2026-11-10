package br.com.fatecmogidascruzes.bookstore.analytics.dtos;

import java.math.BigDecimal;
import java.util.List;

public class SalesSeriesDTO {
    private Long categoryId;
    private String categoryName;
    private List<BigDecimal> data;
    private BigDecimal totalCategoryAmount;

    public SalesSeriesDTO() {
    }

    public SalesSeriesDTO(Long categoryId, String categoryName, List<BigDecimal> data, BigDecimal totalCategoryAmount) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.data = data;
        this.totalCategoryAmount = totalCategoryAmount;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public List<BigDecimal> getData() {
        return data;
    }

    public void setData(List<BigDecimal> data) {
        this.data = data;
    }

    public BigDecimal getTotalCategoryAmount() {
        return totalCategoryAmount;
    }

    public void setTotalCategoryAmount(BigDecimal totalCategoryAmount) {
        this.totalCategoryAmount = totalCategoryAmount;
    }
}
