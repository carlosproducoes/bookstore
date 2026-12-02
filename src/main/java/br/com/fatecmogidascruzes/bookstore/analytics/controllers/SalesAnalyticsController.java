package br.com.fatecmogidascruzes.bookstore.analytics.controllers;

import br.com.fatecmogidascruzes.bookstore.analytics.dtos.SalesAnalyticsResponseDTO;
import br.com.fatecmogidascruzes.bookstore.analytics.usecases.AnalyzeSalesHistory;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.CategoryRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
public class SalesAnalyticsController {

    private final AnalyzeSalesHistory analyzeSalesHistory;
    private final CategoryRepository categoryRepository;

    public SalesAnalyticsController(AnalyzeSalesHistory analyzeSalesHistory, CategoryRepository categoryRepository) {
        this.analyzeSalesHistory = analyzeSalesHistory;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/admin/analytics/sales")
    public String viewSalesAnalytics(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "categoryIds", required = false) List<Long> categoryIds,
            Model model) {

        List<Category> allCategories = categoryRepository.findAllByOrderByNameAsc();
        model.addAttribute("categories", allCategories);

        LocalDate effectiveStart = (startDate != null) ? startDate : LocalDate.of(2026, 1, 1);
        LocalDate effectiveEnd = (endDate != null) ? endDate : LocalDate.of(2026, 6, 30);
        List<Long> effectiveCategoryIds = (categoryIds != null && !categoryIds.isEmpty())
                ? categoryIds
                : List.of(1L, 2L);

        model.addAttribute("startDate", effectiveStart);
        model.addAttribute("endDate", effectiveEnd);
        model.addAttribute("selectedCategoryIds", effectiveCategoryIds);
        model.addAttribute("maxPeriodMonths", AnalyzeSalesHistory.MAX_PERIOD_MONTHS);

        try {
            SalesAnalyticsResponseDTO analytics = analyzeSalesHistory.execute(effectiveStart, effectiveEnd, effectiveCategoryIds);
            model.addAttribute("analytics", analytics);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "admin/analytics/sales";
    }

    @GetMapping("/api/admin/analytics/sales")
    @ResponseBody
    public ResponseEntity<?> querySalesAnalyticsApi(
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "categoryIds", required = false) List<Long> categoryIds) {
        try {
            SalesAnalyticsResponseDTO response = analyzeSalesHistory.execute(startDate, endDate, categoryIds);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
