package br.com.fatecmogidascruzes.bookstore.checkout.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import org.springframework.stereotype.Service;

@Service
public class RemoveCartItem {

    private final CartRepository cartRepository;

    public RemoveCartItem(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public void execute(Long customerId, Long bookId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Carrinho não encontrado"));

        cart.getItems().removeIf(i -> i.getBook().getId().equals(bookId));
        cartRepository.save(cart);
    }
}
