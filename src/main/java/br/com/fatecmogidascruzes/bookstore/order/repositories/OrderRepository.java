package br.com.fatecmogidascruzes.bookstore.order.repositories;

import br.com.fatecmogidascruzes.bookstore.order.entities.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
