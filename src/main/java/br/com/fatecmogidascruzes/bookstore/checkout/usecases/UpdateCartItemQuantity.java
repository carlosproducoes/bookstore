package br.com.fatecmogidascruzes.bookstore.checkout.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.Cart;
import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import br.com.fatecmogidascruzes.bookstore.checkout.repositories.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UpdateCartItemQuantity {

    private final CartRepository cartRepository;

    public UpdateCartItemQuantity(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    @Transactional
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

        int currentlyBlockedByThisItem = Boolean.TRUE.equals(item.getIsBlocked()) ? item.getQuantity() : 0;
        int maxAllowed = item.getBook().getAvailableStock() + currentlyBlockedByThisItem;

        if (newQuantity > maxAllowed) {
            throw new IllegalArgumentException("Quantidade desejada (" + newQuantity + ") excede o estoque disponível (" + maxAllowed + ")");
        }

        LocalDateTime now = LocalDateTime.now();
        item.setQuantity(newQuantity);
        item.setIsBlocked(true);
        item.setAddedAt(now);

        for (CartItem ci : cart.getItems()) {
            if (Boolean.TRUE.equals(ci.getIsBlocked())) {
                ci.setAddedAt(now);
            }
        }

        cartRepository.save(cart);
    }
}
