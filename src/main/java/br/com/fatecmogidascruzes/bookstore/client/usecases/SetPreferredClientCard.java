package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientCard;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetPreferredClientCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<SetPreferredClientCard.Input, Void> {
    private final ClientCardRepository cardRepository;
    private final FindClientCardById findClientCardById;

    public SetPreferredClientCard(ClientCardRepository cardRepository, FindClientCardById findClientCardById) {
        this.cardRepository = cardRepository;
        this.findClientCardById = findClientCardById;
    }

    public record Input(String clientCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        ClientCard card = findClientCardById.execute(new FindClientCardById.Input(input.clientCode(), input.id()));
        cardRepository.findByClient_CodeOrderByPreferredDescId(input.clientCode()).forEach(c -> c.setPreferred(c == card));
        card.setPreferred(true);
        cardRepository.save(card);
        return null;
    }
}
