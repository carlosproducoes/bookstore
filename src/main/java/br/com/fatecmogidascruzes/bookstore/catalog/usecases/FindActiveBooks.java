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

    public List<Book> execute(String title, String isbn, String author, String category) {
        if (title != null && title.trim().isEmpty()) title = null;
        if (isbn != null && isbn.trim().isEmpty()) isbn = null;
        if (author != null && author.trim().isEmpty()) author = null;
        if (category != null && category.trim().isEmpty()) category = null;

        return bookRepository.findByFilters(title, isbn, author, category);
    }
}
