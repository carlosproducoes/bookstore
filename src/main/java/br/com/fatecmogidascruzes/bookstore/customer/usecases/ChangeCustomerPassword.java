package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeCustomerPassword implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<ChangeCustomerPassword.Input, Void> {
    private final CustomerRepository customerRepository;
    private final FindCustomerByCode findCustomerByCode;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ChangeCustomerPassword(CustomerRepository customerRepository, FindCustomerByCode findCustomerByCode) {
        this.customerRepository = customerRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    public record Input(String code, String password, String confirmation) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        if (!input.password().equals(input.confirmation()) || !input.password().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$")) {
            throw new IllegalArgumentException("A senha deve ter 8 caracteres, maiúscula, minúscula, especial e confirmação igual.");
        }
        Customer customer = findCustomerByCode.execute(input.code());
        customer.setPasswordHash(passwordEncoder.encode(input.password()));
        customerRepository.save(customer);
        return null;
    }
}
