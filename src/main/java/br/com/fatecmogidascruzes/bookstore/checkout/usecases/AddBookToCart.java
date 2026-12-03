package br.com.fatecmogidascruzes.bookstore.checkout.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AddBookToCart {

    private final CartRepository cartRepository;
    private final BookRepository bookRepository;
    private final CustomerRepository customerRepository;
    private final GetCart getCart;

    public AddBookToCart(CartRepository cartRepository,
                         BookRepository bookRepository,
                         CustomerRepository customerRepository,
                         GetCart getCart) {
        this.cartRepository = cartRepository;
        this.bookRepository = bookRepository;
        this.customerRepository = customerRepository;
        this.getCart = getCart;
    }

    @Transactional
    public void execute(Long customerId, Long bookId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero");
        }

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));

        Cart cart = getCart.execute(customerId);
        cart.setCustomer(customer);

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado"));

        if (quantity > book.getAvailableStock()) {
            throw new IllegalArgumentException("Quantidade indisponível em estoque");
        }

        LocalDateTime now = LocalDateTime.now();

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getBook().getId().equals(bookId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            if (Boolean.TRUE.equals(item.getIsBlocked())) {
                int newQuantity = item.getQuantity() + quantity;
                item.setQuantity(newQuantity);
            } else {
                item.setQuantity(quantity);
                item.setIsBlocked(true);
            }
            item.setAddedAt(now);
        } else {
            CartItem newItem = new CartItem();
            newItem.setBook(book);
            newItem.setQuantity(quantity);
            newItem.setIsBlocked(true);
            newItem.setAddedAt(now);
            cart.addItem(newItem);
        }

        // Atualiza o timestamp de bloqueio relativo ao último item incluído (RN0044)
        for (CartItem ci : cart.getItems()) {
            if (Boolean.TRUE.equals(ci.getIsBlocked())) {
                ci.setAddedAt(now);
            }
        }

        cartRepository.save(cart);
    }
}
