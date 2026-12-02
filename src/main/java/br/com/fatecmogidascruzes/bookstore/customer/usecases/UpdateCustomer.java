package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Gender;
import br.com.fatecmogidascruzes.bookstore.customer.entities.PhoneType;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UpdateCustomer implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateCustomer.Input, Void> {
    private final CustomerRepository customerRepository;
    private final FindCustomerByCode findCustomerByCode;

    public UpdateCustomer(CustomerRepository customerRepository, FindCustomerByCode findCustomerByCode) {
        this.customerRepository = customerRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    public record Input(String code, String name, Gender gender, LocalDate birthDate,
                        String cpf, String email, PhoneType phoneType, String ddd, String phoneNumber) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        Customer customer = findCustomerByCode.execute(input.code());
        String cpf = CreateCustomer.digits(input.cpf());
        if (customerRepository.existsByCpfAndCodeNot(cpf, input.code()) || customerRepository.existsByEmailAndCodeNot(input.email(), input.code())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }
        customer.setName(input.name().trim());
        customer.setGender(input.gender());
        customer.setBirthDate(input.birthDate());
        customer.setCpf(cpf);
        customer.setEmail(input.email().trim());
        customer.setTelephone(input.phoneType(), CreateCustomer.digits(input.ddd()), CreateCustomer.digits(input.phoneNumber()));
        customerRepository.save(customer);
        return null;
    }
}
