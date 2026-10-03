package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.ClientCard;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindClientCardById implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindClientCardById.Input, ClientCard> {
    private final ClientCardRepository cardRepository;

    public FindClientCardById(ClientCardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public record Input(String clientCode, Long id) {}

    @Override
    @Transactional(readOnly = true)
    public ClientCard execute(Input input) {
        return cardRepository.findByIdAndClient_Code(input.id(), input.clientCode())
                .orElseThrow(() -> new IllegalArgumentException("Cartão não encontrado."));
    }
}
