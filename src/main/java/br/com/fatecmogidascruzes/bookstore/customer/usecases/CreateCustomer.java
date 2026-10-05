package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateCustomer implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateCustomer.Input, Customer> {
    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public CreateCustomer(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public record Input(String name, String gender, java.time.LocalDate birth, String cpf, String email,
                         String phoneType, String ddd, String phoneNumber, String password,
                         String passwordConfirmation, AddressData delivery, AddressData billing) {}

    public record AddressData(String label, String residenceType, String streetType, String street,
                              String number, String neighborhood, String cep, String city,
                              String state, String notes) {}

    @Override
    @Transactional
    public Customer execute(Input input) {
        validateAddress(input.delivery());
        validateAddress(input.billing());
        if (!input.password().equals(input.passwordConfirmation())) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }
        if (!input.password().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$")) {
            throw new IllegalArgumentException("A senha deve ter 8 caracteres, maiúscula, minúscula e especial.");
        }
        if (customerRepository.existsByCpf(input.cpf()) || customerRepository.existsByEmail(input.email())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }
        
        Customer customer = new Customer();
        customer.setCode("C-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        customer.setName(input.name());
        customer.setGender(input.gender());
        customer.setBirth(input.birth());
        customer.setCpf(input.cpf());
        customer.setEmail(input.email());
        customer.setPhoneType(input.phoneType());
        customer.setDdd(input.ddd());
        customer.setPhoneNumber(input.phoneNumber());
        customer.setPhone("(" + input.ddd() + ") " + input.phoneNumber());
        customer.setPasswordHash(passwordEncoder.encode(input.password()));
        customer.addAddress(toEntity(input.delivery(), "Entrega", customer));
        customer.addAddress(toEntity(input.billing(), "Cobrança", customer));

        return customerRepository.save(customer);
    }

    private CustomerAddress toEntity(AddressData data, String type, Customer customer) {
        CustomerAddress address = new CustomerAddress();
        address.setCustomer(customer);
        address.setLabel(data.label());
        address.setType(type);
        address.setResidenceType(data.residenceType());
        address.setStreetType(data.streetType());
        address.setStreet(data.street());
        address.setNumber(data.number());
        address.setNeighborhood(data.neighborhood());
        address.setCep(data.cep());
        address.setCity(data.city());
        address.setState(data.state());
        address.setCountry("Brasil");
        address.setNotes(data.notes());
        return address;
    }

    private void validateAddress(AddressData address) {
        if (address == null || isBlank(address.label()) || isBlank(address.residenceType())
                || isBlank(address.streetType()) || isBlank(address.street()) || isBlank(address.number())
                || isBlank(address.neighborhood()) || isBlank(address.cep()) || isBlank(address.city())
                || isBlank(address.state())) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
