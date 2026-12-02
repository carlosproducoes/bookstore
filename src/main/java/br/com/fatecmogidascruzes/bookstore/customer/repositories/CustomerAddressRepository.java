package br.com.fatecmogidascruzes.bookstore.customer.repositories;

import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
	List<CustomerAddress> findByCustomer_CodeOrderById(String customerCode);
	Optional<CustomerAddress> findByIdAndCustomer_Code(Long id, String customerCode);
	long countByCustomer_CodeAndType(String customerCode, AddressType type);
}