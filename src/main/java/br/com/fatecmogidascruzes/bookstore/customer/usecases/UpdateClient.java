package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateCustomer implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateCustomer.Input, Void> {
    private final CustomerRepository customerRepository;
    private final FindCustomerByCode findCustomerByCode;

    public UpdateCustomer(CustomerRepository customerRepository, FindCustomerByCode findCustomerByCode) {
        this.customerRepository = customerRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    public record Input(String code, String name, String gender, java.time.LocalDate birth,
                       String cpf, String email, String phoneType, String ddd, String phoneNumber) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        Customer customer = findCustomerByCode.execute(input.code());
        if (customerRepository.existsByCpfAndCodeNot(input.cpf(), input.code()) || customerRepository.existsByEmailAndCodeNot(input.email(), input.code())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }
        customer.setName(input.name());
        customer.setGender(input.gender());
        customer.setBirth(input.birth());
        customer.setCpf(input.cpf());
        customer.setEmail(input.email());
        customer.setPhoneType(input.phoneType());
        customer.setDdd(input.ddd());
        customer.setPhoneNumber(input.phoneNumber());
        customer.setPhone("(" + input.ddd() + ") " + input.phoneNumber());
        customerRepository.save(customer);
        return null;
    }
}
