package br.com.fatecmogidascruzes.bookstore.checkout.repositories;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
}
