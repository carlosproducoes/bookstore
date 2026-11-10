package br.com.fatecmogidascruzes.bookstore.analytics.dtos;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SalesAnalyticsResponseDTO {
    private LocalDate startDate;
    private LocalDate endDate;
    private List<String> yearMonths;
    private List<String> labels;
    private List<SalesSeriesDTO> series;
    private BigDecimal grandTotal;
    private long elapsedMs;

    public SalesAnalyticsResponseDTO() {
    }

    public SalesAnalyticsResponseDTO(
            LocalDate startDate,
            LocalDate endDate,
            List<String> yearMonths,
            List<String> labels,
            List<SalesSeriesDTO> series,
            BigDecimal grandTotal,
            long elapsedMs) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.yearMonths = yearMonths;
        this.labels = labels;
        this.series = series;
        this.grandTotal = grandTotal;
        this.elapsedMs = elapsedMs;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public List<String> getYearMonths() {
        return yearMonths;
    }

    public void setYearMonths(List<String> yearMonths) {
        this.yearMonths = yearMonths;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }

    public List<SalesSeriesDTO> getSeries() {
        return series;
    }

    public void setSeries(List<SalesSeriesDTO> series) {
        this.series = series;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }

    public long getElapsedMs() {
        return elapsedMs;
    }

    public void setElapsedMs(long elapsedMs) {
        this.elapsedMs = elapsedMs;
    }
}
