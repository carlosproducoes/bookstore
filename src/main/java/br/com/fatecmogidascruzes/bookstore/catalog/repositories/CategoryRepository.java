package br.com.fatecmogidascruzes.bookstore.catalog.repositories;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findAllByOrderByNameAsc();
}
