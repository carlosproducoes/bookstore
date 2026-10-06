package br.com.fatecmogidascruzes.bookstore.checkout.repositories;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.PromotionalCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PromotionalCouponRepository extends JpaRepository<PromotionalCoupon, Long> {
    Optional<PromotionalCoupon> findByCode(String code);
}
