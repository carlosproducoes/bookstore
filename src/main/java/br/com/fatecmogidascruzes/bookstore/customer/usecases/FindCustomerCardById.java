package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.core.exceptions.NotFoundException;
import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FindCustomerCardById implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<FindCustomerCardById.Input, CustomerCard> {
    private final CustomerCardRepository cardRepository;

    public FindCustomerCardById(CustomerCardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public record Input(String customerCode, Long id) {}

    @Override
    @Transactional(readOnly = true)
    public CustomerCard execute(Input input) {
        return cardRepository.findByIdAndCustomer_Code(input.id(), input.customerCode())
                .orElseThrow(() -> new NotFoundException("Cartão não encontrado."));
    }
}
