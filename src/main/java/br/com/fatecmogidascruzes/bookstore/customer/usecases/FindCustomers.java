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

    /** status: "ATIVO", "INATIVO" ou vazio (todos). CPF é comparado só pelos dígitos, como está no banco. */
    @Override
    @Transactional(readOnly = true)
    public List<Customer> execute(Input input) {
        Boolean isActive = switch (normalize(input.status()).toUpperCase(Locale.ROOT)) {
            case "ATIVO" -> true;
            case "INATIVO" -> false;
            default -> null;
        };
        return customerRepository.search(normalize(input.code()), normalize(input.name()),
                CreateCustomer.digits(input.cpf()), normalize(input.email()), isActive);
    }

    private String normalize(String value) { return value == null ? "" : value.trim(); }
}
