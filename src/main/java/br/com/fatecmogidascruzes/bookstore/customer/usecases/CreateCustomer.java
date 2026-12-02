package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.AddressType;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Customer;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerAddress;
import br.com.fatecmogidascruzes.bookstore.customer.entities.Gender;
import br.com.fatecmogidascruzes.bookstore.customer.entities.PhoneType;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerRepository;
import br.com.fatecmogidascruzes.bookstore.customer.usecases.CreateCustomerAddress.AddressData;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Cadastro de cliente (RF0021) com os dados obrigatórios da RN0026: gênero, nome, nascimento, CPF,
 * telefone (tipo, DDD, número), e-mail, senha forte (RNF0031/RNF0032, gravada em BCrypt — RNF0033)
 * e endereço residencial. Também registra um endereço de entrega (RN0022) e um de cobrança (RN0021);
 * cada um pode reaproveitar o residencial.
 */
@Service
public class CreateCustomer implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateCustomer.Input, Customer> {
    private static final String STRONG_PASSWORD = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$";

    private final CustomerRepository customerRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public CreateCustomer(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public record Input(String name, Gender gender, LocalDate birthDate, String cpf, String email,
                        PhoneType phoneType, String ddd, String phoneNumber, String password,
                        String passwordConfirmation,
                        AddressData residential,
                        AddressData delivery, boolean deliverySameAsResidential,
                        AddressData billing, boolean billingSameAsResidential) {}

    @Override
    @Transactional
    public Customer execute(Input input) {
        AddressData residential = require(input.residential()).withType(AddressType.RESIDENTIAL);
        AddressData delivery = (input.deliverySameAsResidential() ? residential : require(input.delivery())).withType(AddressType.DELIVERY);
        AddressData billing = (input.billingSameAsResidential() ? residential : require(input.billing())).withType(AddressType.BILLING);
        residential.validate();
        delivery.validate();
        billing.validate();

        if (!input.password().equals(input.passwordConfirmation())) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }
        if (!input.password().matches(STRONG_PASSWORD)) {
            throw new IllegalArgumentException("A senha deve ter 8 caracteres, maiúscula, minúscula e especial.");
        }
        String cpf = digits(input.cpf());
        if (customerRepository.existsByCpf(cpf) || customerRepository.existsByEmail(input.email().trim())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }

        Customer customer = new Customer();
        customer.setCode("C-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        customer.setName(input.name().trim());
        customer.setGender(input.gender());
        customer.setBirthDate(input.birthDate());
        customer.setCpf(cpf);
        customer.setEmail(input.email().trim());
        customer.setPassword(passwordEncoder.encode(input.password()));
        customer.setTelephone(input.phoneType(), digits(input.ddd()), digits(input.phoneNumber()));
        customer.addAddress(toEntity(residential));
        customer.addAddress(toEntity(delivery));
        customer.addAddress(toEntity(billing));
        return customerRepository.save(customer);
    }

    /** Só os dígitos: CPF, DDD, telefone e CEP são gravados sem máscara, como no banco. */
    static String digits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private static AddressData require(AddressData data) {
        if (data == null) throw new IllegalArgumentException("Preencha todos os campos obrigatórios do endereço.");
        return data;
    }

    private static CustomerAddress toEntity(AddressData data) {
        CustomerAddress address = new CustomerAddress();
        data.applyTo(address);
        return address;
    }
}
