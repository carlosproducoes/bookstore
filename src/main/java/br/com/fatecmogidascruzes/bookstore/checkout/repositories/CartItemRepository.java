package br.com.fatecmogidascruzes.bookstore.checkout.repositories;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /** Quantidade de livros com reserva ativa no carrinho do cliente (contador do cabeçalho). */
    @Query("select coalesce(sum(i.quantity), 0) from CartItem i "
            + "where i.cart.customer.id = :customerId and i.isBlocked = true")
    long sumActiveQuantityByCustomerId(@Param("customerId") Long customerId);
}
