package br.com.fatecmogidascruzes.bookstore.order.repositories;

import br.com.fatecmogidascruzes.bookstore.analytics.dtos.CategoryMonthlySalesProjection;
import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);
    List<Order> findAllByOrderByIdDesc();

    /**
     * RF0055 / RNF0011 / RNF0043:
     * Agrega o valor total de vendas (quantity * unit_price) por categoria e mês (YYYY-MM),
     * considerando estritamente pedidos com status ENTREGUE dentro do período informado.
     */
    @Query(value = """
            SELECT
                c.id AS categoryId,
                c.name AS categoryName,
                DATE_FORMAT(o.created_at, '%Y-%m') AS yearMonth,
                COALESCE(SUM(oi.quantity * oi.unit_price), 0) AS totalAmount
            FROM orders o
            INNER JOIN order_items oi ON oi.order_id = o.id
            INNER JOIN book_category bc ON bc.book_id = oi.book_id
            INNER JOIN categories c ON c.id = bc.category_id
            WHERE o.status = 'ENTREGUE'
              AND o.created_at >= :startDateTime
              AND o.created_at <= :endDateTime
              AND c.id IN (:categoryIds)
            GROUP BY c.id, c.name, DATE_FORMAT(o.created_at, '%Y-%m')
            ORDER BY yearMonth ASC, c.name ASC
            """, nativeQuery = true)
    List<CategoryMonthlySalesProjection> findDeliveredSalesByCategoriesAndPeriod(
            @Param("startDateTime") LocalDateTime startDateTime,
            @Param("endDateTime") LocalDateTime endDateTime,
            @Param("categoryIds") List<Long> categoryIds
    );
}
