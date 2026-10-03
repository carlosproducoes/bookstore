package br.com.fatecmogidascruzes.bookstore.client.usecases;

import br.com.fatecmogidascruzes.bookstore.client.entities.Client;
import br.com.fatecmogidascruzes.bookstore.client.entities.ClientCard;
import br.com.fatecmogidascruzes.bookstore.client.repositories.CardBrandRepository;
import br.com.fatecmogidascruzes.bookstore.client.repositories.ClientCardRepository;
import br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateClientCard implements br.com.fatecmogidascruzes.bookstore.core.usecase.UseCase<CreateClientCard.Input, ClientCard> {
    private final ClientCardRepository cardRepository;
    private final CardBrandRepository brandRepository;
    private final FindClientByCode findClientByCode;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public CreateClientCard(ClientCardRepository cardRepository, CardBrandRepository brandRepository, FindClientByCode findClientByCode) {
        this.cardRepository = cardRepository;
        this.brandRepository = brandRepository;
        this.findClientByCode = findClientByCode;
    }

    public record Input(String clientCode, CardData data) {}
    public record CardData(String number, String holderName, String brand, String securityCode, boolean preferred) {}

    @Override
    @Transactional
    public ClientCard execute(Input input) {
        Client client = findClientByCode.execute(input.clientCode());
        validate(input.data(), true);
        ClientCard card = new ClientCard();
        apply(card, input.data());
        card.setClient(client);
        if (cardRepository.countByClient_Code(input.clientCode()) == 0 || input.data().preferred()) {
            setPreferredForClient(input.clientCode(), card);
        }
        return cardRepository.save(card);
    }

    private void setPreferredForClient(String clientCode, ClientCard selected) {
        cardRepository.findByClient_CodeOrderByPreferredDescId(clientCode).forEach(c -> c.setPreferred(c == selected));
        selected.setPreferred(true);
    }

    private void validate(CardData data, boolean requireSensitiveData) {
        if (data == null || blank(data.holderName()) || blank(data.brand())
                || (requireSensitiveData && (blank(data.number()) || blank(data.securityCode())))) {
            throw new IllegalArgumentException("Preencha todos os campos obrigatórios do cartão.");
        }
        if (!blank(data.number())) {
            String number = digits(data.number());
            if (number.length() < 13 || number.length() > 19 || !validLuhn(number)) {
                throw new IllegalArgumentException("Número de cartão inválido.");
            }
        }
        if (!blank(data.securityCode()) && !data.securityCode().matches("\\d{3,4}")) {
            throw new IllegalArgumentException("Código de segurança inválido.");
        }
        if (brandRepository.findByNameIgnoreCase(data.brand()).isEmpty()) {
            throw new IllegalArgumentException("Bandeira não cadastrada.");
        }
    }

    private void apply(ClientCard card, CardData data) {
        if (!blank(data.number())) {
            String number = digits(data.number());
            card.setCardNumberHash(encoder.encode(number));
            card.setLastFour(number.substring(number.length() - 4));
        }
        card.setHolderName(data.holderName().trim().toUpperCase());
        if (!blank(data.securityCode())) card.setSecurityCodeHash(encoder.encode(data.securityCode()));
        card.setBrand(brandRepository.findByNameIgnoreCase(data.brand()).orElseThrow());
        card.setPreferred(data.preferred());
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
