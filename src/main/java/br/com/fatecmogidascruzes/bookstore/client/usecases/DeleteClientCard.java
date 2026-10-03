package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientCard;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteClientCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<DeleteClientCard.Input, Void> {
    private final ClientCardRepository cardRepository;
    private final FindClientCardById findClientCardById;

    public DeleteClientCard(ClientCardRepository cardRepository, FindClientCardById findClientCardById) {
        this.cardRepository = cardRepository;
        this.findClientCardById = findClientCardById;
    }

    public record Input(String clientCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        ClientCard card = findClientCardById.execute(new FindClientCardById.Input(input.clientCode(), input.id()));
        long total = cardRepository.countByClient_Code(input.clientCode());
        if (card.isPreferred() && total > 1) {
            cardRepository.delete(card);
            ClientCard replacement = cardRepository.findByClient_CodeOrderByPreferredDescId(input.clientCode()).get(0);
            replacement.setPreferred(true);
            cardRepository.save(replacement);
            return null;
        }
        cardRepository.delete(card);
        return null;
    }
}
