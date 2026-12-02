package br.com.fatecmogidascruzes.bookstore.customer.repositories;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByCode(String code);
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
    boolean existsByCpfAndCodeNot(String cpf, String code);
    boolean existsByEmailAndCodeNot(String email, String code);
    /** Consulta de clientes (RF0024): cada filtro vazio é ignorado; isActive null = todos. */
    @Query("""
            select c from Customer c
            where lower(c.code) like lower(concat('%', :code, '%'))
              and lower(c.name) like lower(concat('%', :name, '%'))
              and c.cpf like concat('%', :cpf, '%')
              and lower(c.email) like lower(concat('%', :email, '%'))
              and (:isActive is null or c.isActive = :isActive)
            order by c.name
            """)
    List<Customer> search(@Param("code") String code, @Param("name") String name, @Param("cpf") String cpf,
                          @Param("email") String email, @Param("isActive") Boolean isActive);
}
