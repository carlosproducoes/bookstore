package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.entities.ClientAddress;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CreateClient implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateClient.Input, Client> {
    private final ClientRepository clientRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public CreateClient(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public record Input(String name, String gender, java.time.LocalDate birth, String cpf, String email,
                         String phoneType, String ddd, String phoneNumber, String password,
                         String passwordConfirmation, AddressData delivery, AddressData billing) {}

    public record AddressData(String label, String residenceType, String streetType, String street,
                              String number, String neighborhood, String cep, String city,
                              String state, String notes) {}

    @Override
    @Transactional
    public Client execute(Input input) {
        validateAddress(input.delivery());
        validateAddress(input.billing());
        if (!input.password().equals(input.passwordConfirmation())) {
            throw new IllegalArgumentException("As senhas não conferem.");
        }
        if (!input.password().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$")) {
            throw new IllegalArgumentException("A senha deve ter 8 caracteres, maiúscula, minúscula e especial.");
        }
        if (clientRepository.existsByCpf(input.cpf()) || clientRepository.existsByEmail(input.email())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }
        
        Client client = new Client();
        client.setCode("C-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        client.setName(input.name());
        client.setGender(input.gender());
        client.setBirth(input.birth());
        client.setCpf(input.cpf());
        client.setEmail(input.email());
        client.setPhoneType(input.phoneType());
        client.setDdd(input.ddd());
        client.setPhoneNumber(input.phoneNumber());
        client.setPhone("(" + input.ddd() + ") " + input.phoneNumber());
        client.setPasswordHash(passwordEncoder.encode(input.password()));
        client.addAddress(toEntity(input.delivery(), "Entrega", client));
        client.addAddress(toEntity(input.billing(), "Cobrança", client));

        return clientRepository.save(client);
    }

    private ClientAddress toEntity(AddressData data, String type, Client client) {
        ClientAddress address = new ClientAddress();
        address.setClient(client);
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
