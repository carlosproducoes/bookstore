package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FindCustomerCards implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<String, List<CustomerCard>> {
    private final CustomerCardRepository cardRepository;
    private final FindCustomerByCode findCustomerByCode;

    public FindCustomerCards(CustomerCardRepository cardRepository, FindCustomerByCode findCustomerByCode) {
        this.cardRepository = cardRepository;
        this.findCustomerByCode = findCustomerByCode;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerCard> execute(String customerCode) {
        findCustomerByCode.execute(customerCode);
        return cardRepository.findByCustomer_CodeOrderByIsPreferredDescId(customerCode);
    }
}
