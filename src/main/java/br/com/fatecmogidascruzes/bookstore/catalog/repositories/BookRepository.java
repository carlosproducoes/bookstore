package br.com.fatecmogidascruzes.bookstore.catalog.repositories;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByIsActiveTrue();

    @Query("SELECT b FROM Book b WHERE b.isActive = true " +
           "AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:isbn IS NULL OR b.isbn = :isbn) " +
           "AND (:author IS NULL OR LOWER(b.author.name) LIKE LOWER(CONCAT('%', :author, '%'))) " +
           "AND (:category IS NULL OR EXISTS (SELECT c FROM b.categories c WHERE LOWER(c.name) = LOWER(:category)))")
    List<Book> findByFilters(
            @Param("title") String title, 
            @Param("isbn") String isbn, 
            @Param("author") String author, 
            @Param("category") String category);
}
