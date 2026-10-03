package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteClient implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, Void> {
    private final ClientRepository clientRepository;
    private final FindClientByCode findClientByCode;

    public DeleteClient(ClientRepository clientRepository, FindClientByCode findClientByCode) {
        this.clientRepository = clientRepository;
        this.findClientByCode = findClientByCode;
    }

    @Override
    @Transactional
    public Void execute(String code) {
        Client client = findClientByCode.execute(code);
        clientRepository.delete(client);
        return null;
    }
}
