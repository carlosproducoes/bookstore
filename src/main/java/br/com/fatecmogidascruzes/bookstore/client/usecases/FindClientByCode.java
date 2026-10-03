package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindClientByCode implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, Client> {
    private final ClientRepository clientRepository;

    public FindClientByCode(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Client execute(String code) {
        return clientRepository.findByCode(code)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado: " + code));
    }
}
