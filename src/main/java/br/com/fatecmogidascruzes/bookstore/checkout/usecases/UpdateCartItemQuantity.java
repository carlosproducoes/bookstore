package br.com.fatecmogidascruzes.bookstore.checkout.usecases;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UpdateCartItemQuantity {

    private final CartRepository cartRepository;

    public UpdateCartItemQuantity(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public void execute(Long customerId, Long bookId, Integer newQuantity) {
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("A quantidade deve ser maior que zero");
        }

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Carrinho não encontrado"));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getBook().getId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no carrinho"));

        if (newQuantity > item.getBook().getAvailableStock()) {
            throw new IllegalArgumentException("Quantidade desejada (" + newQuantity + ") excede o estoque disponível (" + item.getBook().getAvailableStock() + ")");
        }

        item.setQuantity(newQuantity);
        cartRepository.save(cart);
    }
}
