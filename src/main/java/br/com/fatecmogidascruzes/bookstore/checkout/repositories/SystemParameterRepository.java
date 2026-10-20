package br.com.fatecmogidascruzes.bookstore.checkout.repositories;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.SystemParameter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SystemParameterRepository extends JpaRepository<SystemParameter, Long> {
    Optional<SystemParameter> findByKey(String key);
}
