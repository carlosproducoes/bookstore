package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class FindClients implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindClients.Input, List<Client>> {
    private final ClientRepository clientRepository;

    public FindClients(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public record Input(String code, String name, String cpf, String email, String status) {}

    @Override
    @Transactional(readOnly = true)
    public List<Client> execute(Input input) {
        return clientRepository.findByCodeContainingIgnoreCaseAndNameContainingIgnoreCaseAndCpfContainingAndEmailContainingIgnoreCaseAndStatusContainingIgnoreCase(
                normalize(input.code()), normalize(input.name()), normalize(input.cpf()), normalize(input.email()), normalize(input.status()));
    }

    private String normalize(String value) { return value == null ? "" : value.trim().toLowerCase(Locale.ROOT); }
}
