package br.com.fatecmogidascruzes.bookstore.order.repositories;

import br.com.fatecmogidascruzes.bookstore.order.entities.Exchange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {
    List<Exchange> findByOrderCustomerIdOrderByIdDesc(Long customerId);
    List<Exchange> findByOrderCustomerIdAndStatusOrderByIdDesc(Long customerId, String status);
    List<Exchange> findByStatusOrderByIdDesc(String status);
    List<Exchange> findAllByOrderByIdDesc();
}
