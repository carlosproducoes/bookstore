package br.com.fatecmogidascruzes.bookstore.customer.repositories;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerCardRepository extends JpaRepository<CustomerCard, Long> {
    List<CustomerCard> findByCustomer_CodeOrderByIsPreferredDescId(String customerCode);
    Optional<CustomerCard> findByIdAndCustomer_Code(Long id, String customerCode);
    long countByCustomer_Code(String customerCode);
    long countByCustomer_CodeAndIsPreferredTrue(String customerCode);
}
