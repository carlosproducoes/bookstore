package br.com.fatecmogidascruzes.bookstore.catalog.repositories;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByIsActiveTrue();
}
