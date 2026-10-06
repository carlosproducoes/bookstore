package br.com.fatecmogidascruzes.bookstore.catalog.usecases;

import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindActiveBooks {
    private final BookRepository bookRepository;

    public FindActiveBooks(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<Book> execute() {
        return bookRepository.findByIsActiveTrue();
    }
}
