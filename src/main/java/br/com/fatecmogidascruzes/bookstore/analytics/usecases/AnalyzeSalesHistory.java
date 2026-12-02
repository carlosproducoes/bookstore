package br.com.fatecmogidascruzes.bookstore.analytics.usecases;

import br.com.fatecmogidascruzes.bookstore.analytics.dtos.CategoryMonthlySalesProjection;
import br.com.fatecmogidascruzes.bookstore.analytics.dtos.SalesAnalyticsResponseDTO;
import br.com.fatecmogidascruzes.bookstore.analytics.dtos.SalesSeriesDTO;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.CategoryRepository;
import br.com.fatecmogidascruzes.bookstore.order.repositories.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class AnalyzeSalesHistory {

    private static final DateTimeFormatter KEY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter LABEL_FORMATTER = DateTimeFormatter.ofPattern("MM/yyyy");

    public static final int MAX_PERIOD_MONTHS = 24;

    private final OrderRepository orderRepository;
    private final CategoryRepository categoryRepository;

    /** Quantidade de meses do calendário tocados pelo período (jan/2026 a jun/2026 = 6). */
    public static long monthsCovered(LocalDate startDate, LocalDate endDate) {
        return java.time.temporal.ChronoUnit.MONTHS.between(YearMonth.from(startDate), YearMonth.from(endDate)) + 1;
    }

    public AnalyzeSalesHistory(OrderRepository orderRepository, CategoryRepository categoryRepository) {
        this.orderRepository = orderRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public SalesAnalyticsResponseDTO execute(LocalDate startDate, LocalDate endDate, List<Long> categoryIds) {
        long startNs = System.nanoTime();

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("As datas de início e de fim devem ser informadas.");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("A data de fim não pode ser anterior à data de início.");
        }
        // RN0072: o período cobre de 1 a 24 meses do calendário (o gráfico tem um ponto por mês)
        if (monthsCovered(startDate, endDate) > MAX_PERIOD_MONTHS) {
            throw new IllegalArgumentException("O período pode ter no máximo " + MAX_PERIOD_MONTHS + " meses.");
        }
        if (categoryIds == null || categoryIds.isEmpty()) {
            throw new IllegalArgumentException("Selecione ao menos uma categoria de produto para comparação.");
        }

        // Mantém a ordem das categorias selecionadas ou ordena por ID para consistência visual
        List<Category> foundCategories = categoryRepository.findAllById(categoryIds);
        if (foundCategories.isEmpty()) {
            throw new IllegalArgumentException("Nenhuma categoria válida encontrada para os identificadores informados.");
        }
        Map<Long, Category> categoryById = new LinkedHashMap<>();
        for (Category cat : foundCategories) {
            categoryById.put(cat.getId(), cat);
        }

        // Constrói o eixo horizontal contínuo de meses (MM/yyyy) dentro do período (Critério 3.c / RN0071)
        YearMonth startYm = YearMonth.from(startDate);
        YearMonth endYm = YearMonth.from(endDate);

        List<String> yearMonths = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        YearMonth current = startYm;
        while (!current.isAfter(endYm)) {
            yearMonths.add(current.format(KEY_FORMATTER));
            labels.add(current.format(LABEL_FORMATTER));
            current = current.plusMonths(1);
        }

        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(23, 59, 59);

        List<CategoryMonthlySalesProjection> rows = orderRepository.findDeliveredSalesByCategoriesAndPeriod(
                startDateTime,
                endDateTime,
                new ArrayList<>(categoryById.keySet())
        );

        // Indexa os totais por (categoryId -> (yearMonth -> totalAmount))
        Map<Long, Map<String, BigDecimal>> salesMatrix = new HashMap<>();
        for (CategoryMonthlySalesProjection row : rows) {
            salesMatrix
                    .computeIfAbsent(row.getCategoryId(), k -> new HashMap<>())
                    .put(row.getYearMonth(), row.getTotalAmount().setScale(2, RoundingMode.HALF_UP));
        }

        List<SalesSeriesDTO> seriesList = new ArrayList<>();
        BigDecimal grandTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        for (Long catId : categoryIds) {
            Category cat = categoryById.get(catId);
            if (cat == null) continue;

            Map<String, BigDecimal> monthlyMap = salesMatrix.getOrDefault(catId, Collections.emptyMap());
            List<BigDecimal> dataPoints = new ArrayList<>(yearMonths.size());
            BigDecimal categoryTotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

            for (String ym : yearMonths) {
                // RN0073: Caso não possua vendas ENTREGUE no mês, considera R$ 0,00 mantendo a linha contínua
                BigDecimal monthValue = monthlyMap.getOrDefault(ym, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
                dataPoints.add(monthValue);
                categoryTotal = categoryTotal.add(monthValue);
            }

            grandTotal = grandTotal.add(categoryTotal);
            seriesList.add(new SalesSeriesDTO(cat.getId(), cat.getName(), dataPoints, categoryTotal));
        }

        long elapsedMs = Math.max(1L, (System.nanoTime() - startNs) / 1_000_000L);

        return new SalesAnalyticsResponseDTO(
                startDate,
                endDate,
                yearMonths,
                labels,
                seriesList,
                grandTotal,
                elapsedMs
        );
    }
}
