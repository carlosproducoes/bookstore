package br.com.fatecmogidascruzes.bookstore.checkout.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.catalog.entities.Book;
import br.com.fatecmogidascruzes.bookstore.catalog.repositories.BookRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.SystemParameterRepository;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class GetCart {

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final SystemParameterRepository systemParameterRepository;
    private final BookRepository bookRepository;

    public GetCart(CartRepository cartRepository,
                   CustomerRepository customerRepository,
                   SystemParameterRepository systemParameterRepository,
                   BookRepository bookRepository) {
        this.cartRepository = cartRepository;
        this.customerRepository = customerRepository;
        this.systemParameterRepository = systemParameterRepository;
        this.bookRepository = bookRepository;
    }

    public int getExpirationMinutes() {
        return systemParameterRepository.findByKey("CART_EXPIRATION_MINUTES")
                .map(p -> {
                    try {
                        return Integer.parseInt(p.getValue());
                    } catch (NumberFormatException e) {
                        return 15;
                    }
                })
                .orElse(15);
    }

    @Transactional
    public Cart execute(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    Customer customer = customerRepository.findById(customerId)
                        .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado"));
                    Cart newCart = new Cart();
                    newCart.setCustomer(customer);
                    return cartRepository.save(newCart);
                });

        LocalDateTime lastBlockedAt = cart.getLastBlockedAt();
        if (lastBlockedAt != null) {
            int expirationMinutes = getExpirationMinutes();
            if (LocalDateTime.now().isAfter(lastBlockedAt.plusMinutes(expirationMinutes))) {
                for (CartItem item : cart.getItems()) {
                    if (Boolean.TRUE.equals(item.getIsBlocked())) {
                        item.setIsBlocked(false);
                    }
                }
                cart = cartRepository.save(cart);
            }
        }

        return cart;
    }

    @Transactional
    public void expireCartNow(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId).orElse(null);
        if (cart != null && !cart.getItems().isEmpty()) {
            int expirationMinutes = getExpirationMinutes();
            LocalDateTime expiredTime = LocalDateTime.now().minusMinutes(expirationMinutes + 5);
            for (CartItem item : cart.getItems()) {
                item.setAddedAt(expiredTime);
                item.setIsBlocked(false);
            }
            cartRepository.save(cart);
        }
    }

    @Transactional
    public void restoreExpiredItems(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Carrinho não encontrado"));

        LocalDateTime now = LocalDateTime.now();
        for (CartItem item : cart.getItems()) {
            if (!Boolean.TRUE.equals(item.getIsBlocked())) {
                Book freshBook = bookRepository.findById(item.getBook().getId())
                        .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado"));
                if (item.getQuantity() > freshBook.getAvailableStock()) {
                    throw new IllegalArgumentException("Estoque insuficiente para readicionar o livro: " + freshBook.getTitle());
                }
                item.setIsBlocked(true);
                item.setAddedAt(now);
            }
        }
        cartRepository.save(cart);
    }

    @Transactional
    public List<String> revalidateCartStock(Long customerId) {
        List<String> alerts = new ArrayList<>();
        Cart cart = cartRepository.findByCustomerId(customerId).orElse(null);
        if (cart == null || cart.getItems().isEmpty()) {
            return alerts;
        }

        Iterator<CartItem> it = cart.getItems().iterator();
        while (it.hasNext()) {
            CartItem item = it.next();
            if (!Boolean.TRUE.equals(item.getIsBlocked())) {
                continue;
            }
            Book book = bookRepository.findById(item.getBook().getId()).orElse(null);
            int physicalStock = (book != null) ? book.getPhysicalStock() : 0;

            if (physicalStock <= 0) {
                String title = book != null ? book.getTitle() : "Item";
                alerts.add("O livro '" + title + "' ficou indisponível em estoque e foi removido do carrinho.");
                it.remove();
            } else if (item.getQuantity() > physicalStock) {
                alerts.add("O estoque do livro '" + book.getTitle() + "' mudou. A quantidade foi atualizada de "
                        + item.getQuantity() + " para " + physicalStock + " unidade(s).");
                item.setQuantity(physicalStock);
            }
        }

        if (!alerts.isEmpty()) {
            cartRepository.save(cart);
        }
        return alerts;
    }
}
