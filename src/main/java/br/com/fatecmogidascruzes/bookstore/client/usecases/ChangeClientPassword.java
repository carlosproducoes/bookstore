package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChangeClientPassword implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<ChangeClientPassword.Input, Void> {
    private final ClientRepository clientRepository;
    private final FindClientByCode findClientByCode;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public ChangeClientPassword(ClientRepository clientRepository, FindClientByCode findClientByCode) {
        this.clientRepository = clientRepository;
        this.findClientByCode = findClientByCode;
    }

    public record Input(String code, String password, String confirmation) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        if (!input.password().equals(input.confirmation()) || !input.password().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*[^A-Za-z0-9]).{8,}$")) {
            throw new IllegalArgumentException("A senha deve ter 8 caracteres, maiúscula, minúscula, especial e confirmação igual.");
        }
        Client client = findClientByCode.execute(input.code());
        client.setPasswordHash(passwordEncoder.encode(input.password()));
        clientRepository.save(client);
        return null;
    }
}
