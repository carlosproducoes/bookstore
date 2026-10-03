package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientCard;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FindClientCards implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, List<ClientCard>> {
    private final ClientCardRepository cardRepository;
    private final FindClientByCode findClientByCode;

    public FindClientCards(ClientCardRepository cardRepository, FindClientByCode findClientByCode) {
        this.cardRepository = cardRepository;
        this.findClientByCode = findClientByCode;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientCard> execute(String clientCode) {
        findClientByCode.execute(clientCode);
        return cardRepository.findByClient_CodeOrderByPreferredDescId(clientCode);
    }
}
