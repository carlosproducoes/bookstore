package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteCustomerCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<DeleteCustomerCard.Input, CustomerCard> {
    private final CustomerCardRepository cardRepository;
    private final FindCustomerCardById findCustomerCardById;

    public DeleteCustomerCard(CustomerCardRepository cardRepository, FindCustomerCardById findCustomerCardById) {
        this.cardRepository = cardRepository;
        this.findCustomerCardById = findCustomerCardById;
    }

    public record Input(String customerCode, Long id) {}

    /** Exclui o cartão. Se era o preferencial, promove outro e o devolve; caso contrário devolve null. */
    @Override
    @Transactional
    public CustomerCard execute(Input input) {
        CustomerCard card = findCustomerCardById.execute(new FindCustomerCardById.Input(input.customerCode(), input.id()));
        boolean wasPreferred = Boolean.TRUE.equals(card.getIsPreferred());
        cardRepository.delete(card);
        if (!wasPreferred) return null;
        return cardRepository.findByCustomer_CodeOrderByIsPreferredDescId(input.customerCode()).stream()
                .findFirst()
                .map(replacement -> {
                    replacement.setIsPreferred(true);
                    return cardRepository.save(replacement);
                })
                .orElse(null);
    }
}
