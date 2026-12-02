package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindCustomerByCode implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, Customer> {
    private final CustomerRepository customerRepository;

    public FindCustomerByCode(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Customer execute(String code) {
        return customerRepository.findByCode(code)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado: " + code));
    }
}
