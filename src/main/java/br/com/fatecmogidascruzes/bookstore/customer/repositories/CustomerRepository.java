package br.com.fatecmogidascruzes.bookstore.customer.repositories;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCode(String code);
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
    boolean existsByCpfAndCodeNot(String cpf, String code);
    boolean existsByEmailAndCodeNot(String email, String code);
    List<Customer> findByCodeContainingIgnoreCaseAndNameContainingIgnoreCaseAndCpfContainingAndEmailContainingIgnoreCaseAndStatusContainingIgnoreCase(
            String code, String name, String cpf, String email, String status);
}
