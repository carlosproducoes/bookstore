package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteCustomerCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<DeleteCustomerCard.Input, Void> {
    private final CustomerCardRepository cardRepository;
    private final FindCustomerCardById findCustomerCardById;

    public DeleteCustomerCard(CustomerCardRepository cardRepository, FindCustomerCardById findCustomerCardById) {
        this.cardRepository = cardRepository;
        this.findCustomerCardById = findCustomerCardById;
    }

    public record Input(String customerCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        CustomerCard card = findCustomerCardById.execute(new FindCustomerCardById.Input(input.customerCode(), input.id()));
        long total = cardRepository.countByCustomer_Code(input.customerCode());
        if (card.isPreferred() && total > 1) {
            cardRepository.delete(card);
            CustomerCard replacement = cardRepository.findByCustomer_CodeOrderByPreferredDescId(input.customerCode()).get(0);
            replacement.setPreferred(true);
            cardRepository.save(replacement);
            return null;
        }
        cardRepository.delete(card);
        return null;
    }
}
