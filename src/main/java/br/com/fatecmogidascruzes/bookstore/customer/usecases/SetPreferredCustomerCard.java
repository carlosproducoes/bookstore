package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SetPreferredCustomerCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<SetPreferredCustomerCard.Input, Void> {
    private final CustomerCardRepository cardRepository;
    private final FindCustomerCardById findCustomerCardById;

    public SetPreferredCustomerCard(CustomerCardRepository cardRepository, FindCustomerCardById findCustomerCardById) {
        this.cardRepository = cardRepository;
        this.findCustomerCardById = findCustomerCardById;
    }

    public record Input(String customerCode, Long id) {}

    @Override
    @Transactional
    public Void execute(Input input) {
        CustomerCard card = findCustomerCardById.execute(new FindCustomerCardById.Input(input.customerCode(), input.id()));
        cardRepository.findByCustomer_CodeOrderByIsPreferredDescId(input.customerCode()).forEach(c -> c.setIsPreferred(c == card));
        card.setIsPreferred(true);
        cardRepository.save(card);
        return null;
    }
}
