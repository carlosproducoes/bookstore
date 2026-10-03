package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateClient implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateClient.Input, Void> {
    private final ClientRepository clientRepository;
    private final FindClientByCode findClientByCode;

    public UpdateClient(ClientRepository clientRepository, FindClientByCode findClientByCode) {
        this.clientRepository = clientRepository;
        this.findClientByCode = findClientByCode;
    }

    public record Input(String code, String name, String gender, java.time.LocalDate birth,
                       String cpf, String email, String phoneType, String ddd, String phoneNumber) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        Client client = findClientByCode.execute(input.code());
        if (clientRepository.existsByCpfAndCodeNot(input.cpf(), input.code()) || clientRepository.existsByEmailAndCodeNot(input.email(), input.code())) {
            throw new IllegalArgumentException("CPF ou e-mail já cadastrado.");
        }
        client.setName(input.name());
        client.setGender(input.gender());
        client.setBirth(input.birth());
        client.setCpf(input.cpf());
        client.setEmail(input.email());
        client.setPhoneType(input.phoneType());
        client.setDdd(input.ddd());
        client.setPhoneNumber(input.phoneNumber());
        client.setPhone("(" + input.ddd() + ") " + input.phoneNumber());
        clientRepository.save(client);
        return null;
    }
}
