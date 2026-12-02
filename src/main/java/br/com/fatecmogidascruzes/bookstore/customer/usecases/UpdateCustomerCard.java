package br.com.fatecmogidascruzes.bookstore.customer.usecases;

import br.com.fatecmogidascruzes.bookstore.customer.entities.CustomerCard;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CardBrandRepository;
import br.com.fatecmogidascruzes.bookstore.customer.repositories.CustomerCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UpdateCustomerCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<UpdateCustomerCard.Input, CustomerCard> {
    private final CustomerCardRepository cardRepository;
    private final CardBrandRepository brandRepository;
    private final FindCustomerCardById findCustomerCardById;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UpdateCustomerCard(CustomerCardRepository cardRepository, CardBrandRepository brandRepository, FindCustomerCardById findCustomerCardById) {
        this.cardRepository = cardRepository;
        this.brandRepository = brandRepository;
        this.findCustomerCardById = findCustomerCardById;
    }

    public record Input(String customerCode, Long id, CreateCustomerCard.CardData data) {}

    @Override
    @Transactional
    public CustomerCard execute(Input input) {
        CustomerCard card = findCustomerCardById.execute(new FindCustomerCardById.Input(input.customerCode(), input.id()));
        validate(input.data(), false);
        boolean wasPreferred = Boolean.TRUE.equals(card.getIsPreferred());
        apply(card, input.data());
        // Sempre há um preferencial: para trocá-lo, defina outro cartão como preferencial.
        if (wasPreferred) card.setIsPreferred(true);
        if (input.data().preferred()) setPreferredForCustomer(input.customerCode(), card);
        return cardRepository.save(card);
    }

    private void setPreferredForCustomer(String customerCode, CustomerCard selected) {
        cardRepository.findByCustomer_CodeOrderByIsPreferredDescId(customerCode).forEach(c -> c.setIsPreferred(c == selected));
        selected.setIsPreferred(true);
    }

    private void validate(CreateCustomerCard.CardData data, boolean requireSensitiveData) {
        if (data == null || blank(data.printedName()) || data.brandId() == null
                || (requireSensitiveData && (blank(data.cardNumber()) || blank(data.securityCode())))) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatórios do cartão.");
        }
        if (!blank(data.cardNumber())) {
            String number = digits(data.cardNumber());
            if (number.length() < 13 || number.length() > 19 || !validLuhn(number)) {
                throw new IllegalArgumentException("Número de cartão inválido.");
            }
        }
        if (!blank(data.securityCode()) && !data.securityCode().matches("\\d{3,4}")) {
            throw new IllegalArgumentException("Código de segurança inválido.");
        }
        if (brandRepository.findById(data.brandId()).isEmpty()) {
            throw new IllegalArgumentException("Bandeira não cadastrada.");
        }
    }

    private void apply(CustomerCard card, CreateCustomerCard.CardData data) {
        if (!blank(data.cardNumber())) {
            String number = digits(data.cardNumber());
            card.setCardNumber(number); // só dígitos: permite exibir "•••• 1234"
        }
        card.setPrintedName(data.printedName().trim().toUpperCase());
        if (!blank(data.securityCode())) card.setSecurityCode(encoder.encode(data.securityCode())); // CVV em BCrypt
        card.setBrand(brandRepository.findById(data.brandId()).orElseThrow());
        card.setIsPreferred(data.preferred());
    }

    private boolean validLuhn(String number) {
        int sum = 0;
        boolean alternate = false;
        for (int index = number.length() - 1; index >= 0; index--) {
            int value = number.charAt(index) - '0';
            if (alternate && (value *= 2) > 9) value -= 9;
            sum += value;
            alternate = !alternate;
        }
        return sum % 10 == 0;
    }

    private String digits(String value) { return value.replaceAll("\\D", ""); }
    private boolean blank(String value) { return value == null || value.isBlank(); }
}
