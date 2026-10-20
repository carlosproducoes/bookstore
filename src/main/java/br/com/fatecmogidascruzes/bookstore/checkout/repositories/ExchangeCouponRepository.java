package br.com.fatecmogidascruzes.bookstore.checkout.repositories;

import br.com.fatecmogidascruzes.bookstore.checkout.entities.ExchangeCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ExchangeCouponRepository extends JpaRepository<ExchangeCoupon, Long> {
    Optional<ExchangeCoupon> findByCode(String code);
    List<ExchangeCoupon> findByCustomerIdAndIsUsedFalse(Long customerId);
    List<ExchangeCoupon> findByCustomerIdOrderByIdDesc(Long customerId);
}
