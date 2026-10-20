package br.com.fatecmogidascruzes.bookstore.order.repositories;

import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCustomerIdOrderByIdDesc(Long customerId);
    List<Order> findAllByOrderByIdDesc();
}
