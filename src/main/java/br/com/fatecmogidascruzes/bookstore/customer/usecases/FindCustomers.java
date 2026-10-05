package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class FindCustomers implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindCustomers.Input, List<Customer>> {
    private final CustomerRepository customerRepository;

    public FindCustomers(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public record Input(String code, String name, String cpf, String email, String status) {}

    @Override
    @Transactional(readOnly = true)
    public List<Customer> execute(Input input) {
        return customerRepository.findByCodeContainingIgnoreCaseAndNameContainingIgnoreCaseAndCpfContainingAndEmailContainingIgnoreCaseAndStatusContainingIgnoreCase(
                normalize(input.code()), normalize(input.name()), normalize(input.cpf()), normalize(input.email()), normalize(input.status()));
    }

    private String normalize(String value) { return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); }
}
