package br.com.fatecmogidascruzes.bookstore.catalog.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import org.springframework.stereotype.Service;

@Service
public class FindBookById {
    private final BookRepository bookRepository;

    public FindBookById(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Book execute(Long id) {
        return bookRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Livro não encontrado"));
    }
}
